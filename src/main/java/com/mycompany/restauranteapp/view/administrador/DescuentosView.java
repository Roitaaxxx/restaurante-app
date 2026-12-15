package com.mycompany.restauranteapp.view.administrador;

import com.mycompany.restauranteapp.model.ArchivoPersistencia;
import com.mycompany.restauranteapp.model.Categoria;
import com.mycompany.restauranteapp.model.Descuento;
import com.mycompany.restauranteapp.model.GestionDescuento;
import com.mycompany.restauranteapp.model.Restaurante;
import java.time.DayOfWeek;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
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
import javafx.util.StringConverter;

/**
 * Vista administrativa para configurar y auditar las políticas promocionales del restaurante.
 *
 * <p>Intención: Permitir al Administrador definir reglas de descuento vinculadas a un
 * {@code DayOfWeek} y a una {@code Categoria} específica del menú, garantizando unicidad
 * por combinación día/categoría y persistiendo la configuración en {@code GestionDescuento}.</p>
 */
public class DescuentosView extends VBox {

    private final Restaurante restaurante;
    private final ArchivoPersistencia persistencia;
    private final GestionDescuento gestionDescuento;
    private final ObservableList<Descuento> datosTabla;

    private Label lblTotalPromosVal;
    private Label lblActivasVal;
    private Label lblMayorDescVal;

    private Label lblTituloForm;
    private TextField campoId;
    private TextField campoNombre;
    private TextField campoPorcentaje;
    private ComboBox<DayOfWeek> comboDia;
    private ComboBox<Categoria> comboCategoria;
    private CheckBox checkActivo;
    private Button btnGuardar;

    private TableView<Descuento> tablaDescuentos;
    private Descuento descuentoSeleccionado = null;

    private static final String SVG_EDITAR = "M3 17.25V21h3.75L17.81 9.94l-3.75-3.75L3 17.25zM20.71 7.04c.39-.39.39-1.02 0-1.41l-2.34-2.34a.995.995 0 0 0-1.41 0l-1.83 1.83 3.75 3.75 1.83-1.83z";
    private static final String SVG_ELIMINAR = "M6 19c0 1.1.9 2 2 2h8c1.1 0 2-.9 2-2V7H6v12zM19 4h-3.5l-1-1h-5l-1 1H5v2h14V4z";

    public DescuentosView(Restaurante restaurante, ArchivoPersistencia persistencia) {
        this.restaurante = restaurante;
        this.persistencia = persistencia;

        if (restaurante.getGestionDescuentos() == null) {
            restaurante.setGestionDescuentos(new GestionDescuento());
        }
        this.gestionDescuento = restaurante.getGestionDescuentos();
        this.datosTabla = FXCollections.observableArrayList(gestionDescuento.consultarDescuentos());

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
        colIzq.setPercentWidth(33);
        colIzq.setMinWidth(0);

        ColumnConstraints colDer = new ColumnConstraints();
        colDer.setPercentWidth(67);
        colDer.setMinWidth(0);

        cuerpo.getColumnConstraints().addAll(colIzq, colDer);
        cuerpo.add(construirPanelFormulario(), 0, 0);
        cuerpo.add(construirPanelTabla(), 1, 0);

        getChildren().add(cuerpo);
        actualizarMetricas();
    }

    private void construirCabeceraYMetricas() {
        VBox textos = new VBox(4);
        Label titulo = new Label("Gestión de Descuentos");
        titulo.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #2B1E16;");

        Label descripcion = new Label("Configura promociones programadas por día de la semana y categoría");
        descripcion.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 12.5px; -fx-text-fill: #6E5849;");
        textos.getChildren().addAll(titulo, descripcion);

        Region espaciador = new Region();
        HBox.setHgrow(espaciador, Priority.ALWAYS);

        HBox kpis = new HBox(12);
        kpis.setAlignment(Pos.CENTER_RIGHT);

        lblTotalPromosVal = new Label("0 Promos");
        kpis.getChildren().add(crearTarjetaKpi("Total Promociones", lblTotalPromosVal));

        lblActivasVal = new Label("0 Activas");
        lblActivasVal.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #1E7E3E;");
        kpis.getChildren().add(crearTarjetaKpi("Vigentes", lblActivasVal));

        lblMayorDescVal = new Label("0%");
        lblMayorDescVal.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #B57F1E;");
        kpis.getChildren().add(crearTarjetaKpi("Mayor Descuento", lblMayorDescVal));

        HBox filaArriba = new HBox(textos, espaciador, kpis);
        filaArriba.setAlignment(Pos.CENTER_LEFT);
        getChildren().add(filaArriba);
    }

