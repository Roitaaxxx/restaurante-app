package com.mycompany.restauranteapp.view.administrador;

import com.mycompany.restauranteapp.model.Localidad;
import com.mycompany.restauranteapp.model.Restaurante;
import com.mycompany.restauranteapp.model.ArchivoPersistencia;

import java.io.InputStream;
import java.util.ArrayList;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class LocalidadesView extends VBox {

    private ArrayList<Localidad> localidades;
    private ObservableList<Localidad> datosTabla;
    private Restaurante restaurante;
    private ArchivoPersistencia persistencia;

    private TableView<Localidad> tablaLocalidades;

    private TextField campoNombre;
    private TextField campoValor;

    private Localidad localidadSeleccionada;

    public LocalidadesView(Restaurante restaurante, ArchivoPersistencia persistencia) {
        this.restaurante = restaurante;
        this.persistencia = persistencia;
        this.localidades = restaurante.getLocalidades();
        this.datosTabla = FXCollections.observableArrayList(localidades);

        setSpacing(20);
        setPadding(new Insets(28, 36, 36, 36));
        setStyle("-fx-background-color: #FAF6F0;");

        construirEncabezado();
        construirFormulario();
        construirTabla();
    }

    private void guardarCambios() {
        persistencia.guardarDatos(restaurante);
    }

    private void construirEncabezado() {
        VBox textos = new VBox(4);
        Label titulo = new Label("Gestión de localidades");
        titulo.getStyleClass().add("admin-titulo-principal");

        Label descripcion = new Label("Registra las zonas de domicilio y establece su costo.");
        descripcion.getStyleClass().add("admin-descripcion");
        textos.getChildren().addAll(titulo, descripcion);

        Region espaciador = new Region();
        HBox.setHgrow(espaciador, Priority.ALWAYS);

        HBox cabecera = new HBox(12, textos, espaciador);
        cabecera.setAlignment(Pos.CENTER_LEFT);

        InputStream flujoLogo = getClass().getResourceAsStream("/com/mycompany/restauranteapp/images/logo-antojados.png");
        if (flujoLogo != null) {
            ImageView logoMini = new ImageView(new Image(flujoLogo));
            logoMini.setFitWidth(56);
            logoMini.setFitHeight(42);
            logoMini.setPreserveRatio(true);
            cabecera.getChildren().add(logoMini);
        }

        getChildren().add(cabecera);
    }

    private void construirFormulario() {
        Label tituloFormulario = new Label("Datos de la localidad");
        tituloFormulario.getStyleClass().add("admin-subtitulo");

        campoNombre = new TextField();
        campoNombre.setPromptText("Nombre de la localidad");
        campoNombre.setPrefWidth(260);

        campoValor = new TextField();
        campoValor.setPromptText("Valor del domicilio");
        campoValor.setPrefWidth(260);

        Label lblNombre = new Label("Nombre:");
        lblNombre.getStyleClass().add("form-label");

        Label lblValor = new Label("Costo del domicilio:");
        lblValor.getStyleClass().add("form-label");

        GridPane formulario = new GridPane();
        formulario.setHgap(15);
        formulario.setVgap(12);
        formulario.add(lblNombre, 0, 0);
        formulario.add(campoNombre, 1, 0);
        formulario.add(lblValor, 0, 1);
        formulario.add(campoValor, 1, 1);

        Button botonAgregar = new Button("Agregar localidad");
        botonAgregar.getStyleClass().add("admin-boton-principal");
        botonAgregar.setOnAction(e -> agregarLocalidad());

        Button botonModificar = new Button("Guardar cambios");
        botonModificar.getStyleClass().add("admin-boton-secundario");
        botonModificar.setOnAction(e -> modificarLocalidad());

        Button botonEliminar = new Button("Eliminar");
        botonEliminar.getStyleClass().add("admin-boton-secundario");
        botonEliminar.setOnAction(e -> eliminarLocalidad());

        Button botonLimpiar = new Button("Limpiar");
        botonLimpiar.getStyleClass().add("admin-boton-secundario");
        botonLimpiar.setOnAction(e -> limpiarCampos());

        HBox botones = new HBox(10, botonAgregar, botonModificar, botonEliminar, botonLimpiar);

        VBox tarjetaForm = new VBox(15, tituloFormulario, formulario, botones);
        tarjetaForm.getStyleClass().add("admin-tarjeta");
        tarjetaForm.setPadding(new Insets(22));

        getChildren().add(tarjetaForm);
    }

    private void construirTabla() {
        Label tituloTabla = new Label("Localidades registradas");
        tituloTabla.getStyleClass().add("admin-subtitulo");

        tablaLocalidades = new TableView<>();
        tablaLocalidades.setItems(datosTabla);
        tablaLocalidades.setPrefHeight(270);

        TableColumn<Localidad, String> columnaNombre = new TableColumn<>("Localidad");
        columnaNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        columnaNombre.setPrefWidth(350);

        TableColumn<Localidad, Number> columnaValor = new TableColumn<>("Costo del domicilio");
        columnaValor.setCellValueFactory(new PropertyValueFactory<>("valorDomicilio"));
        columnaValor.setPrefWidth(250);

        tablaLocalidades.getColumns().addAll(columnaNombre, columnaValor);

        tablaLocalidades.getSelectionModel()
            .selectedItemProperty()
            .addListener((observable, anterior, seleccionada) -> {
                if (seleccionada != null) {
                    localidadSeleccionada = seleccionada;
                    campoNombre.setText(seleccionada.getNombre());
                    campoValor.setText(String.valueOf(seleccionada.getValorDomicilio()));
                }
            });

        VBox tarjetaTabla = new VBox(12, tituloTabla, tablaLocalidades);
        tarjetaTabla.getStyleClass().add("admin-tarjeta");
        tarjetaTabla.setPadding(new Insets(22));

        getChildren().add(tarjetaTabla);
    }

    private void agregarLocalidad() {
        String nombre = campoNombre.getText().trim();

        if (nombre.isEmpty() || campoValor.getText().trim().isEmpty()) {
            mostrarMensaje("Debes completar todos los campos.");
            return;
        }

        double valor;
        try {
            valor = Double.parseDouble(campoValor.getText().trim());
        } catch (NumberFormatException e) {
            mostrarMensaje("El costo debe ser un número válido.");
            return;
        }

        if (valor <= 0) {
            mostrarMensaje("El costo del domicilio debe ser mayor que cero.");
            return;
        }

        if (buscarLocalidad(nombre) != null) {
            mostrarMensaje("Ya existe una localidad con ese nombre.");
            return;
        }

        Localidad nueva = new Localidad(nombre, valor);
        localidades.add(nueva);
        datosTabla.add(nueva);
        guardarCambios();
        limpiarCampos();
    }

    private void modificarLocalidad() {
        if (localidadSeleccionada == null) {
            mostrarMensaje("Selecciona una localidad de la tabla.");
            return;
        }

        String nombre = campoNombre.getText().trim();
        if (nombre.isEmpty() || campoValor.getText().trim().isEmpty()) {
            mostrarMensaje("Debes completar todos los campos.");
            return;
        }

        double valor;
        try {
            valor = Double.parseDouble(campoValor.getText().trim());
        } catch (NumberFormatException e) {
            mostrarMensaje("El costo debe ser un número válido.");
            return;
        }

        if (valor <= 0) {
            mostrarMensaje("El costo del domicilio debe ser mayor que cero.");
            return;
        }

        Localidad encontrada = buscarLocalidad(nombre);
        if (encontrada != null && encontrada != localidadSeleccionada) {
            mostrarMensaje("Ya existe otra localidad con ese nombre.");
            return;
        }

        localidadSeleccionada.setNombre(nombre);
        localidadSeleccionada.modificarValor(valor);

        tablaLocalidades.refresh();
        guardarCambios();
        limpiarCampos();
    }

    private void eliminarLocalidad() {
        if (localidadSeleccionada == null) {
            mostrarMensaje("Selecciona una localidad de la tabla.");
            return;
        }

        localidades.remove(localidadSeleccionada);
        datosTabla.remove(localidadSeleccionada);
        guardarCambios();
        limpiarCampos();
    }

    private Localidad buscarLocalidad(String nombre) {
        for (Localidad localidad : localidades) {
            if (localidad.getNombre().equalsIgnoreCase(nombre)) {
                return localidad;
            }
        }
        return null;
    }

    private void limpiarCampos() {
        campoNombre.clear();
        campoValor.clear();
        tablaLocalidades.getSelectionModel().clearSelection();
        localidadSeleccionada = null;
    }

    private void mostrarMensaje(String mensaje) {
        javafx.scene.control.Alert alerta =
            new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
        alerta.setTitle("Localidades");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}