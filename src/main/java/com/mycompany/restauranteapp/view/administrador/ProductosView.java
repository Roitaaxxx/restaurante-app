
/**
 *
 * @author johan
 */
package com.mycompany.restauranteapp.view.administrador;

import com.mycompany.restauranteapp.model.ArchivoPersistencia;
import com.mycompany.restauranteapp.model.Categoria;
import com.mycompany.restauranteapp.model.Producto;
import com.mycompany.restauranteapp.model.Restaurante;
import java.io.InputStream;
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
import javafx.util.StringConverter;

public class ProductosView extends VBox {

    private final Restaurante restaurante;
    private final ArchivoPersistencia persistencia;
    private final ObservableList<Producto> datosTabla;

    private TableView<Producto> tablaProductos;
    private TextField campoId;
    private TextField campoNombre;
    private TextField campoPrecio;
    private TextField campoDescripcion;
    private SelectorImagen selectorImagen;
    private ComboBox<Categoria> comboCategoria;
    private CheckBox checkDisponible;

    private Producto productoSeleccionado;

    public ProductosView(Restaurante restaurante, ArchivoPersistencia persistencia) {
        this.restaurante = restaurante;
        this.persistencia = persistencia;
        this.datosTabla = FXCollections.observableArrayList();

        setSpacing(20);
        setPadding(new Insets(28, 36, 36, 36));
        setStyle("-fx-background-color: #FAF6F0;");

        construirEncabezado();
        construirFormulario();
        construirTabla();
        cargarProductos();
    }

    private void construirEncabezado() {
        VBox textos = new VBox(4);
        Label titulo = new Label("Gestión de productos");
        titulo.getStyleClass().add("admin-titulo-principal");

        Label descripcion = new Label("Administra los platos, precios, categorías y disponibilidad del menú.");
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
        Label tituloFormulario = new Label("Datos del producto");
        tituloFormulario.getStyleClass().add("admin-subtitulo");

        campoId = new TextField();
        campoId.setPromptText("Automático si se deja vacío");
        campoId.setPrefWidth(180);

        campoNombre = new TextField();
        campoNombre.setPromptText("Ej: Hamburguesa Doble Bacon");
        campoNombre.setPrefWidth(250);

        campoPrecio = new TextField();
        campoPrecio.setPromptText("Ej: 24000");
        campoPrecio.setPrefWidth(180);

        comboCategoria = new ComboBox<>();
        comboCategoria.setPromptText("Selecciona categoría");
        comboCategoria.setPrefWidth(250);
        comboCategoria.getItems().setAll(restaurante.getMenu().consultarCategorias());
        comboCategoria.setConverter(new StringConverter<Categoria>() {
            @Override
            public String toString(Categoria c) {
                return (c != null) ? c.getNombre() : "";
            }

            @Override
            public Categoria fromString(String s) {
                return restaurante.getMenu().buscarCategoria(s);
            }
        });

        campoDescripcion = new TextField();
        campoDescripcion.setPromptText("Ingredientes o descripción del plato");
        campoDescripcion.setPrefWidth(480);

        selectorImagen = new SelectorImagen("productos");
        selectorImagen.setPrefWidth(540);
        selectorImagen.setStyle("-fx-background-color: #FAF6F0; -fx-border-color: #C99B42; -fx-border-style: dashed; -fx-border-radius: 10; -fx-background-radius: 10;");

        // Botones de sugerencias rápidas para rellenar nombre rápido
        HBox filaSugerencias = new HBox(8);
        filaSugerencias.setAlignment(Pos.CENTER_LEFT);
        String[] sugerencias = {"Hamburguesa Clásica", "Pizza Pepperoni", "Salchipapa Especial", "Limonada Natural"};
        for (String sug : sugerencias) {
            Button btnSug = new Button(sug);
            btnSug.setStyle(
                "-fx-background-color: #FFFFFF; "
                + "-fx-border-color: #C99B42; "
                + "-fx-border-radius: 6; "
                + "-fx-background-radius: 6; "
                + "-fx-text-fill: #651A19; "
                + "-fx-font-size: 11px; "
                + "-fx-font-weight: bold; "
                + "-fx-cursor: hand;"
            );
            btnSug.setOnAction(ev -> {
                campoNombre.setText(sug);
                selectorImagen.filtrarSugerencias(sug);
            });
            filaSugerencias.getChildren().add(btnSug);
        }

        VBox bloqueImagen = new VBox(8, selectorImagen, filaSugerencias);

        campoNombre.textProperty().addListener((obs, ant, nuevoTexto) -> {
            selectorImagen.filtrarSugerencias(nuevoTexto);
        });

        checkDisponible = new CheckBox("Disponible en menú");
        checkDisponible.setSelected(true);
        checkDisponible.getStyleClass().add("form-label");

        GridPane grid = new GridPane();
        grid.setHgap(16);
        grid.setVgap(12);

        grid.add(crearLabel("ID:"), 0, 0);
        grid.add(campoId, 1, 0);
        grid.add(crearLabel("Nombre:"), 2, 0);
        grid.add(campoNombre, 3, 0);

        grid.add(crearLabel("Precio ($):"), 0, 1);
        grid.add(campoPrecio, 1, 1);
        grid.add(crearLabel("Categoría:"), 2, 1);
        grid.add(comboCategoria, 3, 1);

        grid.add(crearLabel("Descripción:"), 0, 2);
        grid.add(campoDescripcion, 1, 2, 3, 1);

        grid.add(crearLabel("Imagen:"), 0, 3);
        grid.add(bloqueImagen, 1, 3, 2, 1);
        grid.add(checkDisponible, 3, 3);

        Button btnAgregar = new Button("Agregar producto");
        btnAgregar.getStyleClass().add("admin-boton-principal");
        btnAgregar.setOnAction(e -> agregarProducto());

        Button btnModificar = new Button("Guardar cambios");
        btnModificar.getStyleClass().add("admin-boton-secundario");
        btnModificar.setOnAction(e -> modificarProducto());

        Button btnEliminar = new Button("Eliminar");
        btnEliminar.getStyleClass().add("admin-boton-secundario");
        btnEliminar.setOnAction(e -> eliminarProducto());

        Button btnLimpiar = new Button("Limpiar");
        btnLimpiar.getStyleClass().add("admin-boton-secundario");
        btnLimpiar.setOnAction(e -> limpiarCampos());

        HBox botones = new HBox(10, btnAgregar, btnModificar, btnEliminar, btnLimpiar);

        VBox tarjetaForm = new VBox(15, tituloFormulario, grid, botones);
        tarjetaForm.getStyleClass().add("admin-tarjeta");
        tarjetaForm.setPadding(new Insets(22));

        getChildren().add(tarjetaForm);
    }