    private VBox crearTarjetaKpi(String etiqueta, Label valor) {
        VBox tarjeta = new VBox(3);
        tarjeta.setPrefWidth(130);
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

    /**
     * Construye el formulario de reglas promocionales empleando {@code StringConverter}
     * localizado al español ({@code Locale("es", "CO")}) para presentar los valores de
     * {@code DayOfWeek} y las entidades {@code Categoria} de forma legible al administrador.
     */
    private VBox construirPanelFormulario() {
        VBox tarjeta = new VBox(11);
        tarjeta.setPadding(new Insets(16, 18, 18, 18));
        tarjeta.setStyle(
            "-fx-background-color: #FFFFFF; "
            + "-fx-border-color: #B92620 #E6DDD0 #E6DDD0 #E6DDD0; "
            + "-fx-border-width: 3 1 1 1; "
            + "-fx-border-radius: 10; "
            + "-fx-background-radius: 10; "
            + "-fx-effect: dropshadow(gaussian, rgba(35, 20, 10, 0.04), 8, 0, 0, 2);"
        );

        lblTituloForm = new Label("Datos del descuento");
        lblTituloForm.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 14.5px; -fx-font-weight: bold; -fx-text-fill: #2B1E16;");

        campoId = crearCampo("Automático si se deja vacío");
        campoNombre = crearCampo("Ej: Martes de Hamburguesas");
        campoPorcentaje = crearCampo("Ej: 15");

        comboDia = new ComboBox<>();
        comboDia.setPromptText("Selecciona día");
        comboDia.setMaxWidth(Double.MAX_VALUE);
        comboDia.getItems().setAll(DayOfWeek.values());
        comboDia.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 13px; -fx-padding: 3 8; -fx-background-radius: 6; -fx-border-color: #DCD3C6; -fx-border-radius: 6; -fx-background-color: #FFFFFF;");
        comboDia.setConverter(new StringConverter<>() {
            @Override
            public String toString(DayOfWeek dia) {
                if (dia == null) return "";
                String texto = dia.getDisplayName(TextStyle.FULL, new Locale("es", "CO"));
                return texto.substring(0, 1).toUpperCase() + texto.substring(1);
            }
            @Override
            public DayOfWeek fromString(String s) { return null; }
        });

        comboCategoria = new ComboBox<>();
        comboCategoria.setPromptText("Selecciona categoría");
        comboCategoria.setMaxWidth(Double.MAX_VALUE);
        comboCategoria.getItems().setAll(restaurante.getMenu().consultarCategorias());
        comboCategoria.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 13px; -fx-padding: 3 8; -fx-background-radius: 6; -fx-border-color: #DCD3C6; -fx-border-radius: 6; -fx-background-color: #FFFFFF;");
        comboCategoria.setConverter(new StringConverter<>() {
            @Override
            public String toString(Categoria c) { return (c != null) ? c.getNombre() : ""; }
            @Override
            public Categoria fromString(String s) { return restaurante.getMenu().buscarCategoria(s); }
        });

        checkActivo = new CheckBox("Descuento activo");
        checkActivo.setSelected(true);
        checkActivo.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 12px; -fx-text-fill: #4A3C31;");

        btnGuardar = new Button("Agregar descuento");
        btnGuardar.setMaxWidth(Double.MAX_VALUE);
        btnGuardar.setStyle("-fx-background-color: #B92620; -fx-text-fill: #FFFFFF; -fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 13px; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 10; -fx-cursor: hand;");
        btnGuardar.setOnAction(e -> guardarOActualizar());

        Button btnLimpiar = new Button("Limpiar campos");
        btnLimpiar.setMaxWidth(Double.MAX_VALUE);
        btnLimpiar.setStyle("-fx-background-color: #FAF6F0; -fx-text-fill: #4A3C31; -fx-border-color: #DCD3C6; -fx-border-radius: 8; -fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 12.5px; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 8; -fx-cursor: hand;");
        btnLimpiar.setOnAction(e -> limpiarCampos());

        HBox filaIdPorc = new HBox(10,
            new VBox(3, crearEtiqueta("ID"), campoId),
            new VBox(3, crearEtiqueta("Porcentaje (%)"), campoPorcentaje)
        );
        HBox.setHgrow(filaIdPorc.getChildren().get(0), Priority.ALWAYS);
        HBox.setHgrow(filaIdPorc.getChildren().get(1), Priority.ALWAYS);

        tarjeta.getChildren().addAll(
            lblTituloForm,
            filaIdPorc,
            new VBox(3, crearEtiqueta("Nombre de la promoción"), campoNombre),
            new VBox(3, crearEtiqueta("Día aplicable"), comboDia),
            new VBox(3, crearEtiqueta("Categoría del menú"), comboCategoria),
            checkActivo,
            new VBox(8, btnGuardar, btnLimpiar)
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
        Label tituloTabla = new Label("Descuentos registrados");
        tituloTabla.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #2B1E16;");
        Label subtituloTabla = new Label("Reglas promocionales aplicadas en caja");
        subtituloTabla.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 12px; -fx-text-fill: #7C6A5B;");
        titulos.getChildren().addAll(tituloTabla, subtituloTabla);

        tablaDescuentos = new TableView<>(datosTabla);
        VBox.setVgrow(tablaDescuentos, Priority.ALWAYS);
        tablaDescuentos.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Descuento, String> colNombre = new TableColumn<>("Promoción");
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colNombre.setStyle("-fx-font-weight: bold;");

        TableColumn<Descuento, Double> colPorc = new TableColumn<>("Descuento");
        colPorc.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getPorcentaje()));
        colPorc.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Double val, boolean empty) {
                super.updateItem(val, empty);
                if (empty || val == null) {
                    setGraphic(null);
                } else {
                    Label badge = new Label(String.format("%.0f%% OFF", val));
                    badge.setStyle("-fx-background-color: #FDF3E2; -fx-text-fill: #B57F1E; -fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 3 8; -fx-background-radius: 6;");
                    setGraphic(badge);
                }
            }
        });

        TableColumn<Descuento, String> colDia = new TableColumn<>("Día");
        colDia.setCellValueFactory(cell -> {
            DayOfWeek d = cell.getValue().getDia();
            if (d == null) return new SimpleStringProperty("");
            String texto = d.getDisplayName(TextStyle.FULL, new Locale("es", "CO"));
            return new SimpleStringProperty(texto.substring(0, 1).toUpperCase() + texto.substring(1));
        });

        TableColumn<Descuento, String> colCat = new TableColumn<>("Categoría");
        colCat.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getCategoria() != null ? cell.getValue().getCategoria().getNombre() : "Sin categoría"
        ));

        TableColumn<Descuento, Boolean> colEstado = new TableColumn<>("Estado");
        colEstado.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().isActivo()));
        colEstado.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Boolean activo, boolean empty) {
                super.updateItem(activo, empty);
                if (empty || activo == null) {
                    setGraphic(null);
                } else {
                    Label pill = new Label(activo ? "Activo" : "Inactivo");
                    pill.setStyle(
                        (activo
                            ? "-fx-background-color: #E2F3E8; -fx-text-fill: #1E7E3E;"
                            : "-fx-background-color: #FBEAE8; -fx-text-fill: #B92620;")
                        + " -fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 3 9; -fx-background-radius: 6;"
                    );
                    setGraphic(pill);
                }
            }
        });

        TableColumn<Descuento, Descuento> colAcciones = new TableColumn<>("Acciones");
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
                btnEdit.setOnAction(e -> { if (getItem() != null) seleccionarDescuento(getItem()); });
                btnDel.setOnAction(e -> { if (getItem() != null) confirmarEliminar(getItem()); });
            }

            @Override
            protected void updateItem(Descuento item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty || item == null ? null : caja);
            }
        });

        tablaDescuentos.getColumns().addAll(colNombre, colPorc, colDia, colCat, colEstado, colAcciones);
        tablaDescuentos.getSelectionModel().selectedItemProperty().addListener((obs, ant, sel) -> {
            if (sel != null) seleccionarDescuento(sel);
        });

        tarjeta.getChildren().addAll(titulos, tablaDescuentos);
        return tarjeta;
    }

    private void seleccionarDescuento(Descuento sel) {
        descuentoSeleccionado = sel;
        campoId.setText(String.valueOf(sel.getId()));
        campoId.setEditable(false);
        campoNombre.setText(sel.getNombre());
        campoPorcentaje.setText(String.format("%.0f", sel.getPorcentaje()));
        comboDia.setValue(sel.getDia());
        comboCategoria.setValue(sel.getCategoria());
        checkActivo.setSelected(sel.isActivo());

        lblTituloForm.setText("Editando: " + sel.getNombre());
        btnGuardar.setText("Actualizar descuento");
        btnGuardar.setStyle("-fx-background-color: #C99B42; -fx-text-fill: #1F1A17; -fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 13px; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 10; -fx-cursor: hand;");
    }

    /**
     * Valida rango numérico del porcentaje (1..100) y evita conflictos de reglas duplicadas
     * para un mismo par ({@code dia}, {@code categoria}) antes de guardar en persistencia.
     */
    private void guardarOActualizar() {
        String nombre = campoNombre.getText().trim();
        DayOfWeek dia = comboDia.getValue();
        Categoria cat = comboCategoria.getValue();

        if (nombre.isEmpty() || campoPorcentaje.getText().trim().isEmpty() || dia == null || cat == null) {
            mostrarMensaje("Debes completar nombre, porcentaje, día y categoría.");
            return;
        }

        double porcentaje;
        try {
            porcentaje = Double.parseDouble(campoPorcentaje.getText().trim());
            if (porcentaje <= 0 || porcentaje > 100) {
                mostrarMensaje("El porcentaje debe estar entre 1 y 100.");
                return;
            }
        } catch (NumberFormatException e) {
            mostrarMensaje("El porcentaje debe ser un número válido.");
            return;
        }

        if (descuentoSeleccionado != null) {
            for (Descuento d : gestionDescuento.consultarDescuentos()) {
                if (d != descuentoSeleccionado && d.getDia() == dia && d.getCategoria() == cat) {
                    mostrarMensaje("Ya existe otro descuento para ese día y categoría.");
                    return;
                }
            }
            descuentoSeleccionado.setNombre(nombre);
            descuentoSeleccionado.modificarPorcentaje(porcentaje);
            descuentoSeleccionado.modificarDia(dia);
            descuentoSeleccionado.setCategoria(cat);
            if (checkActivo.isSelected()) descuentoSeleccionado.activar();
            else descuentoSeleccionado.desactivar();
            tablaDescuentos.refresh();
            mostrarMensaje("Descuento actualizado correctamente.");
        } else {
            int id = campoId.getText().trim().isEmpty()
                    ? gestionDescuento.consultarDescuentos().stream().mapToInt(Descuento::getId).max().orElse(0) + 1
                    : Integer.parseInt(campoId.getText().trim());
            try {
                Descuento nuevo = new Descuento(id, nombre, porcentaje, dia, cat, checkActivo.isSelected());
                gestionDescuento.agregarDescuento(nuevo);
                datosTabla.add(nuevo);
                mostrarMensaje("Descuento registrado correctamente.");
            } catch (IllegalArgumentException ex) {
                mostrarMensaje(ex.getMessage());
                return;
            }
        }

        if (persistencia != null) persistencia.guardarDatos(restaurante);
        actualizarMetricas();
        limpiarCampos();
    }

    private void confirmarEliminar(Descuento d) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Eliminar descuento");
        confirm.setHeaderText(null);
        confirm.setContentText("¿Eliminar la promoción '" + d.getNombre() + "'?");
        confirm.showAndWait().ifPresent(res -> {
            if (res == ButtonType.OK) {
                gestionDescuento.eliminarDescuento(d);
                datosTabla.remove(d);
                if (persistencia != null) persistencia.guardarDatos(restaurante);
                actualizarMetricas();
                if (descuentoSeleccionado == d) limpiarCampos();
            }
        });
    }

    private void actualizarMetricas() {
        List<Descuento> lista = gestionDescuento.consultarDescuentos();
        int activas = 0;
        double mayor = 0;
        for (Descuento d : lista) {
            if (d.isActivo()) activas++;
            if (d.getPorcentaje() > mayor) mayor = d.getPorcentaje();
        }
        lblTotalPromosVal.setText(lista.size() + " Promos");
        lblActivasVal.setText(activas + " Activas");
        lblMayorDescVal.setText(String.format("%.0f%% OFF", mayor));
    }

    private void limpiarCampos() {
        descuentoSeleccionado = null;
        campoId.clear();
        campoId.setEditable(true);
        campoNombre.clear();
        campoPorcentaje.clear();
        comboDia.getSelectionModel().clearSelection();
        comboCategoria.getSelectionModel().clearSelection();
        checkActivo.setSelected(true);
        lblTituloForm.setText("Datos del descuento");
        btnGuardar.setText("Agregar descuento");
        btnGuardar.setStyle("-fx-background-color: #B92620; -fx-text-fill: #FFFFFF; -fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 13px; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 10; -fx-cursor: hand;");
        tablaDescuentos.getSelectionModel().clearSelection();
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

    private void mostrarMensaje(String msg) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("Descuentos");
        alerta.setHeaderText(null);
        alerta.setContentText(msg);
        alerta.showAndWait();
    }
}