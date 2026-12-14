/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.restauranteapp.view.mesero;

import java.util.ArrayList;

import com.mycompany.restauranteapp.model.ArchivoPersistencia;
import com.mycompany.restauranteapp.model.Restaurante;
import javafx.scene.layout.VBox;
import javafx.scene.control.TableView;
import javafx.scene.control.Label;
import javafx.scene.layout.Priority;
import javafx.geometry.Pos;
import javafx.geometry.Insets;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.control.ScrollPane;
/**
 *
 * @author roita y Yo-Mar
 */
public class HistorialMeseroView extends VBox{
    public HistorialMeseroView(Restaurante restaurante, ArchivoPersistencia persistencia) {
        setSpacing(20);
        setPadding(new Insets(35));
        
        Label titulo = new Label("Historial de Pedidos");
        titulo.getStyleClass().add("cliente-titulo-principal");
        
        Label descripcion = new Label("Consulte aqui los pedidos que ya fueron cerrados.");
        descripcion.getStyleClass().add("cliente-descripcion");

        // Una tabla vacía por ahora (puedes conectarla a los pedidos después)
        TableView<Object> tablaHistorial = new TableView<>();
        VBox.setVgrow(tablaHistorial, Priority.ALWAYS);

        getChildren().addAll(titulo, descripcion, tablaHistorial);
    }
}
