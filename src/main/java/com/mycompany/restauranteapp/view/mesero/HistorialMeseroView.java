/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.mycompany.restauranteapp.view.mesero;

import com.mycompany.restauranteapp.model.ArchivoPersistencia;
import com.mycompany.restauranteapp.model.EstadoPedido;
import com.mycompany.restauranteapp.model.GestionDescuento;
import com.mycompany.restauranteapp.model.Pedido;
import com.mycompany.restauranteapp.model.Restaurante;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class HistorialMeseroView extends VBox {

    private final Restaurante restaurante;
    private final ArchivoPersistencia persistencia;
    private TableView<Pedido> tablaHistorial;

    public HistorialMeseroView(Restaurante restaurante, ArchivoPersistencia persistencia) {
        this.restaurante = restaurante;
        this.persistencia = persistencia;

        setSpacing(20);
        setPadding(new Insets(35));

        Label titulo = new Label("Historial de Pedidos");
        titulo.getStyleClass().add("cliente-titulo-principal");
        
        Label descripcion = new Label("Aquí puedes consultar los pedidos que ya fueron cerrados.");
        descripcion.getStyleClass().add("cliente-descripcion");

        //Tabla
        tablaHistorial = new TableView<>();
        VBox.setVgrow(tablaHistorial, Priority.ALWAYS);

        
        TableColumn<Pedido, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colId.setPrefWidth(80);

        
        TableColumn<Pedido, String> colFecha = new TableColumn<>("Fecha");
        colFecha.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().getFecha() != null ? c.getValue().getFecha().toString() : "Hoy"
        ));

        
        TableColumn<Pedido, String> colEstado = new TableColumn<>("Estado");
        colEstado.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().getEstado().toString()
        ));

        //Columnatotal
        TableColumn<Pedido, String> colTotal = new TableColumn<>("Total");
        colTotal.setCellValueFactory(c -> {
            GestionDescuento gd = restaurante != null ? restaurante.getGestionDescuentos() : null;
            double total = c.getValue().calcularTotal(gd);
            return new javafx.beans.property.SimpleStringProperty(String.format("$%.0f", total));
        });

        tablaHistorial.getColumns().addAll(colId, colFecha, colEstado, colTotal);
        tablaHistorial.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        //c llena la tabla de los pedidos que se cerrarion
        cargarHistorial();

        getChildren().addAll(titulo, descripcion, tablaHistorial);
    }

    private void cargarHistorial() {
        ObservableList<Pedido> pedidosCerrados = FXCollections.observableArrayList();
        
        if (restaurante != null && restaurante.getPedidos() != null) {
            for (Pedido p : restaurante.getPedidos()) {
                
                if (p.getEstado() == EstadoPedido.CERRADO) {
                    pedidosCerrados.add(p);
                }
            }
        }
        
        tablaHistorial.setItems(pedidosCerrados);
    }
}