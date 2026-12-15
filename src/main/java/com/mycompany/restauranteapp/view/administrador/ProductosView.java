package com.mycompany.restauranteapp.view.administrador;

import com.mycompany.restauranteapp.model.ArchivoPersistencia;
import com.mycompany.restauranteapp.model.Categoria;
import com.mycompany.restauranteapp.model.Producto;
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
import javafx.util.StringConverter;

/**
 * Vista administrativa para el mantenimiento integral del catálogo de platos ({@code Producto}).
 *
 * <p>Intención: Permitir crear, editar, reasignar de categoría, marcar como disponible/agotado
 * y eliminar productos del {@code Menu}, integrando el componente {@code SelectorImagen}
 * con filtrado automático de sugerencias según el nombre del plato digitado.</p>
 */
public class ProductosView extends VBox {

    private final Restaurante restaurante;
    private final ArchivoPersistencia persistencia;
    private final ObservableList<Producto> datosTabla;

    private Label lblTotalProdVal;
    private Label lblDisponiblesVal;
    private Label lblAgotadosVal;

    private Label lblTituloForm;
    private TextField campoId;
    private TextField campoNombre;
    private TextField campoPrecio;
    private TextField campoDescripcion;
    private SelectorImagen selectorImagen;
    private ComboBox<Categoria> comboCategoria;
    private CheckBox checkDisponible;
    private Button btnGuardar;

    private TableView<Producto> tablaProductos;
    private Producto productoSeleccionado = null;

    private static final String SVG_EDITAR = "M3 17.25V21h3.75L17.81 9.94l-3.75-3.75L3 17.25zM20.71 7.04c.39-.39.39-1.02 0-1.41l-2.34-2.34a.995.995 0 0 0-1.41 0l-1.83 1.83 3.75 3.75 1.83-1.83z";
    private static final String SVG_ELIMINAR = "M6 19c0 1.1.9 2 2 2h8c1.1 0 2-.9 2-2V7H6v12zM19 4h-3.5l-1-1h-5l-1 1H5v2h14V4z";

    public ProductosView(Restaurante restaurante, ArchivoPersistencia persistencia) {
        this.restaurante = restaurante;
        this.persistencia = persistencia;
        this.datosTabla = FXCollections.observableArrayList();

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
        colIzq.setPercentWidth(36);
        colIzq.setMinWidth(0);

        ColumnConstraints colDer = new ColumnConstraints();
        colDer.setPercentWidth(64);
        colDer.setMinWidth(0);

        cuerpo.getColumnConstraints().addAll(colIzq, colDer);
        cuerpo.add(construirPanelFormulario(), 0, 0);
        cuerpo.add(construirPanelTabla(), 1, 0);

        getChildren().add(cuerpo);
        cargarProductos();
    }

    private void construirCabeceraYMetricas() {
        VBox textos = new VBox(4);
        Label titulo = new Label("Gestión de Productos");
        titulo.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #2B1E16;");

        Label descripcion = new Label("Administra los platos, precios, fotografías y disponibilidad de la carta");
        descripcion.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 12.5px; -fx-text-fill: #6E5849;");
        textos.getChildren().addAll(titulo, descripcion);

        Region espaciador = new Region();
        HBox.setHgrow(espaciador, Priority.ALWAYS);

        HBox kpis = new HBox(12);
        kpis.setAlignment(Pos.CENTER_RIGHT);

        lblTotalProdVal = new Label("0 Platos");
        kpis.getChildren().add(crearTarjetaKpi("Total Carta", lblTotalProdVal));

        lblDisponiblesVal = new Label("0 Activos");
        lblDisponiblesVal.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #1E7E3E;");
        kpis.getChildren().add(crearTarjetaKpi("Disponibles", lblDisponiblesVal));

        lblAgotadosVal = new Label("0 Agotados");
        lblAgotadosVal.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #B92620;");
        kpis.getChildren().add(crearTarjetaKpi("Agotados", lblAgotadosVal));

        HBox filaArriba = new HBox(textos, espaciador, kpis);
        filaArriba.setAlignment(Pos.CENTER_LEFT);
        getChildren().add(filaArriba);
    }