    private void construirTabla() {
        Label tituloTabla = new Label("Productos registrados");
        tituloTabla.getStyleClass().add("admin-subtitulo");

        tablaProductos = new TableView<>(datosTabla);
        tablaProductos.setPrefHeight(260);

        TableColumn<Producto, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setPrefWidth(70);

        TableColumn<Producto, String> colNombre = new TableColumn<>("Producto");
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colNombre.setPrefWidth(210);

        TableColumn<Producto, String> colCat = new TableColumn<>("Categoría");
        colCat.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getCategoria() != null ? cell.getValue().getCategoria().getNombre() : "Sin categoría"
        ));
        colCat.setPrefWidth(150);

        TableColumn<Producto, Double> colPrecio = new TableColumn<>("Precio");
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precio"));
        colPrecio.setPrefWidth(110);

        TableColumn<Producto, String> colDisp = new TableColumn<>("Estado");
        colDisp.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().isDisponible() ? "Disponible" : "Agotado"
        ));
        colDisp.setPrefWidth(110);

        tablaProductos.getColumns().addAll(colId, colNombre, colCat, colPrecio, colDisp);

        tablaProductos.getSelectionModel().selectedItemProperty().addListener((obs, ant, sel) -> {
            if (sel != null) {
                productoSeleccionado = sel;
                campoId.setText(String.valueOf(sel.getId()));
                campoNombre.setText(sel.getNombre());
                campoPrecio.setText(String.valueOf(sel.getPrecio()));
                campoDescripcion.setText(sel.getDescripcion());
                selectorImagen.setRutaImagen(sel.getRutaImagen());
                comboCategoria.setValue(sel.getCategoria());
                checkDisponible.setSelected(sel.isDisponible());
            }
        });

        VBox tarjetaTabla = new VBox(12, tituloTabla, tablaProductos);
        tarjetaTabla.getStyleClass().add("admin-tarjeta");
        tarjetaTabla.setPadding(new Insets(22));

        getChildren().add(tarjetaTabla);
    }

    private void cargarProductos() {
        datosTabla.clear();
        for (Categoria cat : restaurante.getMenu().consultarCategorias()) {
            for (Producto p : cat.consultarProductos()) {
                if (p.getCategoria() == null) {
                    p.setCategoria(cat);
                }
                datosTabla.add(p);
            }
        }
    }

    private void agregarProducto() {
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
        } catch (NumberFormatException e) {
            mostrarMensaje("El precio debe ser un número válido.");
            return;
        }

        if (precio <= 0) {
            mostrarMensaje("El precio debe ser mayor que cero.");
            return;
        }

        int id;
        if (campoId.getText().trim().isEmpty()) {
            id = generarSiguienteId();
        } else {
            try {
                id = Integer.parseInt(campoId.getText().trim());
            } catch (NumberFormatException e) {
                mostrarMensaje("El ID debe ser un número entero.");
                return;
            }
        }

        if (cat.buscarProducto(nombre) != null) {
            mostrarMensaje("Ya existe un producto con ese nombre en " + cat.getNombre() + ".");
            return;
        }

        Producto nuevo = new Producto(nombre, desc, precio, checkDisponible.isSelected(), id, ruta);
        nuevo.setCategoria(cat);
        cat.agregarProducto(nuevo);

        datosTabla.add(nuevo);
        guardarCambios();
        limpiarCampos();
    }

    private void modificarProducto() {
        if (productoSeleccionado == null) {
            mostrarMensaje("Selecciona un producto de la tabla.");
            return;
        }

        Categoria nuevaCat = comboCategoria.getValue();
        String nombre = campoNombre.getText().trim();
        String desc = campoDescripcion.getText().trim();
        String ruta = selectorImagen.getRutaImagen().trim();

        if (nuevaCat == null || nombre.isEmpty() || campoPrecio.getText().trim().isEmpty()) {
            mostrarMensaje("Completa nombre, precio y categoría.");
            return;
        }

        double precio;
        try {
            precio = Double.parseDouble(campoPrecio.getText().trim());
        } catch (NumberFormatException e) {
            mostrarMensaje("El precio debe ser un número válido.");
            return;
        }

        if (precio <= 0) {
            mostrarMensaje("El precio debe ser mayor que cero.");
            return;
        }

        Categoria catAnterior = productoSeleccionado.getCategoria();
        if (catAnterior != null && catAnterior != nuevaCat) {
            catAnterior.eliminarProducto(productoSeleccionado);
            nuevaCat.agregarProducto(productoSeleccionado);
        }

        productoSeleccionado.setNombre(nombre);
        productoSeleccionado.setDescripcion(desc);
        productoSeleccionado.setPrecio(precio);
        productoSeleccionado.setCategoria(nuevaCat);
        productoSeleccionado.setRutaImagen(ruta);

        if (checkDisponible.isSelected()) {
            productoSeleccionado.marcarDisponible();
        } else {
            productoSeleccionado.marcarNoDisponible();
        }

        tablaProductos.refresh();
        guardarCambios();
        limpiarCampos();
    }

    private void eliminarProducto() {
        if (productoSeleccionado == null) {
            mostrarMensaje("Selecciona un producto de la tabla.");
            return;
        }

        Categoria cat = productoSeleccionado.getCategoria();
        if (cat != null) {
            cat.eliminarProducto(productoSeleccionado);
        }

        datosTabla.remove(productoSeleccionado);
        guardarCambios();
        limpiarCampos();
    }

    private int generarSiguienteId() {
        int max = 0;
        for (Producto p : datosTabla) {
            if (p.getId() > max) {
                max = p.getId();
            }
        }
        return max + 1;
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
        campoId.clear();
        campoNombre.clear();
        campoPrecio.clear();
        campoDescripcion.clear();
        selectorImagen.setRutaImagen("");
        comboCategoria.getSelectionModel().clearSelection();
        checkDisponible.setSelected(true);
        tablaProductos.getSelectionModel().clearSelection();
        productoSeleccionado = null;
    }

    private void mostrarMensaje(String msg) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("Productos");
        alerta.setHeaderText(null);
        alerta.setContentText(msg);
        alerta.showAndWait();
    }
}