package com.mycompany.restauranteapp.view.administrador;

import com.mycompany.restauranteapp.model.ArchivoPersistencia;
import com.mycompany.restauranteapp.model.Reserva;
import com.mycompany.restauranteapp.model.Restaurante;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;

/**
 * Vista administrativa para agendar, reprogramar, cancelar y eliminar reservas de mesas.
 *
 * <p>Intención: Proveer al Administrador control sobre la agenda de {@code Reserva},
 * validando formatos horarios ISO ({@code HH:mm}), calculando métricas de reservas activas
 * y programadas para la fecha actual, y permitiendo anular sin borrar el registro histórico.</p>
 */
public class ReservasView extends VBox {

    private final Restaurante restaurante;
    private final ArchivoPersistencia persistencia;
    private final ObservableList<Reserva> datosTabla;

    private Label lblTotalReservasVal;
    private Label lblActivasVal;
    private Label lblHoyVal;

    private Label lblTituloForm;
    private DatePicker pickerFecha;
    private TextField campoHora;
    private TextField campoPersonas;
    private Button btnGuardar;
    private Button btnCancelarReserva;

    private TableView<Reserva> tablaReservas;
    private Reserva reservaSeleccionada = null;

    private static final String SVG_EDITAR = "M3 17.25V21h3.75L17.81 9.94l-3.75-3.75L3 17.25zM20.71 7.04c.39-.39.39-1.02 0-1.41l-2.34-2.34a.995.995 0 0 0-1.41 0l-1.83 1.83 3.75 3.75 1.83-1.83z";
    private static final String SVG_ELIMINAR = "M6 19c0 1.1.9 2 2 2h8c1.1 0 2-.9 2-2V7H6v12zM19 4h-3.5l-1-1h-5l-1 1H5v2h14V4z";

    public ReservasView(Restaurante restaurante, ArchivoPersistencia persistencia) {
        this.restaurante = restaurante;
        this.persistencia = persistencia;
        this.datosTabla = FXCollections.observableArrayList(restaurante.getReservas());

        setSpacing(16);
        setPadding(new Insets(14, 24, 24, 24));
        setMinWidth(0);
        setMaxWidth(Double.MAX_VALUE);
        setStyle("-fx-background-color: #FAF6F0;");

        construirCabeceraYMetricas();

        GridPane cuerpo = new GridPane();
        cuerpo.setHgap(16);
        cuerpo.setMinWidth(0);
        cuerpo.setMaxWidth(Double.MAX_VALUE);
        VBox.setVgrow(cuerpo, Priority.ALWAYS);

        ColumnConstraints colIzq = new ColumnConstraints();
        colIzq.setPercentWidth(32);
        colIzq.setMinWidth(0);

        ColumnConstraints colDer = new ColumnConstraints();
        colDer.setPercentWidth(68);
        colDer.setMinWidth(0);

        cuerpo.getColumnConstraints().addAll(colIzq, colDer);
        cuerpo.add(construirPanelFormulario(), 0, 0);
        cuerpo.add(construirPanelTabla(), 1, 0);

        getChildren().add(cuerpo);
        actualizarMetricas();
    }

    private void construirCabeceraYMetricas() {
        VBox textos = new VBox(4);
        Label titulo = new Label("Gestión de Reservas");
        titulo.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #2B1E16;");

        Label descripcion = new Label("Programa, reprograma o cancela las reservas de mesas del restaurante");
        descripcion.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 12.5px; -fx-text-fill: #6E5849;");
        textos.getChildren().addAll(titulo, descripcion);

        Region espaciador = new Region();
        HBox.setHgrow(espaciador, Priority.ALWAYS);

        HBox kpis = new HBox(12);
        kpis.setAlignment(Pos.CENTER_RIGHT);

        lblTotalReservasVal = new Label("0 Reservas");
        kpis.getChildren().add(crearTarjetaKpi("Total Historial", lblTotalReservasVal));

        lblActivasVal = new Label("0 Activas");
        lblActivasVal.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #1E7E3E;");
        kpis.getChildren().add(crearTarjetaKpi("Confirmadas", lblActivasVal));

        lblHoyVal = new Label("0 Hoy");
        lblHoyVal.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #B57F1E;");
        kpis.getChildren().add(crearTarjetaKpi("Para Hoy", lblHoyVal));

        HBox filaArriba = new HBox(textos, espaciador, kpis);
        filaArriba.setAlignment(Pos.CENTER_LEFT);
        getChildren().add(filaArriba);
    }

