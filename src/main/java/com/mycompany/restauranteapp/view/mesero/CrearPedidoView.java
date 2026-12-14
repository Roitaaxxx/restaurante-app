/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.restauranteapp.view.mesero;

import java.util.ArrayList;

import com.mycompany.restauranteapp.model.Producto;
import com.mycompany.restauranteapp.model.ArchivoPersistencia;
import com.mycompany.restauranteapp.model.Restaurante;
import com.mycompany.restauranteapp.model.Mesa;
import com.mycompany.restauranteapp.model.Categoria;

import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.geometry.Insets;
import javafx.scene.layout.FlowPane;
import javafx.scene.control.ScrollPane;
import javafx.beans.property.SimpleStringProperty;
import javafx.util.StringConverter;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TableView;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.Alert;
import javafx.scene.layout.Priority;


/**
 *
 * @author roita y Yo-Mar
 */
public class CrearPedidoView extends VBox {
     private final Restaurante restaurante;
     private final ArchivoPersistencia persistencia;
    
     private TableView<Producto> tablaProductos;
     private ListView<String> listaCarrito;
     private final java.util.List<Producto> productosEnCarrito = new java.util.ArrayList<>();

     public CrearPedidoView(Restaurante restaurante, ArchivoPersistencia persistencia) {
        this.restaurante = restaurante;
        this.persistencia = persistencia;

        setSpacing(20);
        setPadding(new Insets(35));

        
        Label titulo = new Label("Tomar Pedido");
        titulo.getStyleClass().add("cliente-titulo-principal");
        Label descripcion = new Label("Selecciona los productos para armar el pedido del cliente.");
        descripcion.getStyleClass().add("cliente-descripcion");

        
        HBox contenido = new HBox(30);
        VBox.setVgrow(contenido, Priority.ALWAYS);

        
        VBox colIzquierda = new VBox(10);
        HBox.setHgrow(colIzquierda, Priority.ALWAYS);

        tablaProductos = new TableView<>();
        TableColumn<Producto, String> colNombre = new TableColumn<>("Producto");
        colNombre.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("nombre"));
        
        TableColumn<Producto, Double> colPrecio = new TableColumn<>("Precio");
        colPrecio.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("precio"));

        tablaProductos.getColumns().addAll(colNombre, colPrecio);
        tablaProductos.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(tablaProductos, Priority.ALWAYS);

        Button btnAgregar = new Button("Agregar al carrito");
        btnAgregar.getStyleClass().add("cliente-boton-principal");
        btnAgregar.setOnAction(e -> {
            Producto seleccionado = tablaProductos.getSelectionModel().getSelectedItem();
            if (seleccionado != null) {
                productosEnCarrito.add(seleccionado);
                listaCarrito.getItems().add(seleccionado.getNombre() + " - $" + seleccionado.getPrecio());
            } else {
                Alert alert = new Alert(Alert.AlertType.WARNING, "Selecciona un producto de la tabla primero.");
                alert.showAndWait();
            }
            
        });

        colIzquierda.getChildren().addAll(tablaProductos, btnAgregar);

        // Carro
        VBox colDerecha = new VBox(10);
        colDerecha.setPrefWidth(350);
        colDerecha.getStyleClass().add("cliente-tarjeta");

        Label lblCarrito = new Label("Resumen del Pedido");
        lblCarrito.getStyleClass().add("cliente-subtitulo");

        listaCarrito = new ListView<>();
        VBox.setVgrow(listaCarrito, Priority.ALWAYS);

        Button btnConfirmar = new Button("Confirmar Pedido");
        btnConfirmar.getStyleClass().add("cliente-boton-principal");
        btnConfirmar.setMaxWidth(Double.MAX_VALUE);
        btnConfirmar.setOnAction(e -> {
            if (productosEnCarrito.isEmpty()) {
                Alert alert = new Alert(Alert.AlertType.WARNING, "El carrito está vacío. Agrega productos antes de confirmar.");
                alert.showAndWait();
                return;
            }

            try {
                
                com.mycompany.restauranteapp.model.Mesa mesaGenerica = 
                    (restaurante.getMesas() != null && !restaurante.getMesas().isEmpty()) 
                    ? restaurante.getMesas().get(0) 
                    : new com.mycompany.restauranteapp.model.Mesa(1, 4, com.mycompany.restauranteapp.model.EstadoMesa.Libre);
                
                
                int nuevoCodigo = 1;
                if (restaurante.getPedidos() != null && !restaurante.getPedidos().isEmpty()) {
                    nuevoCodigo = restaurante.getPedidos().stream()
                        .mapToInt(p -> p.getCodigo()).max().orElse(0) + 1;
                }

                
                com.mycompany.restauranteapp.model.PedidoMesa nuevoPedido = 
                    new com.mycompany.restauranteapp.model.PedidoMesa(
                        nuevoCodigo, 
                        com.mycompany.restauranteapp.model.EstadoPedido.ABIERTO, 
                        mesaGenerica, 
                        null //mesero null por ahora
                    );

                //+pedido-carrito
                for (Producto p : productosEnCarrito) {
                    nuevoPedido.agregarProducto(p, 1); 
                }

                
                restaurante.agregarPedido(nuevoPedido);
                if (persistencia != null) {
                    persistencia.guardarDatos(restaurante);
                }

                Alert alert = new Alert(Alert.AlertType.INFORMATION, "Pedido #" + nuevoCodigo + " creado con éxito.");
                alert.showAndWait();
                
                
                productosEnCarrito.clear();
                listaCarrito.getItems().clear();
                
            } catch (Exception ex) {
                Alert alert = new Alert(Alert.AlertType.ERROR, "Error al guardar el pedido: " + ex.getMessage());
                alert.showAndWait();
            }
        });

        colDerecha.getChildren().addAll(lblCarrito, listaCarrito, btnConfirmar);

        contenido.getChildren().addAll(colIzquierda, colDerecha);
        getChildren().addAll(titulo, descripcion, contenido);
        
        cargarProductos();
    }
    
        private void cargarProductos() {
       
        if (restaurante == null || restaurante.getMenu() == null) {
            System.out.println("El menú está vacío.");
            return;
        }

        
        java.util.List<Producto> todosLosProductos = new java.util.ArrayList<>();
        
        // Recorrido de productos
        for (Categoria cat : restaurante.getMenu().consultarCategorias()) {
            
            java.util.List<Producto> productosDeCategoria = cat.consultarProductosDisponibles();
            
            
            if (productosDeCategoria != null) {
                todosLosProductos.addAll(productosDeCategoria);
            }
        }
        
        //Se mete a la tabla
        tablaProductos.getItems().setAll(todosLosProductos);
    }
}

