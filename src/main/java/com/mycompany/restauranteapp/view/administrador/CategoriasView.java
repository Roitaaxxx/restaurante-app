package com.mycompany.restauranteapp.view.administrador;

import com.mycompany.restauranteapp.model.ArchivoPersistencia;
import com.mycompany.restauranteapp.model.Categoria;
import com.mycompany.restauranteapp.model.Restaurante;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;

/**
 * Vista administrativa para el CRUD completo de las categorías gastronómicas de la carta.
 *
 * <p>Intención: Permitir al Administrador crear, editar y eliminar secciones del {@code Menu}
 * sincronizando en tiempo real el formulario lateral, la tabla interactiva ({@code TableView}),
 * los indicadores clave (KPIs) superiores y la persistencia binaria en disco.</p>
 */
public class CategoriasView extends VBox {

    private final Restaurante restaurante;
    private final ArchivoPersistencia persistencia;
    private final ObservableList<Categoria> datosTabla;

    private Label lblTotalCatVal;
    private Label lblTotalPlatosVal;

    private Label lblTituloForm;
    private TextField campoNombre;
    private TextField campoDescripcion;
    private SelectorImagen selectorImagen;
    private Button btnGuardar;

    private TableView<Categoria> tablaCategorias;
    private Categoria categoriaSeleccionada = null;

    private static final String SVG_EDITAR = "M3 17.25V21h3.75L17.81 9.94l-3.75-3.75L3 17.25zM20.71 7.04c.39-.39.39-1.02 0-1.41l-2.34-2.34a.995.995 0 0 0-1.41 0l-1.83 1.83 3.75 3.75 1.83-1.83z";
    private static final String SVG_ELIMINAR = "M6 19c0 1.1.9 2 2 2h8c1.1 0 2-.9 2-2V7H6v12zM19 4h-3.5l-1-1h-5l-1 1H5v2h14V4z";

    public CategoriasView(Restaurante restaurante, ArchivoPersistencia persistencia) {
        this.restaurante = restaurante;
        this.persistencia = persistencia;
        this.datosTabla = FXCollections.observableArrayList(restaurante.getMenu().consultarCategorias());

        setSpacing(16);
        setPadding(new Insets(14, 24, 24, 24));
        setMinWidth(0);
        setMaxWidth(Double.MAX_VALUE);
        setStyle("-fx-background-color: #FAF6F0;");

        construirCabeceraYMetricas();

        // Distribución responsiva 36% formulario / 64% tabla mediante GridPane porcentual
        GridPane cuerpo = new GridPane();
        cuerpo.setHgap(16);
        cuerpo.setMinWidth(0);
        cuerpo.setMaxWidth(Double.MAX_VALUE);
        VBox.setVgrow(cuerpo, Priority.ALWAYS);

        ColumnConstraints colIzq = new ColumnConstraints();
        colIzq.setPercentWidth(36);
        colIzq.setMinWidth(0);

        ColumnConstraints colDer = new ColumnConstraints();
        colDer.setPercentWidth(64);
        colDer.setMinWidth(0);

        cuerpo.getColumnConstraints().addAll(colIzq, colDer);
        cuerpo.add(construirPanelFormulario(), 0, 0);
        cuerpo.add(construirPanelTabla(), 1, 0);

        getChildren().add(cuerpo);
        actualizarMetricas();
    }