    private VBox crearTarjetaKpi(String etiqueta, Label valor) {
        VBox tarjeta = new VBox(3);
        tarjeta.setPrefWidth(125);
        tarjeta.setPadding(new Insets(8, 12, 10, 12));
        tarjeta.setStyle(
            "-fx-background-color: #FFFFFF; "
            + "-fx-border-color: #B92620 #E6DDD0 #E6DDD0 #E6DDD0; "
            + "-fx-border-width: 3 1 1 1; "
            + "-fx-border-radius: 8; "
            + "-fx-background-radius: 8; "
            + "-fx-effect: dropshadow(gaussian, rgba(35, 20, 10, 0.03), 6, 0, 0, 1);"
        );

        Label lblEtiqueta = new Label(etiqueta);
        lblEtiqueta.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 11px; -fx-text-fill: #6E5849;");

        if (!valor.getStyle().contains("-fx-font-size")) {
            valor.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2B1E16;");
        }

        tarjeta.getChildren().addAll(lblEtiqueta, valor);
        return tarjeta;
    }

    private VBox construirPanelFormulario() {
        VBox tarjeta = new VBox(13);
        tarjeta.setPadding(new Insets(16, 18, 18, 18));
        tarjeta.setStyle(
            "-fx-background-color: #FFFFFF; "
            + "-fx-border-color: #B92620 #E6DDD0 #E6DDD0 #E6DDD0; "
            + "-fx-border-width: 3 1 1 1; "
            + "-fx-border-radius: 10; "
            + "-fx-background-radius: 10; "
            + "-fx-effect: dropshadow(gaussian, rgba(35, 20, 10, 0.04), 8, 0, 0, 2);"
        );

        lblTituloForm = new Label("Datos de la reserva");
        lblTituloForm.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 14.5px; -fx-font-weight: bold; -fx-text-fill: #2B1E16;");

        pickerFecha = new DatePicker(LocalDate.now());
        pickerFecha.setMaxWidth(Double.MAX_VALUE);
        pickerFecha.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 13px; -fx-background-radius: 6; -fx-border-color: #DCD3C6; -fx-border-radius: 6; -fx-background-color: #FFFFFF;");

        campoHora = new TextField();
        campoHora.setPromptText("HH:mm (Ej: 19:30)");
        campoHora.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 13px; -fx-padding: 7 10; -fx-background-radius: 6; -fx-border-color: #DCD3C6; -fx-border-radius: 6; -fx-background-color: #FFFFFF;");

        campoPersonas = new TextField();
        campoPersonas.setPromptText("Ej: 4");
        campoPersonas.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 13px; -fx-padding: 7 10; -fx-background-radius: 6; -fx-border-color: #DCD3C6; -fx-border-radius: 6; -fx-background-color: #FFFFFF;");

        btnGuardar = new Button("Registrar reserva");
        btnGuardar.setMaxWidth(Double.MAX_VALUE);
        btnGuardar.setStyle("-fx-background-color: #B92620; -fx-text-fill: #FFFFFF; -fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 13px; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 10; -fx-cursor: hand;");
        btnGuardar.setOnAction(e -> guardarOActualizar());

        btnCancelarReserva = new Button("Cancelar reserva");
        btnCancelarReserva.setMaxWidth(Double.MAX_VALUE);
        btnCancelarReserva.setVisible(false);
        btnCancelarReserva.setManaged(false);
        btnCancelarReserva.setStyle("-fx-background-color: #FBEAE8; -fx-text-fill: #B92620; -fx-border-color: #F3C4BF; -fx-border-radius: 8; -fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 12.5px; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 8; -fx-cursor: hand;");
        btnCancelarReserva.setOnAction(e -> cancelarSeleccionada());

        Button btnLimpiar = new Button("Limpiar campos");
        btnLimpiar.setMaxWidth(Double.MAX_VALUE);
        btnLimpiar.setStyle("-fx-background-color: #FAF6F0; -fx-text-fill: #4A3C31; -fx-border-color: #DCD3C6; -fx-border-radius: 8; -fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 12.5px; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 8; -fx-cursor: hand;");
        btnLimpiar.setOnAction(e -> limpiarCampos());

        tarjeta.getChildren().addAll(
            lblTituloForm,
            new VBox(3, crearEtiqueta("Fecha de reserva"), pickerFecha),
            new VBox(3, crearEtiqueta("Hora (formato 24h)"), campoHora),
            new VBox(3, crearEtiqueta("Número de personas"), campoPersonas),
            new VBox(8, btnGuardar, btnCancelarReserva, btnLimpiar)
        );
        return tarjeta;
    }

