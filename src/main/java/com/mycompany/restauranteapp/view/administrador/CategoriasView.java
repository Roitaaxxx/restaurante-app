
/**
 *
 * @author johan
 */
package com.mycompany.restauranteapp.view.administrador;

import com.mycompany.restauranteapp.model.ArchivoPersistencia;
import com.mycompany.restauranteapp.model.Categoria;
import com.mycompany.restauranteapp.model.Restaurante;
import java.io.InputStream;
import javafx.beans.property.SimpleIntegerProperty;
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

public class CategoriasView extends VBox {

    private final Restaurante restaurante;
    private final ArchivoPersistencia persistencia;
    private final ObservableList<Categoria> datosTabla;

    private TableView<Categoria> tablaCategorias;
    private TextField campoNombre;
    private TextField campoDescripcion;
    private SelectorImagen selectorImagen;
    private Categoria categoriaSeleccionada;

    public CategoriasView(Restaurante restaurante, ArchivoPersistencia persistencia) {
        this.restaurante = restaurante;
        this.persistencia = persistencia;
        this.datosTabla = FXCollections.observableArrayList(restaurante.getMenu().consultarCategorias());

        setSpacing(20);
        setPadding(new Insets(28, 36, 36, 36));
        setStyle("-fx-background-color: #FAF6F0;");

        construirEncabezado();
        construirFormulario();
        construirTabla();
    }