    private void construirCabeceraYMetricas() {
        VBox textos = new VBox(4);
        Label titulo = new Label("Gestión de Categorías");
        titulo.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #2B1E16;");

        Label descripcion = new Label("Organiza las secciones principales de la carta de Antojados");
        descripcion.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 12.5px; -fx-text-fill: #6E5849;");
        textos.getChildren().addAll(titulo, descripcion);

        Region espaciador = new Region();
        HBox.setHgrow(espaciador, Priority.ALWAYS);

        HBox kpis = new HBox(12);
        kpis.setAlignment(Pos.CENTER_RIGHT);

        lblTotalCatVal = new Label("0 Secciones");
        kpis.getChildren().add(crearTarjetaKpi("Categorías", lblTotalCatVal));

        lblTotalPlatosVal = new Label("0 Platos");
        lblTotalPlatosVal.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #B57F1E;");
        kpis.getChildren().add(crearTarjetaKpi("Productos en Carta", lblTotalPlatosVal));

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

    /**
     * Construye el formulario dual (alta/edición) conectando el campo de nombre con
     * {@code SelectorImagen} para sugerir recursos gráficos acordes a lo que digita el usuario.
     */
    private VBox construirPanelFormulario() {
        VBox tarjeta = new VBox(12);
        tarjeta.setPadding(new Insets(16, 18, 18, 18));
        tarjeta.setStyle(
            "-fx-background-color: #FFFFFF; "
            + "-fx-border-color: #B92620 #E6DDD0 #E6DDD0 #E6DDD0; "
            + "-fx-border-width: 3 1 1 1; "
            + "-fx-border-radius: 10; "
            + "-fx-background-radius: 10; "
            + "-fx-effect: dropshadow(gaussian, rgba(35, 20, 10, 0.04), 8, 0, 0, 2);"
        );

        lblTituloForm = new Label("Datos de la categoría");
        lblTituloForm.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 14.5px; -fx-font-weight: bold; -fx-text-fill: #2B1E16;");

        campoNombre = crearCampo("Ej: Hamburguesas");
        campoDescripcion = crearCampo("Breve descripción de la sección");

        selectorImagen = new SelectorImagen("categorias");
        selectorImagen.setMaxWidth(Double.MAX_VALUE);

        campoNombre.textProperty().addListener((obs, ant, nuevoTexto) -> selectorImagen.filtrarSugerencias(nuevoTexto));

        btnGuardar = new Button("Agregar categoría");
        btnGuardar.setMaxWidth(Double.MAX_VALUE);
        btnGuardar.setStyle("-fx-background-color: #B92620; -fx-text-fill: #FFFFFF; -fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 13px; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 10; -fx-cursor: hand;");
        btnGuardar.setOnAction(e -> guardarOActualizar());

        Button btnLimpiar = new Button("Limpiar campos");
        btnLimpiar.setMaxWidth(Double.MAX_VALUE);
        btnLimpiar.setStyle("-fx-background-color: #FAF6F0; -fx-text-fill: #4A3C31; -fx-border-color: #DCD3C6; -fx-border-radius: 8; -fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 12.5px; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 8; -fx-cursor: hand;");
        btnLimpiar.setOnAction(e -> limpiarCampos());

        tarjeta.getChildren().addAll(
            lblTituloForm,
            new VBox(3, crearEtiqueta("Nombre de categoría"), campoNombre),
            new VBox(3, crearEtiqueta("Descripción"), campoDescripcion),
            new VBox(3, crearEtiqueta("Imagen representativa"), selectorImagen),
            new VBox(8, btnGuardar, btnLimpiar)
        );
        return tarjeta;
    }

    /**
     * Construye la tabla de categorías con renderizado personalizado de miniaturas redondeadas
     * (y avatar con inicial de respaldo si no hay imagen), contador de platos y botones SVG de acción.
     */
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
        Label tituloTabla = new Label("Categorías registradas");
        tituloTabla.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #2B1E16;");
        Label subtituloTabla = new Label("Secciones visibles en el menú digital");
        subtituloTabla.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 12px; -fx-text-fill: #7C6A5B;");
        titulos.getChildren().addAll(tituloTabla, subtituloTabla);

        tablaCategorias = new TableView<>(datosTabla);
        VBox.setVgrow(tablaCategorias, Priority.ALWAYS);
        tablaCategorias.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Categoria, Categoria> colCategoria = new TableColumn<>("Categoría");
        colCategoria.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue()));
        colCategoria.setCellFactory(col -> new TableCell<>() {
            private final HBox caja = new HBox(10);
            private final StackPane thumb = new StackPane();
            private final ImageView iv = new ImageView();
            private final Label ini = new Label();
            private final Label lblNom = new Label();

            {
                caja.setAlignment(Pos.CENTER_LEFT);
                thumb.setPrefSize(36, 36);
                thumb.setMinSize(36, 36);
                thumb.setMaxSize(36, 36);
                thumb.setStyle("-fx-background-color: #EFE7DA; -fx-background-radius: 8;");

                iv.setFitWidth(36);
                iv.setFitHeight(36);
                iv.setPreserveRatio(false);
                Rectangle clip = new Rectangle(36, 36);
                clip.setArcWidth(12);
                clip.setArcHeight(12);
                iv.setClip(clip);

                ini.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #8C130D;");
                lblNom.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #2B1E16;");
                caja.getChildren().addAll(thumb, lblNom);
            }

            @Override
            protected void updateItem(Categoria cat, boolean empty) {
                super.updateItem(cat, empty);
                if (empty || cat == null) {
                    setGraphic(null);
                } else {
                    thumb.getChildren().clear();
                    Image img = SelectorImagen.cargarImagenCompatible(cat.getRutaImagen());
                    if (img != null) {
                        iv.setImage(img);
                        thumb.getChildren().add(iv);
                    } else {
                        ini.setText(cat.getNombre() != null && !cat.getNombre().isEmpty()
                                ? cat.getNombre().substring(0, 1).toUpperCase() : "C");
                        thumb.getChildren().add(ini);
                    }
                    lblNom.setText(cat.getNombre());
                    setGraphic(caja);
                }
            }
        });

        TableColumn<Categoria, String> colDesc = new TableColumn<>("Descripción");
        colDesc.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDescripcion()));

        TableColumn<Categoria, Integer> colCant = new TableColumn<>("Productos");
        colCant.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().consultarProductos().size()));
        colCant.setMaxWidth(110);
        colCant.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Integer cant, boolean empty) {
                super.updateItem(cant, empty);
                if (empty || cant == null) {
                    setGraphic(null);
                } else {
                    Label pill = new Label(cant + " items");
                    pill.setStyle("-fx-background-color: #FDF3E2; -fx-text-fill: #B57F1E; -fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 3 9; -fx-background-radius: 6;");
                    setGraphic(pill);
                }
            }
        });

        TableColumn<Categoria, Categoria> colAcciones = new TableColumn<>("Acciones");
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
                btnEdit.setOnAction(e -> { if (getItem() != null) seleccionarCategoria(getItem()); });
                btnDel.setOnAction(e -> { if (getItem() != null) confirmarEliminar(getItem()); });
            }

            @Override
            protected void updateItem(Categoria item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty || item == null ? null : caja);
            }
        });

        tablaCategorias.getColumns().addAll(colCategoria, colDesc, colCant, colAcciones);
        tablaCategorias.getSelectionModel().selectedItemProperty().addListener((obs, ant, sel) -> {
            if (sel != null) seleccionarCategoria(sel);
        });

        tarjeta.getChildren().addAll(titulos, tablaCategorias);
        return tarjeta;
    }

    /**
     * Carga los datos de la fila seleccionada en el formulario y cambia su estado visual
     * a modo edición (botón dorado).
     */
    private void seleccionarCategoria(Categoria sel) {
        categoriaSeleccionada = sel;
        campoNombre.setText(sel.getNombre());
        campoDescripcion.setText(sel.getDescripcion());
        selectorImagen.setRutaImagen(sel.getRutaImagen());

        lblTituloForm.setText("Editando: " + sel.getNombre());
        btnGuardar.setText("Actualizar categoría");
        btnGuardar.setStyle("-fx-background-color: #C99B42; -fx-text-fill: #1F1A17; -fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 13px; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 10; -fx-cursor: hand;");
    }

    /**
     * Ejecuta la creación o actualización validando campos obligatorios y unicidad del nombre
     * en el {@code Menu} antes de persistir en disco.
     */
    private void guardarOActualizar() {
        String nombre = campoNombre.getText().trim();
        String desc = campoDescripcion.getText().trim();
        String ruta = selectorImagen.getRutaImagen().trim();

        if (nombre.isEmpty() || desc.isEmpty()) {
            mostrarMensaje("Completa al menos el nombre y la descripción.");
            return;
        }

        if (categoriaSeleccionada != null) {
            Categoria existente = restaurante.getMenu().buscarCategoria(nombre);
            if (existente != null && existente != categoriaSeleccionada) {
                mostrarMensaje("Ya existe otra categoría con ese nombre.");
                return;
            }
            categoriaSeleccionada.setNombre(nombre);
            categoriaSeleccionada.setDescripcion(desc);
            categoriaSeleccionada.setRutaImagen(ruta);
            tablaCategorias.refresh();
            mostrarMensaje("Categoría actualizada correctamente.");
        } else {
            if (restaurante.getMenu().buscarCategoria(nombre) != null) {
                mostrarMensaje("Ya existe una categoría con ese nombre.");
                return;
            }
            Categoria nueva = new Categoria(nombre, desc, ruta);
            restaurante.getMenu().agregarCategoria(nueva);
            datosTabla.add(nueva);
            mostrarMensaje("Categoría creada correctamente.");
        }

        if (persistencia != null) persistencia.guardarDatos(restaurante);
        actualizarMetricas();
        limpiarCampos();
    }

    private void confirmarEliminar(Categoria c) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Eliminar categoría");
        confirm.setHeaderText(null);
        confirm.setContentText("¿Eliminar la categoría '" + c.getNombre() + "'?");
        confirm.showAndWait().ifPresent(res -> {
            if (res == ButtonType.OK) {
                restaurante.getMenu().eliminarCategoria(c);
                datosTabla.remove(c);
                if (persistencia != null) persistencia.guardarDatos(restaurante);
                actualizarMetricas();
                if (categoriaSeleccionada == c) limpiarCampos();
            }
        });
    }

    private void actualizarMetricas() {
        int totalPlatos = 0;
        for (Categoria c : datosTabla) {
            totalPlatos += c.consultarProductos().size();
        }
        lblTotalCatVal.setText(datosTabla.size() + " Secciones");
        lblTotalPlatosVal.setText(totalPlatos + " Platos");
    }

    private void limpiarCampos() {
        categoriaSeleccionada = null;
        campoNombre.clear();
        campoDescripcion.clear();
        selectorImagen.setRutaImagen("");
        lblTituloForm.setText("Datos de la categoría");
        btnGuardar.setText("Agregar categoría");
        btnGuardar.setStyle("-fx-background-color: #B92620; -fx-text-fill: #FFFFFF; -fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 13px; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 10; -fx-cursor: hand;");
        tablaCategorias.getSelectionModel().clearSelection();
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
        alerta.setTitle("Categorías");
        alerta.setHeaderText(null);
        alerta.setContentText(msg);
        alerta.showAndWait();
    }
}