    private VBox crearTarjetaKpi(String etiqueta, Label valor) {
        VBox tarjeta = new VBox(3);
        tarjeta.setPrefWidth(122);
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
        VBox tarjeta = new VBox(10);
        tarjeta.setPadding(new Insets(16, 18, 18, 18));
        tarjeta.setStyle(
            "-fx-background-color: #FFFFFF; "
            + "-fx-border-color: #B92620 #E6DDD0 #E6DDD0 #E6DDD0; "
            + "-fx-border-width: 3 1 1 1; "
            + "-fx-border-radius: 10; "
            + "-fx-background-radius: 10; "
            + "-fx-effect: dropshadow(gaussian, rgba(35, 20, 10, 0.04), 8, 0, 0, 2);"
        );

        lblTituloForm = new Label("Datos del producto");
        lblTituloForm.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 14.5px; -fx-font-weight: bold; -fx-text-fill: #2B1E16;");

        campoId = crearCampo("Auto");
        campoPrecio = crearCampo("Ej: 24000");
        campoNombre = crearCampo("Ej: Hamburguesa Doble Bacon");
        campoDescripcion = crearCampo("Ingredientes o descripción breve");

        comboCategoria = new ComboBox<>();
        comboCategoria.setPromptText("Selecciona categoría");
        comboCategoria.setMaxWidth(Double.MAX_VALUE);
        comboCategoria.getItems().setAll(restaurante.getMenu().consultarCategorias());
        comboCategoria.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 12.5px; -fx-padding: 3 8; -fx-background-radius: 6; -fx-border-color: #DCD3C6; -fx-border-radius: 6; -fx-background-color: #FFFFFF;");
        comboCategoria.setConverter(new StringConverter<>() {
            @Override
            public String toString(Categoria c) { return (c != null) ? c.getNombre() : ""; }
            @Override
            public Categoria fromString(String s) { return restaurante.getMenu().buscarCategoria(s); }
        });

        selectorImagen = new SelectorImagen("productos");
        selectorImagen.setMaxWidth(Double.MAX_VALUE);

        campoNombre.textProperty().addListener((obs, ant, nuevoTexto) -> selectorImagen.filtrarSugerencias(nuevoTexto));

        checkDisponible = new CheckBox("Disponible en el menú");
        checkDisponible.setSelected(true);
        checkDisponible.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 12px; -fx-text-fill: #4A3C31;");

        btnGuardar = new Button("Agregar producto");
        btnGuardar.setMaxWidth(Double.MAX_VALUE);
        btnGuardar.setStyle("-fx-background-color: #B92620; -fx-text-fill: #FFFFFF; -fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 13px; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 10; -fx-cursor: hand;");
        btnGuardar.setOnAction(e -> guardarOActualizar());

        Button btnLimpiar = new Button("Limpiar campos");
        btnLimpiar.setMaxWidth(Double.MAX_VALUE);
        btnLimpiar.setStyle("-fx-background-color: #FAF6F0; -fx-text-fill: #4A3C31; -fx-border-color: #DCD3C6; -fx-border-radius: 8; -fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 12.5px; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 8; -fx-cursor: hand;");
        btnLimpiar.setOnAction(e -> limpiarCampos());

        HBox filaIdPrecio = new HBox(10,
            new VBox(3, crearEtiqueta("ID"), campoId),
            new VBox(3, crearEtiqueta("Precio ($)"), campoPrecio)
        );
        HBox.setHgrow(filaIdPrecio.getChildren().get(0), Priority.ALWAYS);
        HBox.setHgrow(filaIdPrecio.getChildren().get(1), Priority.ALWAYS);

        tarjeta.getChildren().addAll(
            lblTituloForm,
            filaIdPrecio,
            new VBox(3, crearEtiqueta("Nombre del plato"), campoNombre),
            new VBox(3, crearEtiqueta("Categoría"), comboCategoria),
            new VBox(3, crearEtiqueta("Descripción"), campoDescripcion),
            new VBox(3, crearEtiqueta("Fotografía"), selectorImagen),
            checkDisponible,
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
        Label tituloTabla = new Label("Productos registrados");
        tituloTabla.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #2B1E16;");
        Label subtituloTabla = new Label("Catálogo activo del restaurante");
        subtituloTabla.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 12px; -fx-text-fill: #7C6A5B;");
        titulos.getChildren().addAll(tituloTabla, subtituloTabla);

        tablaProductos = new TableView<>(datosTabla);
        VBox.setVgrow(tablaProductos, Priority.ALWAYS);
        tablaProductos.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Producto, Producto> colProducto = new TableColumn<>("Producto");
        colProducto.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue()));
        colProducto.setCellFactory(col -> new TableCell<>() {
            private final HBox caja = new HBox(10);
            private final StackPane thumb = new StackPane();
            private final ImageView iv = new ImageView();
            private final Label ini = new Label();
            private final Label lblNom = new Label();

            {
                caja.setAlignment(Pos.CENTER_LEFT);
                thumb.setPrefSize(34, 34);
                thumb.setMinSize(34, 34);
                thumb.setMaxSize(34, 34);
                thumb.setStyle("-fx-background-color: #EFE7DA; -fx-background-radius: 6;");

                iv.setFitWidth(34);
                iv.setFitHeight(34);
                iv.setPreserveRatio(false);
                Rectangle clip = new Rectangle(34, 34);
                clip.setArcWidth(10);
                clip.setArcHeight(10);
                iv.setClip(clip);

                ini.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #8C130D;");
                lblNom.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-weight: bold; -fx-font-size: 12.5px; -fx-text-fill: #2B1E16;");
                caja.getChildren().addAll(thumb, lblNom);
            }

            @Override
            protected void updateItem(Producto prod, boolean empty) {
                super.updateItem(prod, empty);
                if (empty || prod == null) {
                    setGraphic(null);
                } else {
                    thumb.getChildren().clear();
                    Image img = SelectorImagen.cargarImagenCompatible(prod.getRutaImagen());
                    if (img != null) {
                        iv.setImage(img);
                        thumb.getChildren().add(iv);
                    } else {
                        ini.setText(prod.getNombre() != null && !prod.getNombre().isEmpty()
                                ? prod.getNombre().substring(0, 1).toUpperCase() : "P");
                        thumb.getChildren().add(ini);
                    }
                    lblNom.setText(prod.getNombre());
                    setGraphic(caja);
                }
            }
        });