    private VBox construirPanelTabla() {
        VBox tarjeta = new VBox(12);
        tarjeta.setPadding(new Insets(16, 18, 18, 18));
        tarjeta.setStyle(
            "-fx-background-color: #FFFFFF; "
            + "-fx-border-color: #E6DDD0; "
            + "-fx-border-width: 1; "
            + "-fx-border-radius: 10; "
            + "-fx-background-radius: 10; "
            + "-fx-effect: dropshadow(gaussian, rgba(35, 20, 10, 0.04), 8, 0, 0, 2);"
        );

        VBox titulos = new VBox(2);
        Label tituloTabla = new Label("Reservas registradas");
        tituloTabla.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #2B1E16;");
        Label subtituloTabla = new Label("Agenda de mesas reservadas");
        subtituloTabla.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 12px; -fx-text-fill: #7C6A5B;");
        titulos.getChildren().addAll(tituloTabla, subtituloTabla);

        tablaReservas = new TableView<>(datosTabla);
        VBox.setVgrow(tablaReservas, Priority.ALWAYS);
        tablaReservas.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Reserva, String> colId = new TableColumn<>("Código");
        colId.setCellValueFactory(new PropertyValueFactory<>("idReserva"));
        colId.setStyle("-fx-font-weight: bold;");

        TableColumn<Reserva, LocalDate> colFecha = new TableColumn<>("Fecha");
        colFecha.setCellValueFactory(new PropertyValueFactory<>("fecha"));

        TableColumn<Reserva, LocalTime> colHora = new TableColumn<>("Hora");
        colHora.setCellValueFactory(new PropertyValueFactory<>("hora"));

        TableColumn<Reserva, String> colPersonas = new TableColumn<>("Comensales");
        colPersonas.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNumPersonas() + " personas"));

        TableColumn<Reserva, Boolean> colEstado = new TableColumn<>("Estado");
        colEstado.setCellValueFactory(c -> new SimpleObjectProperty<>(
                c.getValue().getIdReserva() == null || !c.getValue().getIdReserva().endsWith(" - CANCELADA")
        ));
        colEstado.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Boolean activa, boolean empty) {
                super.updateItem(activa, empty);
                if (empty || activa == null) {
                    setGraphic(null);
                } else {
                    Label pill = new Label(activa ? "Activa" : "Cancelada");
                    pill.setStyle(
                        (activa
                            ? "-fx-background-color: #E2F3E8; -fx-text-fill: #1E7E3E;"
                            : "-fx-background-color: #FBEAE8; -fx-text-fill: #B92620;")
                        + " -fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 3 9; -fx-background-radius: 6;"
                    );
                    setGraphic(pill);
                }
            }
        });

        TableColumn<Reserva, Reserva> colAcciones = new TableColumn<>("Acciones");
        colAcciones.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue()));
        colAcciones.setMaxWidth(85);
        colAcciones.setMinWidth(85);
        colAcciones.setCellFactory(col -> new TableCell<>() {
            private final Button btnEdit = new Button("", crearIconoSvg(SVG_EDITAR, 13, "#5A4B3F"));
            private final Button btnDel = new Button("", crearIconoSvg(SVG_ELIMINAR, 13, "#B92620"));
            private final HBox caja = new HBox(8, btnEdit, btnDel);

            {
                caja.setAlignment(Pos.CENTER);
                btnEdit.setStyle("-fx-background-color: transparent; -fx-padding: 4; -fx-cursor: hand;");
                btnDel.setStyle("-fx-background-color: transparent; -fx-padding: 4; -fx-cursor: hand;");
                btnEdit.setOnAction(e -> { if (getItem() != null) seleccionarReserva(getItem()); });
                btnDel.setOnAction(e -> { if (getItem() != null) confirmarEliminar(getItem()); });
            }

            @Override
            protected void updateItem(Reserva item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty || item == null ? null : caja);
            }
        });

        tablaReservas.getColumns().addAll(colId, colFecha, colHora, colPersonas, colEstado, colAcciones);
        tablaReservas.getSelectionModel().selectedItemProperty().addListener((obs, ant, sel) -> {
            if (sel != null) seleccionarReserva(sel);
        });

        tarjeta.getChildren().addAll(titulos, tablaReservas);
        return tarjeta;
    }

    private void seleccionarReserva(Reserva sel) {
        reservaSeleccionada = sel;
        pickerFecha.setValue(sel.getFecha());
        campoHora.setText(sel.getHora() != null ? sel.getHora().toString() : "");
        campoPersonas.setText(String.valueOf(sel.getNumPersonas()));

        lblTituloForm.setText("Editando: " + sel.getIdReserva());
        btnGuardar.setText("Actualizar reserva");
        btnGuardar.setStyle("-fx-background-color: #C99B42; -fx-text-fill: #1F1A17; -fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 13px; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 10; -fx-cursor: hand;");

        boolean yaCancelada = sel.getIdReserva() != null && sel.getIdReserva().endsWith(" - CANCELADA");
        btnCancelarReserva.setVisible(!yaCancelada);
        btnCancelarReserva.setManaged(!yaCancelada);
    }

    /**
     * Valida fecha, formato horario {@code LocalTime} (24h) y cantidad de comensales antes
     * de registrar o reprogramar la reserva.
     */
    private void guardarOActualizar() {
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
            if (personas <= 0) {
                mostrarMensaje("El número de personas debe ser mayor que cero.");
                return;
            }
        } catch (NumberFormatException e) {
            mostrarMensaje("El número de personas debe ser un entero.");
            return;
        }

        if (reservaSeleccionada != null) {
            reservaSeleccionada.setFecha(fecha);
            reservaSeleccionada.setHora(hora);
            reservaSeleccionada.setNumPersonas(personas);
            tablaReservas.refresh();
            mostrarMensaje("Reserva actualizada correctamente.");
        } else {
            Reserva nueva = new Reserva(fecha, hora, personas);
            restaurante.agregarReserva(nueva);
            datosTabla.add(nueva);
            mostrarMensaje("Reserva registrada correctamente.");
        }

        if (persistencia != null) persistencia.guardarDatos(restaurante);
        actualizarMetricas();
        limpiarCampos();
    }

    /**
     * Marca la reserva seleccionada como cancelada mediante el sufijo estándar del modelo
     * conservando su trazabilidad en la tabla histórica.
     */
    private void cancelarSeleccionada() {
        if (reservaSeleccionada != null) {
            reservaSeleccionada.cancelarReserva();
            tablaReservas.refresh();
            if (persistencia != null) persistencia.guardarDatos(restaurante);
            actualizarMetricas();
            limpiarCampos();
        }
    }

    private void confirmarEliminar(Reserva r) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Eliminar reserva");
        confirm.setHeaderText(null);
        confirm.setContentText("¿Eliminar esta reserva permanentemente?");
        confirm.showAndWait().ifPresent(res -> {
            if (res == ButtonType.OK) {
                restaurante.getReservas().remove(r);
                datosTabla.remove(r);
                if (persistencia != null) persistencia.guardarDatos(restaurante);
                actualizarMetricas();
                if (reservaSeleccionada == r) limpiarCampos();
            }
        });
    }

    private void actualizarMetricas() {
        List<Reserva> lista = restaurante.getReservas();
        int activas = 0;
        int hoy = 0;
        LocalDate fechaHoy = LocalDate.now();
        for (Reserva r : lista) {
            boolean esActiva = r.getIdReserva() == null || !r.getIdReserva().endsWith(" - CANCELADA");
            if (esActiva) {
                activas++;
                if (fechaHoy.equals(r.getFecha())) hoy++;
            }
        }
        lblTotalReservasVal.setText(lista.size() + " Reservas");
        lblActivasVal.setText(activas + " Activas");
        lblHoyVal.setText(hoy + " Hoy");
    }

    private void limpiarCampos() {
        reservaSeleccionada = null;
        pickerFecha.setValue(LocalDate.now());
        campoHora.clear();
        campoPersonas.clear();
        lblTituloForm.setText("Datos de la reserva");
        btnGuardar.setText("Registrar reserva");
        btnGuardar.setStyle("-fx-background-color: #B92620; -fx-text-fill: #FFFFFF; -fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 13px; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 10; -fx-cursor: hand;");
        btnCancelarReserva.setVisible(false);
        btnCancelarReserva.setManaged(false);
        tablaReservas.getSelectionModel().clearSelection();
    }

    private Label crearEtiqueta(String texto) {
        Label lbl = new Label(texto);
        lbl.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 11.5px; -fx-font-weight: 600; -fx-text-fill: #5A4B3F;");
        return lbl;
    }

    private SVGPath crearIconoSvg(String pathData, double tamano, String colorHex) {
        SVGPath svg = new SVGPath();
        svg.setContent(pathData);
        svg.setFill(Color.web(colorHex));
        double escala = tamano / 24.0;
        svg.setScaleX(escala);
        svg.setScaleY(escala);
        return svg;
    }

    private void mostrarMensaje(String msg) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("Reservas");
        alerta.setHeaderText(null);
        alerta.setContentText(msg);
        alerta.showAndWait();
    }
}



