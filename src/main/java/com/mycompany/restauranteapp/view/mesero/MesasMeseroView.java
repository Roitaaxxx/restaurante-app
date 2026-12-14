/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.restauranteapp.view.mesero;

import java.util.ArrayList;

import com.mycompany.restauranteapp.model.ArchivoPersistencia;
import com.mycompany.restauranteapp.model.EstadoMesa;
import com.mycompany.restauranteapp.model.Mesa;
import com.mycompany.restauranteapp.model.Restaurante;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.beans.property.SimpleStringProperty;
import javafx.util.StringConverter;
import javafx.scene.layout.FlowPane;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.Priority;
import javafx.geometry.Pos;
/**
 *
 * @author roita y Yo-Mar
 */
public class MesasMeseroView extends VBox {

    private final Restaurante restaurante;
    private final ArchivoPersistencia persistencia;
    private final FlowPane contenedorMesas;

    public MesasMeseroView(Restaurante restaurante, ArchivoPersistencia persistencia) {
        this.restaurante = restaurante;
        this.persistencia = persistencia;

        //Configuración de la vista principal
        setSpacing(20);
        setPadding(new Insets(35)); 

        
        construirEncabezado();

        //Construccion contenedor
        contenedorMesas = new FlowPane();
        contenedorMesas.setHgap(20);
        contenedorMesas.setVgap(20);
        
        ScrollPane scroll = new ScrollPane(contenedorMesas);
        scroll.setFitToWidth(true);
        // Hacemos el fondo del scroll transparente para que se vea el color de la app
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        getChildren().add(scroll);

        // Se cargan los datos
        cargarMesas();
    }

    private void construirEncabezado() {
        Label titulo = new Label("Estado de las Mesas");
        
        titulo.getStyleClass().add("cliente-titulo-principal"); 

        Label descripcion = new Label("TRevisa la disponibilidad y su capacidad de las mesas y gestiona su estado.");
        
        descripcion.getStyleClass().add("cliente-descripcion");

        getChildren().addAll(titulo, descripcion);
    }

    private void cargarMesas() {
        contenedorMesas.getChildren().clear();

        for (Mesa mesa : restaurante.getMesas()) {   
            VBox tarjeta = new VBox(10);
            tarjeta.setPrefSize(160, 120);
            tarjeta.setAlignment(Pos.CENTER);
           
            String estiloBorde = "";
            if (mesa.getEstado() == EstadoMesa.Libre) {
                estiloBorde = "-fx-border-color: #1E7E3E; -fx-border-width: 3; -fx-border-radius: 8; -fx-background-radius: 8;";
            } else if (mesa.getEstado() == EstadoMesa.Ocupada) {
                estiloBorde = "-fx-border-color: #B92620; -fx-border-width: 3; -fx-border-radius: 8; -fx-background-radius: 8;";
            } else if (mesa.getEstado() == EstadoMesa.Facturando) {
                estiloBorde = "-fx-border-color: #C99B42; -fx-border-width: 3; -fx-border-radius: 8; -fx-background-radius: 8;";
            }

            // Fondo blanco :P
            tarjeta.setStyle("-fx-background-color: white; " + estiloBorde);

            Label lblCodigo = new Label("Mesa " + mesa.getCodigo());
            lblCodigo.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2B1E16;");

            Label lblEstado = new Label(mesa.getEstado().toString());
            
            String colorTexto = mesa.getEstado() == EstadoMesa.Libre ? "#1E7E3E" : 
                               (mesa.getEstado() == EstadoMesa.Ocupada ? "#B92620" : "#C99B42");
            lblEstado.setStyle("-fx-font-size: 14px; -fx-text-fill: " + colorTexto + ";");

            tarjeta.getChildren().addAll(lblCodigo, lblEstado);
            
                        // Interacción al hacer clic en la mesa
            tarjeta.setOnMouseClicked(e -> {
                if (mesa.getEstado() == EstadoMesa.Libre) {
                    mesa.ocupar(); // La mesa pasa a Ocupada
                    if (persistencia != null) {
                        persistencia.guardarDatos(restaurante);
                    }
                    cargarMesas(); // Refrescamos las tarjetas
                } else if (mesa.getEstado() == EstadoMesa.Ocupada) {
                    // Opcional: si ya está ocupada, podrías llevarlo a facturar o algo
                    System.out.println("La mesa " + mesa.getCodigo() + " ya está ocupada.");
                }
            });
            contenedorMesas.getChildren().add(tarjeta);
        }
    }
}

