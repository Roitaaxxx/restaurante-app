/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.restauranteapp.view.mesero;

import java.util.ArrayList;

import com.mycompany.restauranteapp.model.Restaurante;
import com.mycompany.restauranteapp.model.ArchivoPersistencia;
import com.mycompany.restauranteapp.model.Pedido;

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
import javafx.geometry.Pos;
import javafx.scene.control.Separator;
import javafx.scene.control.ComboBox;
import com.mycompany.restauranteapp.model.GestionDescuento;
import com.mycompany.restauranteapp.service.FacturaPDF;

/**
 *
 * @author roita y Yo-Mar
 */
public class CuentaView extends VBox{
    private final Restaurante restaurante;
    private final ArchivoPersistencia persistencia;

    private ComboBox<Pedido> comboPedidos;
    private Label lblSubtotal;
    private Label lblImpuestos;
    private Label lblTotal;

    public CuentaView(Restaurante restaurante, ArchivoPersistencia persistencia) {
        this.restaurante = restaurante;
        this.persistencia = persistencia;

        setSpacing(20);
        setPadding(new Insets(35));
        setAlignment(Pos.TOP_LEFT);

        
        Label titulo = new Label("Facturacion de Mesa");
        titulo.getStyleClass().add("cliente-titulo-principal");
        
        Label descripcion = new Label("Seleccione un pedido para calcular los totales y generar la factura.");
        descripcion.getStyleClass().add("cliente-descripcion");

        //Pa seleccionar el pedido
        comboPedidos = new ComboBox<>();
        comboPedidos.setPromptText("Seleccione un pedido para cobrar...");
        comboPedidos.setMaxWidth(Double.MAX_VALUE);
        comboPedidos.setPrefWidth(400);
        
                
        comboPedidos.setConverter(new javafx.util.StringConverter<Pedido>() {
            @Override
            public String toString(Pedido pedido) {
                if (pedido == null) return "";
                String tipo = pedido.getClass().getSimpleName().replace("Pedido", "");
                return "Pedido #" + pedido.getCodigo() + " - " + tipo;
            }

            @Override
            public Pedido fromString(String string) {
                return null;
            }
        });
        
        //Se cargan los pedidos con el combobox
        if (restaurante != null && restaurante.getPedidos() != null) {
            comboPedidos.getItems().setAll(restaurante.getPedidos());
        }

        
        VBox tarjetaTotales = new VBox(15); //tarjeta de totales
        tarjetaTotales.getStyleClass().add("cliente-tarjeta");
        tarjetaTotales.setMaxWidth(500);
        tarjetaTotales.setPadding(new Insets(20));

        lblSubtotal = new Label("Subtotal: $0.00");
        lblImpuestos = new Label("Impuestos (19%): $0.00");
        
        Separator separador = new Separator();
        
        lblTotal = new Label("Total a pagar: $0.00");
        lblTotal.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #B92620;");

        //Propina opciones
        Label lblPropina = new Label("Seleccione la propina:");
        lblPropina.getStyleClass().add("cliente-subtitulo");
        
        HBox botonesPropina = new HBox(10);
        Button btnPropina10 = new Button("10%");
        Button btnPropinaPers = new Button("Personalizada");
        Button btnSinPropina = new Button("Sin propina");
        
        String estiloBotonPropina = "-fx-background-color: #FAF6F0; -fx-border-color: #DCD3C6; -fx-border-radius: 5; -fx-background-radius: 5; -fx-cursor: hand;";
        btnPropina10.setStyle(estiloBotonPropina);
        btnPropinaPers.setStyle(estiloBotonPropina);
        btnSinPropina.setStyle(estiloBotonPropina);
        
                // Acción botón 10%
        btnPropina10.setOnAction(e -> {
            Pedido sel = comboPedidos.getValue();
            if (sel instanceof com.mycompany.restauranteapp.model.PedidoMesa) {
                ((com.mycompany.restauranteapp.model.PedidoMesa) sel).seleccionarPropina(10);
                calcularTotales(sel);
            }
        });

        // Acción botón Sin propina
        btnSinPropina.setOnAction(e -> {
            Pedido sel = comboPedidos.getValue();
            if (sel instanceof com.mycompany.restauranteapp.model.PedidoMesa) {
                ((com.mycompany.restauranteapp.model.PedidoMesa) sel).quitarPropina();
                calcularTotales(sel);
            }
        });

        // Acción botón Personalizada
        btnPropinaPers.setOnAction(e -> {
            Pedido sel = comboPedidos.getValue();
            if (sel instanceof com.mycompany.restauranteapp.model.PedidoMesa) {
                javafx.scene.control.TextInputDialog dialog = new javafx.scene.control.TextInputDialog();
                dialog.setTitle("Propina personalizada");
                dialog.setHeaderText(null);
                dialog.setContentText("Ingresa el valor de la propina:");
                
                dialog.showAndWait().ifPresent(valor -> {
                    try {
                        double propina = Double.parseDouble(valor);
                        ((com.mycompany.restauranteapp.model.PedidoMesa) sel).establecerPropina(propina);
                        calcularTotales(sel);
                    } catch (NumberFormatException ex) {
                        Alert alert = new Alert(Alert.AlertType.ERROR, "Ingresa un número válido.");
                        alert.showAndWait();
                    }
                });
            }
        });

        botonesPropina.getChildren().addAll(btnPropina10, btnPropinaPers, btnSinPropina);

        Button btnFacturar = new Button("Generar Factura PDF");
        btnFacturar.getStyleClass().add("cliente-boton-principal");
        btnFacturar.setMaxWidth(Double.MAX_VALUE);
        
        btnFacturar.setOnAction(e -> {
            //Si hay pedido ene el combobox
            Pedido seleccionado = comboPedidos.getValue();
            if (seleccionado == null) {
                Alert alert = new Alert(Alert.AlertType.WARNING, "Por favor, selecciona un pedido primero.");
                alert.showAndWait();
                return;
            }

            
            GestionDescuento gestion = (restaurante != null) ? restaurante.getGestionDescuentos() : null;

            //Donde se va a crear el pdf
            String ruta = System.getProperty("user.home") + "/Desktop/factura_" + seleccionado.getCodigo() + ".pdf";

            //invocacion
            com.mycompany.restauranteapp.service.FacturaPDF.generar(seleccionado, gestion, ruta);

            //success
            Alert alert = new Alert(Alert.AlertType.INFORMATION, "Factura generada con éxito: " + ruta);
            alert.setHeaderText(null);
            alert.showAndWait();
        });

        
        tarjetaTotales.getChildren().addAll(
            lblSubtotal, 
            lblImpuestos, 
            separador, 
            lblTotal, 
            lblPropina, 
            botonesPropina, 
            btnFacturar
        );

        getChildren().addAll(titulo, descripcion, comboPedidos, tarjetaTotales);

       
        comboPedidos.setOnAction(e -> {
            Pedido seleccionado = comboPedidos.getValue();
            if (seleccionado != null) {
                calcularTotales(seleccionado);
            }
        });
    }

    private void calcularTotales(Pedido pedido) {
        if (pedido == null) return;
        
        try {
            com.mycompany.restauranteapp.model.GestionDescuento gestion = 
                (restaurante != null) ? restaurante.getGestionDescuentos() : null;

            
            double subtotal = pedido.calcularSubtotal();
            
            //Descuentos que se tienen que tener en cuenta
            double descuento = (gestion != null) ? pedido.calcularDescuento(gestion) : 0.0;
            
            
            double total = pedido.calcularTotal(gestion);

            
            lblSubtotal.setText(String.format("Subtotal: $%.0f", subtotal));
            lblImpuestos.setText(String.format("Descuento: $%.0f", descuento));
            lblTotal.setText(String.format("Total a pagar: $%.0f", total));

            
        } catch (Exception ex) {
            System.out.println("Error al calcular el total: " + ex.getMessage());
        }

        
    }
}


