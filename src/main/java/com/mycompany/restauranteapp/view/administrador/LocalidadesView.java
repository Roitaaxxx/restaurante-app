package com.mycompany.restauranteapp.view.administrador;

import com.mycompany.restauranteapp.model.ArchivoPersistencia;
import com.mycompany.restauranteapp.model.Localidad;
import com.mycompany.restauranteapp.model.Restaurante;
import java.util.ArrayList;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;

/**
 * Vista administrativa para gestionar las zonas de cobertura de domicilios y sus tarifas.
 *
 * <p>Intención: Permitir al Administrador crear, editar y eliminar instancias de
 * {@code Localidad} en {@code Restaurante}, validando que los nombres de barrio/zona
 * sean únicos y manteniendo actualizados en tiempo real los KPIs de cobertura y tarifa
 * promedio de envío.</p>
 */
public class LocalidadesView extends VBox {

    private final ArrayList<Localidad> localidades;
    private final ObservableList<Localidad> datosTabla;
    private final Restaurante restaurante;
    private final ArchivoPersistencia persistencia;

    private Label lblTotalZonasVal;
    private Label lblTarifaPromVal;

    private Label lblTituloForm;
    private TextField campoNombre;
    private TextField campoValor;
    private Button btnGuardar;

    private TableView<Localidad> tablaLocalidades;
    private Localidad localidadSeleccionada = null;

    private static final String SVG_EDITAR = "M3 17.25V21h3.75L17.81 9.94l-3.75-3.75L3 17.25zM20.71 7.04c.39-.39.39-1.02 0-1.41l-2.34-2.34a.995.995 0 0 0-1.41 0l-1.83 1.83 3.75 3.75 1.83-1.83z";
    private static final String SVG_ELIMINAR = "M6 19c0 1.1.9 2 2 2h8c1.1 0 2-.9 2-2V7H6v12zM19 4h-3.5l-1-1h-5l-1 1H5v2h14V4z";

    public LocalidadesView(Restaurante restaurante, ArchivoPersistencia persistencia) {
        this.restaurante = restaurante;
        this.persistencia = persistencia;
        this.localidades = restaurante.getLocalidades();
        this.datosTabla = FXCollections.observableArrayList(localidades);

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
        Label titulo = new Label("Gestión de Localidades");
        titulo.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #2B1E16;");

        Label descripcion = new Label("Configura las zonas de cobertura de domicilios y sus tarifas de envío");
        descripcion.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 12.5px; -fx-text-fill: #6E5849;");
        textos.getChildren().addAll(titulo, descripcion);

        Region espaciador = new Region();
        HBox.setHgrow(espaciador, Priority.ALWAYS);

        HBox kpis = new HBox(12);
        kpis.setAlignment(Pos.CENTER_RIGHT);

        lblTotalZonasVal = new Label("0 Zonas");
        kpis.getChildren().add(crearTarjetaKpi("Zonas Activas", lblTotalZonasVal));

        lblTarifaPromVal = new Label("$0");
        lblTarifaPromVal.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #1E7E3E;");
        kpis.getChildren().add(crearTarjetaKpi("Tarifa Promedio", lblTarifaPromVal));

        HBox filaArriba = new HBox(textos, espaciador, kpis);
        filaArriba.setAlignment(Pos.CENTER_LEFT);
        getChildren().add(filaArriba);
    }