        TableColumn<Producto, String> colCat = new TableColumn<>("Categoría");
        colCat.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getCategoria() != null ? cell.getValue().getCategoria().getNombre() : "Sin categoría"
        ));

        TableColumn<Producto, String> colPrecio = new TableColumn<>("Precio");
        colPrecio.setCellValueFactory(cell -> new SimpleStringProperty(
                String.format("$%,.0f", cell.getValue().getPrecio())
        ));
        colPrecio.setStyle("-fx-font-weight: bold;");

        TableColumn<Producto, Boolean> colDisp = new TableColumn<>("Estado");
        colDisp.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().isDisponible()));
        colDisp.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Boolean disp, boolean empty) {
                super.updateItem(disp, empty);
                if (empty || disp == null) {
                    setGraphic(null);
                } else {
                    Label pill = new Label(disp ? "Disponible" : "Agotado");
                    pill.setStyle(
                        (disp
                            ? "-fx-background-color: #E2F3E8; -fx-text-fill: #1E7E3E;"
                            : "-fx-background-color: #FBEAE8; -fx-text-fill: #B92620;")
                        + " -fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 3 9; -fx-background-radius: 6;"
                    );
                    setGraphic(pill);
                }
            }
        });

        TableColumn<Producto, Producto> colAcciones = new TableColumn<>("Acciones");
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
                btnEdit.setOnAction(e -> { if (getItem() != null) seleccionarProducto(getItem()); });
                btnDel.setOnAction(e -> { if (getItem() != null) confirmarEliminar(getItem()); });
            }

            @Override
            protected void updateItem(Producto item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty || item == null ? null : caja);
            }
        });

        tablaProductos.getColumns().addAll(colProducto, colCat, colPrecio, colDisp, colAcciones);
        tablaProductos.getSelectionModel().selectedItemProperty().addListener((obs, ant, sel) -> {
            if (sel != null) seleccionarProducto(sel);
        });

        tarjeta.getChildren().addAll(titulos, tablaProductos);
        return tarjeta;
    }

    /**
     * Aplana todos los productos de las categorías del menú en la tabla observable
     * asegurando que cada instancia tenga su referencia inversa a {@code Categoria}.
     */
    private void cargarProductos() {
        datosTabla.clear();
        for (Categoria cat : restaurante.getMenu().consultarCategorias()) {
            for (Producto p : cat.consultarProductos()) {
                if (p.getCategoria() == null) p.setCategoria(cat);
                datosTabla.add(p);
            }
        }
        actualizarMetricas();
    }

    private void seleccionarProducto(Producto sel) {
        productoSeleccionado = sel;
        campoId.setText(String.valueOf(sel.getId()));
        campoId.setEditable(false);
        campoNombre.setText(sel.getNombre());
        campoPrecio.setText(String.format("%.0f", sel.getPrecio()));
        campoDescripcion.setText(sel.getDescripcion());
        selectorImagen.setRutaImagen(sel.getRutaImagen());
        comboCategoria.setValue(sel.getCategoria());
        checkDisponible.setSelected(sel.isDisponible());

        lblTituloForm.setText("Editando: " + sel.getNombre());
        btnGuardar.setText("Actualizar producto");
        btnGuardar.setStyle("-fx-background-color: #C99B42; -fx-text-fill: #1F1A17; -fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 13px; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 10; -fx-cursor: hand;");
    }

    /**
     * Persiste un producto nuevo o actualiza el seleccionado; si durante la edición
     * cambia su categoría, mueve la referencia desde la categoría anterior hacia la nueva.
     */
    private void guardarOActualizar() {
        Categoria cat = comboCategoria.getValue();
        if (cat == null) {
            mostrarMensaje("Primero selecciona una categoría (créala en Categorías si aún no existe).");
            return;
        }

        String nombre = campoNombre.getText().trim();
        String desc = campoDescripcion.getText().trim();
        String ruta = selectorImagen.getRutaImagen().trim();

        if (nombre.isEmpty() || campoPrecio.getText().trim().isEmpty()) {
            mostrarMensaje("Completa al menos el nombre y el precio.");
            return;
        }

        double precio;
        try {
            precio = Double.parseDouble(campoPrecio.getText().trim());
            if (precio <= 0) {
                mostrarMensaje("El precio debe ser mayor que cero.");
                return;
            }
        } catch (NumberFormatException e) {
            mostrarMensaje("El precio debe ser un número válido.");
            return;
        }

        if (productoSeleccionado != null) {
            Categoria catAnterior = productoSeleccionado.getCategoria();
            if (catAnterior != null && catAnterior != cat) {
                catAnterior.eliminarProducto(productoSeleccionado);
                cat.agregarProducto(productoSeleccionado);
            }
            productoSeleccionado.setNombre(nombre);
            productoSeleccionado.setDescripcion(desc);
            productoSeleccionado.setPrecio(precio);
            productoSeleccionado.setCategoria(cat);
            productoSeleccionado.setRutaImagen(ruta);
            if (checkDisponible.isSelected()) productoSeleccionado.marcarDisponible();
            else productoSeleccionado.marcarNoDisponible();

            tablaProductos.refresh();
            mostrarMensaje("Producto actualizado correctamente.");
        } else {
            int id = campoId.getText().trim().isEmpty()
                    ? datosTabla.stream().mapToInt(Producto::getId).max().orElse(0) + 1
                    : Integer.parseInt(campoId.getText().trim());

            if (cat.buscarProducto(nombre) != null) {
                mostrarMensaje("Ya existe un producto con ese nombre en " + cat.getNombre() + ".");
                return;
            }

            Producto nuevo = new Producto(nombre, desc, precio, checkDisponible.isSelected(), id, ruta);
            nuevo.setCategoria(cat);
            cat.agregarProducto(nuevo);
            datosTabla.add(nuevo);
            mostrarMensaje("Producto agregado correctamente.");
        }

        if (persistencia != null) persistencia.guardarDatos(restaurante);
        actualizarMetricas();
        limpiarCampos();
    }

    private void confirmarEliminar(Producto p) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Eliminar producto");
        confirm.setHeaderText(null);
        confirm.setContentText("¿Eliminar '" + p.getNombre() + "' del menú?");
        confirm.showAndWait().ifPresent(res -> {
            if (res == ButtonType.OK) {
                if (p.getCategoria() != null) p.getCategoria().eliminarProducto(p);
                datosTabla.remove(p);
                if (persistencia != null) persistencia.guardarDatos(restaurante);
                actualizarMetricas();
                if (productoSeleccionado == p) limpiarCampos();
            }
        });
    }

    private void actualizarMetricas() {
        int disp = 0;
        int agot = 0;
        for (Producto p : datosTabla) {
            if (p.isDisponible()) disp++;
            else agot++;
        }
        lblTotalProdVal.setText(datosTabla.size() + " Platos");
        lblDisponiblesVal.setText(disp + " Activos");
        lblAgotadosVal.setText(agot + " Agotados");
    }

    private void limpiarCampos() {
        productoSeleccionado = null;
        campoId.clear();
        campoId.setEditable(true);
        campoNombre.clear();
        campoPrecio.clear();
        campoDescripcion.clear();
        selectorImagen.setRutaImagen("");
        comboCategoria.getSelectionModel().clearSelection();
        checkDisponible.setSelected(true);
        lblTituloForm.setText("Datos del producto");
        btnGuardar.setText("Agregar producto");
        btnGuardar.setStyle("-fx-background-color: #B92620; -fx-text-fill: #FFFFFF; -fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 13px; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 10; -fx-cursor: hand;");
        tablaProductos.getSelectionModel().clearSelection();
    }

    private Label crearEtiqueta(String texto) {
        Label lbl = new Label(texto);
        lbl.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 11.5px; -fx-font-weight: 600; -fx-text-fill: #5A4B3F;");
        return lbl;
    }

    private TextField crearCampo(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 12.5px; -fx-padding: 6 10; -fx-background-radius: 6; -fx-border-color: #DCD3C6; -fx-border-radius: 6; -fx-background-color: #FFFFFF;");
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
        alerta.setTitle("Productos");
        alerta.setHeaderText(null);
        alerta.setContentText(msg);
        alerta.showAndWait();
    }
}





