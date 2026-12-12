/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.restauranteapp.view.cliente;

/**
 *
 * @author roita
 */

import com.mycompany.restauranteapp.model.Cliente;
import com.mycompany.restauranteapp.model.Direccion;
import com.mycompany.restauranteapp.model.Localidad;
import com.mycompany.restauranteapp.model.Restaurante;
import com.mycompany.restauranteapp.model.ArchivoPersistencia;

import java.util.ArrayList;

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

public class DireccionesView extends VBox {

    private Cliente cliente;
    private Restaurante restaurante;
    private ArchivoPersistencia persistencia;

    private ObservableList<Direccion> datosTabla;
    private TableView<Direccion> tablaDirecciones;

    private TextField campoDescripcion;
    private ComboBox<Localidad> comboLocalidades;

    public DireccionesView(
            Cliente cliente,
            Restaurante restaurante,
            ArchivoPersistencia persistencia) {

        this.cliente = cliente;
        this.restaurante = restaurante;
        this.persistencia = persistencia;

        this.datosTabla = FXCollections.observableArrayList(
            cliente.getDireccion()
        );

        setSpacing(20);
        setPadding(new Insets(35));

        construirEncabezado();
        construirFormulario();
        construirTabla();
    }

    private void construirEncabezado() {

        Label titulo = new Label("Mis direcciones");
        titulo.getStyleClass().add("cliente-titulo-principal");

        Label descripcion = new Label(
            "Registra las direcciones donde deseas recibir tus pedidos."
        );
        descripcion.getStyleClass().add("cliente-descripcion");

        getChildren().addAll(titulo, descripcion);
    }

    private void construirFormulario() {

        Label titulo = new Label("Registrar nueva dirección");
        titulo.getStyleClass().add("cliente-subtitulo");

        campoDescripcion = new TextField();
        campoDescripcion.setPromptText(
            "Ejemplo: Casa, Calle 30 # 20-15"
        );

        comboLocalidades = new ComboBox<>();

        comboLocalidades.setItems(
            FXCollections.observableArrayList(
                restaurante.getLocalidades()
            )
        );
        
        comboLocalidades.setPromptText("Selecciona una localidad");
        comboLocalidades.setMaxWidth(Double.MAX_VALUE);

        comboLocalidades.setConverter(new StringConverter<Localidad>() {

            @Override
            public String toString(Localidad localidad) {
                return localidad == null ? "" : localidad.getNombre();
            }

            @Override
            public Localidad fromString(String texto) {
                return null;
            }
        });

        GridPane formulario = new GridPane();
        formulario.setHgap(15);
        formulario.setVgap(12);

        formulario.add(new Label("Dirección:"), 0, 0);
        formulario.add(campoDescripcion, 1, 0);

        formulario.add(new Label("Localidad:"), 0, 1);
        formulario.add(comboLocalidades, 1, 1);

        Button botonAgregar = new Button("Agregar dirección");
        botonAgregar.getStyleClass().add("cliente-boton-principal");
        botonAgregar.setOnAction(e -> agregarDireccion());

        formulario.add(botonAgregar, 1, 2);

        getChildren().addAll(titulo, formulario);
    }

    private void construirTabla() {

        Label titulo = new Label("Mis direcciones registradas");
        titulo.getStyleClass().add("cliente-subtitulo");

        tablaDirecciones = new TableView<>();
        tablaDirecciones.setItems(datosTabla);
        tablaDirecciones.setPrefHeight(250);

        TableColumn<Direccion, String> columnaDescripcion =
            new TableColumn<>("Dirección");

        columnaDescripcion.setCellValueFactory(
            new PropertyValueFactory<>("descripcion")
        );

        columnaDescripcion.setPrefWidth(300);

        TableColumn<Direccion, String> columnaLocalidad =
            new TableColumn<>("Localidad");

        columnaLocalidad.setCellValueFactory(fila -> {

            Localidad localidad = fila.getValue().getLocalidad();

            String nombre = localidad == null
                ? "Sin localidad"
                : localidad.getNombre();

            return new SimpleStringProperty(nombre);
        });

        columnaLocalidad.setPrefWidth(200);

        tablaDirecciones.getColumns().addAll(
            columnaDescripcion,
            columnaLocalidad
        );

        Button botonEliminar = new Button("Eliminar dirección");
        botonEliminar.getStyleClass().add("cliente-boton-agregar");
        botonEliminar.setOnAction(e -> eliminarDireccion());

        getChildren().addAll(
            titulo,
            tablaDirecciones,
            botonEliminar
        );
    }

    private void agregarDireccion() {

        String descripcion = campoDescripcion.getText().trim();
        Localidad localidad = comboLocalidades.getValue();

        if (descripcion.isEmpty()) {
            mostrarMensaje("Escribe una dirección.");
            return;
        }

        if (localidad == null) {
            mostrarMensaje("Selecciona una localidad.");
            return;
        }

        int nuevoId = 1;

        for (Direccion direccion : cliente.getDireccion()) {

            if (direccion.getId() >= nuevoId) {
                nuevoId = direccion.getId() + 1;
            }
        }

        Direccion nueva = new Direccion(
            nuevoId,
            descripcion,
            localidad
        );

        cliente.agregarDireccion(nueva);

        datosTabla.add(nueva);

        persistencia.guardarDatos(restaurante);

        campoDescripcion.clear();
        comboLocalidades.getSelectionModel().clearSelection();

        mostrarMensaje("La dirección se registró correctamente.");
    }

    private void eliminarDireccion() {

        Direccion seleccionada =
            tablaDirecciones.getSelectionModel().getSelectedItem();

        if (seleccionada == null) {
            mostrarMensaje("Selecciona una dirección de la tabla.");
            return;
        }

        cliente.eliminarDireccion(seleccionada);
        datosTabla.remove(seleccionada);

        persistencia.guardarDatos(restaurante);

        mostrarMensaje("La dirección fue eliminada.");
    }

    private void mostrarMensaje(String mensaje) {

        javafx.scene.control.Alert alerta =
            new javafx.scene.control.Alert(
                javafx.scene.control.Alert.AlertType.INFORMATION
            );

        alerta.setTitle("Mis direcciones");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}