    private VBox crearTarjetaKpi(String etiqueta, Label valor) {
        VBox tarjeta = new VBox(3);
        tarjeta.setPrefWidth(145);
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
        VBox tarjeta = new VBox(14);
        tarjeta.setPadding(new Insets(16, 18, 18, 18));
        tarjeta.setStyle(
            "-fx-background-color: #FFFFFF; "
            + "-fx-border-color: #B92620 #E6DDD0 #E6DDD0 #E6DDD0; "
            + "-fx-border-width: 3 1 1 1; "
            + "-fx-border-radius: 10; "
            + "-fx-background-radius: 10; "
            + "-fx-effect: dropshadow(gaussian, rgba(35, 20, 10, 0.04), 8, 0, 0, 2);"
        );

        lblTituloForm = new Label("Datos de la localidad");
        lblTituloForm.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 14.5px; -fx-font-weight: bold; -fx-text-fill: #2B1E16;");

        campoNombre = crearCampo("Ej: Bocagrande / Centro");
        campoValor = crearCampo("Ej: 5000");

        btnGuardar = new Button("Agregar localidad");
        btnGuardar.setMaxWidth(Double.MAX_VALUE);
        btnGuardar.setStyle("-fx-background-color: #B92620; -fx-text-fill: #FFFFFF; -fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 13px; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 10; -fx-cursor: hand;");
        btnGuardar.setOnAction(e -> guardarOActualizar());

        Button btnLimpiar = new Button("Limpiar campos");
        btnLimpiar.setMaxWidth(Double.MAX_VALUE);
        btnLimpiar.setStyle("-fx-background-color: #FAF6F0; -fx-text-fill: #4A3C31; -fx-border-color: #DCD3C6; -fx-border-radius: 8; -fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 12.5px; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 8; -fx-cursor: hand;");
        btnLimpiar.setOnAction(e -> limpiarCampos());

        Region esp = new Region();
        VBox.setVgrow(esp, Priority.ALWAYS);

        Label lblAyuda = new Label("* El valor configurado se sumará automáticamente a los pedidos a domicilio de esta zona.");
        lblAyuda.setWrapText(true);
        lblAyuda.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 11px; -fx-text-fill: #7C6A5B;");

        tarjeta.getChildren().addAll(
            lblTituloForm,
            new VBox(4, crearEtiqueta("Nombre de zona / barrio"), campoNombre),
            new VBox(4, crearEtiqueta("Costo del domicilio ($)"), campoValor),
            new VBox(8, btnGuardar, btnLimpiar),
            esp,
            lblAyuda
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
        Label tituloTabla = new Label("Localidades registradas");
        tituloTabla.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #2B1E16;");
        Label subtituloTabla = new Label("Zonas habilitadas para entrega a domicilio");
        subtituloTabla.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 12px; -fx-text-fill: #7C6A5B;");
        titulos.getChildren().addAll(tituloTabla, subtituloTabla);

        tablaLocalidades = new TableView<>(datosTabla);
        VBox.setVgrow(tablaLocalidades, Priority.ALWAYS);
        tablaLocalidades.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Localidad, String> colNombre = new TableColumn<>("Zona / Localidad");
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colNombre.setStyle("-fx-font-weight: bold;");

        TableColumn<Localidad, String> colValor = new TableColumn<>("Tarifa de envío");
        colValor.setCellValueFactory(c -> new SimpleStringProperty(
                String.format("$%,.0f COP", c.getValue().getValorDomicilio())
        ));
        colValor.setStyle("-fx-font-weight: bold; -fx-text-fill: #1E7E3E;");

        TableColumn<Localidad, String> colCobertura = new TableColumn<>("Cobertura");
        colCobertura.setCellValueFactory(c -> new SimpleStringProperty("Habilitada"));
        colCobertura.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    Label pill = new Label(item);
                    pill.setStyle("-fx-background-color: #E2F3E8; -fx-text-fill: #1E7E3E; -fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 3 9; -fx-background-radius: 6;");
                    setGraphic(pill);
                }
            }
        });

        TableColumn<Localidad, Localidad> colAcciones = new TableColumn<>("Acciones");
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
                btnEdit.setOnAction(e -> { if (getItem() != null) seleccionarLocalidad(getItem()); });
                btnDel.setOnAction(e -> { if (getItem() != null) confirmarEliminar(getItem()); });
            }

            @Override
            protected void updateItem(Localidad item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty || item == null ? null : caja);
            }
        });

        tablaLocalidades.getColumns().addAll(colNombre, colValor, colCobertura, colAcciones);
        tablaLocalidades.getSelectionModel().selectedItemProperty().addListener((obs, ant, sel) -> {
            if (sel != null) seleccionarLocalidad(sel);
        });

        tarjeta.getChildren().addAll(titulos, tablaLocalidades);
        return tarjeta;
    }

    private void seleccionarLocalidad(Localidad sel) {
        localidadSeleccionada = sel;
        campoNombre.setText(sel.getNombre());
        campoValor.setText(String.format("%.0f", sel.getValorDomicilio()));

        lblTituloForm.setText("Editando: " + sel.getNombre());
        btnGuardar.setText("Actualizar localidad");
        btnGuardar.setStyle("-fx-background-color: #C99B42; -fx-text-fill: #1F1A17; -fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 13px; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 10; -fx-cursor: hand;");
    }

    /**
     * Valida que el costo de envío sea un número estrictamente positivo y que no exista
     * otra localidad con el mismo nombre (insensible a mayúsculas) antes de persistir.
     */
    private void guardarOActualizar() {
        String nombre = campoNombre.getText().trim();
        if (nombre.isEmpty() || campoValor.getText().trim().isEmpty()) {
            mostrarMensaje("Debes completar todos los campos.");
            return;
        }

        double valor;
        try {
            valor = Double.parseDouble(campoValor.getText().trim());
            if (valor <= 0) {
                mostrarMensaje("El costo del domicilio debe ser mayor que cero.");
                return;
            }
        } catch (NumberFormatException e) {
            mostrarMensaje("El costo debe ser un número válido.");
            return;
        }

        if (localidadSeleccionada != null) {
            Localidad encontrada = buscarLocalidad(nombre);
            if (encontrada != null && encontrada != localidadSeleccionada) {
                mostrarMensaje("Ya existe otra localidad con ese nombre.");
                return;
            }
            localidadSeleccionada.setNombre(nombre);
            localidadSeleccionada.modificarValor(valor);
            tablaLocalidades.refresh();
            mostrarMensaje("Localidad actualizada correctamente.");
        } else {
            if (buscarLocalidad(nombre) != null) {
                mostrarMensaje("Ya existe una localidad con ese nombre.");
                return;
            }
            Localidad nueva = new Localidad(nombre, valor);
            localidades.add(nueva);
            datosTabla.add(nueva);
            mostrarMensaje("Localidad agregada correctamente.");
        }

        if (persistencia != null) persistencia.guardarDatos(restaurante);
        actualizarMetricas();
        limpiarCampos();
    }

    private void confirmarEliminar(Localidad loc) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Eliminar localidad");
        confirm.setHeaderText(null);
        confirm.setContentText("¿Eliminar la zona '" + loc.getNombre() + "'?");
        confirm.showAndWait().ifPresent(res -> {
            if (res == ButtonType.OK) {
                localidades.remove(loc);
                datosTabla.remove(loc);
                if (persistencia != null) persistencia.guardarDatos(restaurante);
                actualizarMetricas();
                if (localidadSeleccionada == loc) limpiarCampos();
            }
        });
    }

    private void actualizarMetricas() {
        double suma = 0;
        for (Localidad l : datosTabla) suma += l.getValorDomicilio();
        double prom = datosTabla.isEmpty() ? 0 : suma / datosTabla.size();
        lblTotalZonasVal.setText(datosTabla.size() + " Zonas");
        lblTarifaPromVal.setText(String.format("$%,.0f", prom));
    }

    private Localidad buscarLocalidad(String nombre) {
        for (Localidad l : localidades) {
            if (l.getNombre().equalsIgnoreCase(nombre)) return l;
        }
        return null;
    }

    private void limpiarCampos() {
        localidadSeleccionada = null;
        campoNombre.clear();
        campoValor.clear();
        lblTituloForm.setText("Datos de la localidad");
        btnGuardar.setText("Agregar localidad");
        btnGuardar.setStyle("-fx-background-color: #B92620; -fx-text-fill: #FFFFFF; -fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 13px; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 10; -fx-cursor: hand;");
        tablaLocalidades.getSelectionModel().clearSelection();
    }

    private Label crearEtiqueta(String texto) {
        Label lbl = new Label(texto);
        lbl.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 11.5px; -fx-font-weight: 600; -fx-text-fill: #5A4B3F;");
        return lbl;
    }

    private TextField crearCampo(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 13px; -fx-padding: 7 10; -fx-background-radius: 6; -fx-border-color: #DCD3C6; -fx-border-radius: 6; -fx-background-color: #FFFFFF;");
        return tf;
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

    private void mostrarMensaje(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("Localidades");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}