/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.restauranteapp.view.mesero;

import java.util.ArrayList;

import com.mycompany.restauranteapp.model.Restaurante;
import com.mycompany.restauranteapp.model.ArchivoPersistencia;
import javafx.scene.layout.VBox;
import javafx.scene.control.Label;
import javafx.geometry.Insets;
import javafx.scene.layout.FlowPane;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.GridPane;

/**
 *
 * @author roita y Yo-Mar
 */
public class InicioMeseroView extends VBox{
    public InicioMeseroView(Restaurante restaurante, ArchivoPersistencia persistencia) {
        setSpacing(20);
        setPadding(new Insets(35));
        
        Label titulo = new Label("BIENVENIDO A ANTOJADOS");
        titulo.getStyleClass().add("cliente-titulo-principal");
        
        Label descripcion = new Label("Seleccione una opcion del menu en la izquierda para comenzar su toma de pedidos.");
        descripcion.getStyleClass().add("cliente-descripcion");

        getChildren().addAll(titulo, descripcion);
    }
}