    private void construirEncabezado() {
        VBox textos = new VBox(4);
        Label titulo = new Label("Gestión de categorías");
        titulo.getStyleClass().add("admin-titulo-principal");

        Label descripcion = new Label("Organiza las secciones principales de la carta de Antojados.");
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
        Label tituloFormulario = new Label("Datos de la categoría");
        tituloFormulario.getStyleClass().add("admin-subtitulo");

        campoNombre = new TextField();
        campoNombre.setPromptText("Ej: Hamburguesas");
        campoNombre.setPrefWidth(250);

        campoDescripcion = new TextField();
        campoDescripcion.setPromptText("Breve descripción de la categoría");
        campoDescripcion.setPrefWidth(320);

        selectorImagen = new SelectorImagen("categorias");
        selectorImagen.setPrefWidth(620);
        selectorImagen.setStyle("-fx-background-color: #FAF6F0; -fx-border-color: #C99B42; -fx-border-style: dashed; -fx-border-radius: 10; -fx-background-radius: 10;");

        // Botones de sugerencias rápidas para rellenar categoría y descripción
        HBox filaSugerencias = new HBox(8);
        filaSugerencias.setAlignment(Pos.CENTER_LEFT);
        String[][] sugerencias = {
            {"Hamburguesas", "Hamburguesas artesanales a la parrilla"},
            {"Pizzas", "Pizzas horneadas con ingredientes frescos"},
            {"Comidas Rápidas", "Perros, salchipapas y snacks del local"},
            {"Bebidas", "Jugos naturales, gaseosas y malteadas"}
        };
        for (String[] sug : sugerencias) {
            Button btnSug = new Button(sug[0]);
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
                campoNombre.setText(sug[0]);
                if (campoDescripcion.getText().trim().isEmpty()) {
                    campoDescripcion.setText(sug[1]);
                }
                selectorImagen.filtrarSugerencias(sug[0]);
            });
            filaSugerencias.getChildren().add(btnSug);
        }

        VBox bloqueImagen = new VBox(8, selectorImagen, filaSugerencias);

        campoNombre.textProperty().addListener((obs, ant, nuevoTexto) -> {
            selectorImagen.filtrarSugerencias(nuevoTexto);
        });

        GridPane grid = new GridPane();
        grid.setHgap(16);
        grid.setVgap(12);

        Label lblNombre = new Label("Nombre:");
        lblNombre.getStyleClass().add("form-label");
        Label lblDesc = new Label("Descripción:");
        lblDesc.getStyleClass().add("form-label");
        Label lblImg = new Label("Imagen:");
        lblImg.getStyleClass().add("form-label");

        grid.add(lblNombre, 0, 0);
        grid.add(campoNombre, 1, 0);
        grid.add(lblDesc, 2, 0);
        grid.add(campoDescripcion, 3, 0);
        grid.add(lblImg, 0, 1);
        grid.add(bloqueImagen, 1, 1, 3, 1);

        Button btnAgregar = new Button("Agregar categoría");
        btnAgregar.getStyleClass().add("admin-boton-principal");
        btnAgregar.setOnAction(e -> agregarCategoria());

        Button btnModificar = new Button("Guardar cambios");
        btnModificar.getStyleClass().add("admin-boton-secundario");
        btnModificar.setOnAction(e -> modificarCategoria());

        Button btnEliminar = new Button("Eliminar");
        btnEliminar.getStyleClass().add("admin-boton-secundario");
        btnEliminar.setOnAction(e -> eliminarCategoria());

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
        Label tituloTabla = new Label("Categorías registradas");
        tituloTabla.getStyleClass().add("admin-subtitulo");

        tablaCategorias = new TableView<>(datosTabla);
        tablaCategorias.setPrefHeight(280);

        TableColumn<Categoria, String> colNombre = new TableColumn<>("Categoría");
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colNombre.setPrefWidth(200);

        TableColumn<Categoria, String> colDesc = new TableColumn<>("Descripción");
        colDesc.setCellValueFactory(new PropertyValueFactory<>("descripcion"));
        colDesc.setPrefWidth(340);

        TableColumn<Categoria, Number> colCant = new TableColumn<>("Productos");
        colCant.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().consultarProductos().size()));
        colCant.setPrefWidth(120);

        tablaCategorias.getColumns().addAll(colNombre, colDesc, colCant);

        tablaCategorias.getSelectionModel().selectedItemProperty().addListener((obs, ant, sel) -> {
            if (sel != null) {
                categoriaSeleccionada = sel;
                campoNombre.setText(sel.getNombre());
                campoDescripcion.setText(sel.getDescripcion());
                selectorImagen.setRutaImagen(sel.getRutaImagen());
            }
        });

        VBox tarjetaTabla = new VBox(12, tituloTabla, tablaCategorias);
        tarjetaTabla.getStyleClass().add("admin-tarjeta");
        tarjetaTabla.setPadding(new Insets(22));

        getChildren().add(tarjetaTabla);
    }

    private void agregarCategoria() {
        String nombre = campoNombre.getText().trim();
        String desc = campoDescripcion.getText().trim();
        String ruta = selectorImagen.getRutaImagen().trim();

        if (nombre.isEmpty() || desc.isEmpty()) {
            mostrarMensaje("Completa al menos el nombre y la descripción.");
            return;
        }
        if (restaurante.getMenu().buscarCategoria(nombre) != null) {
            mostrarMensaje("Ya existe una categoría con ese nombre.");
            return;
        }

        Categoria nueva = new Categoria(nombre, desc, ruta);
        restaurante.getMenu().agregarCategoria(nueva);
        datosTabla.add(nueva);
        guardarCambios();
        limpiarCampos();
    }

    private void modificarCategoria() {
        if (categoriaSeleccionada == null) {
            mostrarMensaje("Selecciona una categoría de la tabla.");
            return;
        }
        String nombre = campoNombre.getText().trim();
        String desc = campoDescripcion.getText().trim();
        String ruta = selectorImagen.getRutaImagen().trim();

        if (nombre.isEmpty() || desc.isEmpty()) {
            mostrarMensaje("Completa el nombre y la descripción.");
            return;
        }

        Categoria existente = restaurante.getMenu().buscarCategoria(nombre);
        if (existente != null && existente != categoriaSeleccionada) {
            mostrarMensaje("Ya existe otra categoría con ese nombre.");
            return;
        }

        categoriaSeleccionada.setNombre(nombre);
        categoriaSeleccionada.setDescripcion(desc);
        categoriaSeleccionada.setRutaImagen(ruta);

        tablaCategorias.refresh();
        guardarCambios();
        limpiarCampos();
    }

    private void eliminarCategoria() {
        if (categoriaSeleccionada == null) {
            mostrarMensaje("Selecciona una categoría de la tabla.");
            return;
        }
        restaurante.getMenu().eliminarCategoria(categoriaSeleccionada);
        datosTabla.remove(categoriaSeleccionada);
        guardarCambios();
        limpiarCampos();
    }

    private void guardarCambios() {
        if (persistencia != null) {
            persistencia.guardarDatos(restaurante);
        }
    }

    private void limpiarCampos() {
        campoNombre.clear();
        campoDescripcion.clear();
        selectorImagen.setRutaImagen("");
        tablaCategorias.getSelectionModel().clearSelection();
        categoriaSeleccionada = null;
    }

    private void mostrarMensaje(String msg) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("Categorías");
        alerta.setHeaderText(null);
        alerta.setContentText(msg);
        alerta.showAndWait();
    }
}