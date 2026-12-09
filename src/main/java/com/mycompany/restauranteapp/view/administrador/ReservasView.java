/**
 *
 * @author johan
 */
package com.mycompany.restauranteapp.view.administrador;

import com.mycompany.restauranteapp.model.ArchivoPersistencia;
import com.mycompany.restauranteapp.model.Reserva;
import com.mycompany.restauranteapp.model.Restaurante;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class ReservasView extends VBox {

    private final Restaurante restaurante;
    private final ArchivoPersistencia persistencia;
    private final ObservableList<Reserva> datosTabla;

    private TableView<Reserva> tablaReservas;
    private DatePicker pickerFecha;
    private TextField campoHora;
    private TextField campoPersonas;

    private Reserva reservaSeleccionada;

    public ReservasView(Restaurante restaurante, ArchivoPersistencia persistencia) {
        this.restaurante = restaurante;
        this.persistencia = persistencia;
        this.datosTabla = FXCollections.observableArrayList(restaurante.getReservas());

        setSpacing(18);
        setPadding(new Insets(24, 32, 32, 32));
        setMinWidth(0);
        setMaxWidth(Double.MAX_VALUE);
        setStyle("-fx-background-color: #FAF6F0;");

        construirEncabezado();
        construirFormulario();
        construirTabla();
    }

    private void construirEncabezado() {
        VBox textos = new VBox(3);
        Label titulo = new Label("Gestión de reservas");
        titulo.getStyleClass().add("admin-titulo-principal");

        Label descripcion = new Label("Programa, modifica o cancela las reservas de mesas del restaurante.");
        descripcion.getStyleClass().add("admin-descripcion");
        textos.getChildren().addAll(titulo, descripcion);

        Region espaciador = new Region();
        HBox.setHgrow(espaciador, Priority.ALWAYS);

        HBox cabecera = new HBox(14, textos, espaciador, crearInsigniaLogo());
        cabecera.setAlignment(Pos.CENTER_LEFT);
        cabecera.setPadding(new Insets(14, 18, 14, 18));
        cabecera.setStyle(
            "-fx-background-color: #F3ECE1; "
            + "-fx-border-color: #E6DDD0; "
            + "-fx-border-radius: 12; "
            + "-fx-background-radius: 12;"
        );

        getChildren().add(cabecera);
    }

    private HBox crearInsigniaLogo() {
        HBox badge = new HBox(8);
        badge.setAlignment(Pos.CENTER);
        badge.setPadding(new Insets(6, 12, 6, 12));
        badge.setStyle(
            "-fx-background-color: #FFFFFF; "
            + "-fx-border-color: #C99B42; "
            + "-fx-border-width: 1.2; "
            + "-fx-border-radius: 10; "
            + "-fx-background-radius: 10;"
        );

        InputStream flujo = getClass().getResourceAsStream("/com/mycompany/restauranteapp/images/logo-antojados.png");
        if (flujo != null) {
            ImageView visor = new ImageView(new Image(flujo));
            visor.setFitWidth(34);
            visor.setFitHeight(34);
            visor.setPreserveRatio(true);
            badge.getChildren().add(visor);
        }

        Label lbl = new Label("ANTOJADOS");
        lbl.setStyle("-fx-font-weight: bold; -fx-font-size: 11px; -fx-text-fill: #8C130D;");
        badge.getChildren().add(lbl);
        return badge;
    }

    private void construirFormulario() {
        Label tituloFormulario = new Label("Datos de la reserva");
        tituloFormulario.getStyleClass().add("admin-subtitulo");

        pickerFecha = new DatePicker(LocalDate.now());
        pickerFecha.setPrefWidth(200);

        campoHora = new TextField();
        campoHora.setPromptText("HH:mm (Ej: 19:30)");
        campoHora.setPrefWidth(180);

        campoPersonas = new TextField();
        campoPersonas.setPromptText("Ej: 4");
        campoPersonas.setPrefWidth(160);

        GridPane grid = new GridPane();
        grid.setHgap(16);
        grid.setVgap(12);

        grid.add(crearLabel("Fecha:"), 0, 0);
        grid.add(pickerFecha, 1, 0);
        grid.add(crearLabel("Hora (24h):"), 2, 0);
        grid.add(campoHora, 3, 0);
        grid.add(crearLabel("N.° personas:"), 0, 1);
        grid.add(campoPersonas, 1, 1);

        Button btnAgregar = new Button("Registrar reserva");
        btnAgregar.getStyleClass().add("admin-boton-principal");
        btnAgregar.setOnAction(e -> agregarReserva());

        Button btnModificar = new Button("Guardar cambios");
        btnModificar.setStyle("-fx-background-color: #C99B42; -fx-text-fill: #1F1A17; -fx-font-weight: bold; -fx-background-radius: 10; -fx-padding: 10 18; -fx-cursor: hand;");
        btnModificar.setOnAction(e -> modificarReserva());

        Button btnCancelar = new Button("Cancelar reserva");
        btnCancelar.setStyle("-fx-background-color: #F3ECE1; -fx-border-color: #C99B42; -fx-border-width: 1.2; -fx-text-fill: #651A19; -fx-font-weight: bold; -fx-background-radius: 10; -fx-border-radius: 10; -fx-padding: 9 16; -fx-cursor: hand;");
        btnCancelar.setOnAction(e -> cancelarReserva());

        Button btnEliminar = new Button("Eliminar");
        btnEliminar.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #8C130D; -fx-border-width: 1.2; -fx-text-fill: #8C130D; -fx-font-weight: bold; -fx-background-radius: 10; -fx-border-radius: 10; -fx-padding: 9 16; -fx-cursor: hand;");
        btnEliminar.setOnAction(e -> eliminarReserva());

        Button btnLimpiar = new Button("Limpiar");
        btnLimpiar.getStyleClass().add("admin-boton-secundario");
        btnLimpiar.setOnAction(e -> limpiarCampos());

        HBox botones = new HBox(10, btnAgregar, btnModificar, btnCancelar, btnEliminar, btnLimpiar);
        botones.setPadding(new Insets(6, 0, 0, 0));

        VBox tarjetaForm = new VBox(14, tituloFormulario, grid, botones);
        tarjetaForm.getStyleClass().add("admin-tarjeta");
        tarjetaForm.setPadding(new Insets(20, 24, 20, 24));

        getChildren().add(tarjetaForm);
    }

    private void construirTabla() {
        Label tituloTabla = new Label("Reservas registradas");
        tituloTabla.getStyleClass().add("admin-subtitulo");

        tablaReservas = new TableView<>(datosTabla);
        tablaReservas.setPrefHeight(270);
        tablaReservas.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Reserva, String> colId = new TableColumn<>("Código reserva");
        colId.setCellValueFactory(new PropertyValueFactory<>("idReserva"));

        TableColumn<Reserva, LocalDate> colFecha = new TableColumn<>("Fecha");
        colFecha.setCellValueFactory(new PropertyValueFactory<>("fecha"));

        TableColumn<Reserva, LocalTime> colHora = new TableColumn<>("Hora");
        colHora.setCellValueFactory(new PropertyValueFactory<>("hora"));

        TableColumn<Reserva, Integer> colPersonas = new TableColumn<>("Personas");
        colPersonas.setCellValueFactory(new PropertyValueFactory<>("numPersonas"));

        TableColumn<Reserva, String> colEstado = new TableColumn<>("Estado");
        colEstado.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getIdReserva() != null && cell.getValue().getIdReserva().endsWith(" - CANCELADA")
                        ? "Cancelada"
                        : "Activa"
        ));

        tablaReservas.getColumns().addAll(colId, colFecha, colHora, colPersonas, colEstado);

        tablaReservas.getSelectionModel().selectedItemProperty().addListener((obs, ant, sel) -> {
            if (sel != null) {
                reservaSeleccionada = sel;
                pickerFecha.setValue(sel.getFecha());
                campoHora.setText(sel.getHora() != null ? sel.getHora().toString() : "");
                campoPersonas.setText(String.valueOf(sel.getNumPersonas()));
            }
        });

        VBox tarjetaTabla = new VBox(12, tituloTabla, tablaReservas);
        tarjetaTabla.getStyleClass().add("admin-tarjeta");
        tarjetaTabla.setPadding(new Insets(20, 24, 20, 24));

        getChildren().add(tarjetaTabla);
    }

    private void agregarReserva() {
        LocalDate fecha = pickerFecha.getValue();
        String horaTxt = campoHora.getText().trim();
        String personasTxt = campoPersonas.getText().trim();

        if (fecha == null || horaTxt.isEmpty() || personasTxt.isEmpty()) {
            mostrarMensaje("Completa fecha, hora y número de personas.");
            return;
        }

        LocalTime hora;
        try {
            hora = LocalTime.parse(horaTxt);
        } catch (DateTimeParseException e) {
            mostrarMensaje("Formato de hora inválido. Usa HH:mm (ejemplo: 19:30).");
            return;
        }

        int personas;
        try {
            personas = Integer.parseInt(personasTxt);
        } catch (NumberFormatException e) {
            mostrarMensaje("El número de personas debe ser un entero.");
            return;
        }

        if (personas <= 0) {
            mostrarMensaje("El número de personas debe ser mayor que cero.");
            return;
        }

        Reserva nueva = new Reserva(fecha, hora, personas);
        restaurante.agregarReserva(nueva);
        datosTabla.add(nueva);
        guardarCambios();
        limpiarCampos();
    }

    private void modificarReserva() {
        if (reservaSeleccionada == null) {
            mostrarMensaje("Selecciona una reserva de la tabla.");
            return;
        }

        LocalDate fecha = pickerFecha.getValue();
        String horaTxt = campoHora.getText().trim();
        String personasTxt = campoPersonas.getText().trim();

        if (fecha == null || horaTxt.isEmpty() || personasTxt.isEmpty()) {
            mostrarMensaje("Completa todos los campos.");
            return;
        }

        LocalTime hora;
        try {
            hora = LocalTime.parse(horaTxt);
        } catch (DateTimeParseException e) {
            mostrarMensaje("Formato de hora inválido. Usa HH:mm (ejemplo: 19:30).");
            return;
        }

        int personas;
        try {
            personas = Integer.parseInt(personasTxt);
        } catch (NumberFormatException e) {
            mostrarMensaje("El número de personas debe ser un entero.");
            return;
        }

        if (personas <= 0) {
            mostrarMensaje("El número de personas debe ser mayor que cero.");
            return;
        }

        reservaSeleccionada.setFecha(fecha);
        reservaSeleccionada.setHora(hora);
        reservaSeleccionada.setNumPersonas(personas);

        tablaReservas.refresh();
        guardarCambios();
        limpiarCampos();
    }

    private void cancelarReserva() {
        if (reservaSeleccionada == null) {
            mostrarMensaje("Selecciona una reserva de la tabla.");
            return;
        }

        reservaSeleccionada.cancelarReserva();
        tablaReservas.refresh();
        guardarCambios();
        limpiarCampos();
    }

    private void eliminarReserva() {
        if (reservaSeleccionada == null) {
            mostrarMensaje("Selecciona una reserva de la tabla.");
            return;
        }

        restaurante.getReservas().remove(reservaSeleccionada);
        datosTabla.remove(reservaSeleccionada);
        guardarCambios();
        limpiarCampos();
    }

    private Label crearLabel(String texto) {
        Label lbl = new Label(texto);
        lbl.getStyleClass().add("form-label");
        return lbl;
    }

    private void guardarCambios() {
        if (persistencia != null) {
            persistencia.guardarDatos(restaurante);
        }
    }

    private void limpiarCampos() {
        pickerFecha.setValue(LocalDate.now());
        campoHora.clear();
        campoPersonas.clear();
        tablaReservas.getSelectionModel().clearSelection();
        reservaSeleccionada = null;
    }

    private void mostrarMensaje(String msg) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("Reservas");
        alerta.setHeaderText(null);
        alerta.setContentText(msg);
        alerta.showAndWait();
    }
}