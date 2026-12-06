
/**
 *
 * @author johan
 */
package com.mycompany.restauranteapp.view.administrador;

import com.mycompany.restauranteapp.model.ArchivoPersistencia;
import com.mycompany.restauranteapp.model.Categoria;
import com.mycompany.restauranteapp.model.Descuento;
import com.mycompany.restauranteapp.model.GestionDescuento;
import com.mycompany.restauranteapp.model.Restaurante;
import java.time.DayOfWeek;
import java.time.format.TextStyle;
import java.util.Locale;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

public class DescuentosView extends VBox {

    private final Restaurante restaurante;
    private final ArchivoPersistencia persistencia;
    private final GestionDescuento gestionDescuento;
    private final ObservableList<Descuento> datosTabla;

    private TableView<Descuento> tablaDescuentos;
    private TextField campoId;
    private TextField campoNombre;
    private TextField campoPorcentaje;
    private ComboBox<DayOfWeek> comboDia;
    private ComboBox<Categoria> comboCategoria;
    private CheckBox checkActivo;

    private Descuento descuentoSeleccionado;

    public DescuentosView(Restaurante restaurante, ArchivoPersistencia persistencia) {
        this.restaurante = restaurante;
        this.persistencia = persistencia;

        if (restaurante.getGestionDescuentos() == null) {
            restaurante.setGestionDescuentos(new GestionDescuento());
        }
        this.gestionDescuento = restaurante.getGestionDescuentos();
        this.datosTabla = FXCollections.observableArrayList(gestionDescuento.consultarDescuentos());

        setSpacing(20);
        setPadding(new Insets(40));

        construirEncabezado();
        construirFormulario();
        construirTabla();
    }

    private void construirEncabezado() {
        Label titulo = new Label("Gestión de descuentos");
        titulo.getStyleClass().add("admin-titulo-principal");

        Label descripcion = new Label("Configura promociones por día de la semana y categoría del menú.");
        descripcion.getStyleClass().add("admin-descripcion");

        getChildren().addAll(titulo, descripcion);
    }

    private void construirFormulario() {
        Label tituloFormulario = new Label("Datos del descuento");
        tituloFormulario.getStyleClass().add("admin-subtitulo");

        campoId = new TextField();
        campoId.setPromptText("Automático si se deja vacío");
        campoId.setPrefWidth(180);

        campoNombre = new TextField();
        campoNombre.setPromptText("Ej: Martes de Hamburguesas");
        campoNombre.setPrefWidth(250);

        campoPorcentaje = new TextField();
        campoPorcentaje.setPromptText("Ej: 15");
        campoPorcentaje.setPrefWidth(180);

        comboDia = new ComboBox<>();
        comboDia.setPromptText("Selecciona día");
        comboDia.setPrefWidth(250);
        comboDia.getItems().setAll(DayOfWeek.values());
        comboDia.setConverter(new StringConverter<DayOfWeek>() {
            @Override
            public String toString(DayOfWeek dia) {
                if (dia == null) return "";
                String texto = dia.getDisplayName(TextStyle.FULL, new Locale("es", "CO"));
                return texto.substring(0, 1).toUpperCase() + texto.substring(1);
            }

            @Override
            public DayOfWeek fromString(String s) {
                return null;
            }
        });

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

        checkActivo = new CheckBox("Descuento activo");
        checkActivo.setSelected(true);
        checkActivo.getStyleClass().add("form-label");

        GridPane grid = new GridPane();
        grid.setHgap(16);
        grid.setVgap(12);

        grid.add(crearLabel("ID:"), 0, 0);
        grid.add(campoId, 1, 0);
        grid.add(crearLabel("Nombre promo:"), 2, 0);
        grid.add(campoNombre, 3, 0);

        grid.add(crearLabel("Porcentaje (%):"), 0, 1);
        grid.add(campoPorcentaje, 1, 1);
        grid.add(crearLabel("Día aplicable:"), 2, 1);
        grid.add(comboDia, 3, 1);

        grid.add(crearLabel("Categoría:"), 0, 2);
        grid.add(comboCategoria, 1, 2);
        grid.add(checkActivo, 3, 2);

        Button btnAgregar = new Button("Agregar descuento");
        btnAgregar.getStyleClass().add("admin-boton-principal");
        btnAgregar.setOnAction(e -> agregarDescuento());

        Button btnModificar = new Button("Guardar cambios");
        btnModificar.getStyleClass().add("admin-boton-secundario");
        btnModificar.setOnAction(e -> modificarDescuento());

        Button btnEliminar = new Button("Eliminar");
        btnEliminar.getStyleClass().add("admin-boton-secundario");
        btnEliminar.setOnAction(e -> eliminarDescuento());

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
        Label tituloTabla = new Label("Descuentos registrados");
        tituloTabla.getStyleClass().add("admin-subtitulo");

        tablaDescuentos = new TableView<>(datosTabla);
        tablaDescuentos.setPrefHeight(270);

        TableColumn<Descuento, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setPrefWidth(70);

        TableColumn<Descuento, String> colNombre = new TableColumn<>("Promoción");
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colNombre.setPrefWidth(210);

        TableColumn<Descuento, Double> colPorc = new TableColumn<>("Descuento (%)");
        colPorc.setCellValueFactory(new PropertyValueFactory<>("porcentaje"));
        colPorc.setPrefWidth(120);

        TableColumn<Descuento, String> colDia = new TableColumn<>("Día");
        colDia.setCellValueFactory(cell -> {
            DayOfWeek d = cell.getValue().getDia();
            if (d == null) return new SimpleStringProperty("");
            String texto = d.getDisplayName(TextStyle.FULL, new Locale("es", "CO"));
            return new SimpleStringProperty(texto.substring(0, 1).toUpperCase() + texto.substring(1));
        });
        colDia.setPrefWidth(130);

        TableColumn<Descuento, String> colCat = new TableColumn<>("Categoría");
        colCat.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getCategoria() != null ? cell.getValue().getCategoria().getNombre() : "Sin categoría"
        ));
        colCat.setPrefWidth(150);

        TableColumn<Descuento, String> colEstado = new TableColumn<>("Estado");
        colEstado.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().isActivo() ? "Activo" : "Inactivo"
        ));
        colEstado.setPrefWidth(110);

        tablaDescuentos.getColumns().addAll(colId, colNombre, colPorc, colDia, colCat, colEstado);

        tablaDescuentos.getSelectionModel().selectedItemProperty().addListener((obs, ant, sel) -> {
            if (sel != null) {
                descuentoSeleccionado = sel;
                campoId.setText(String.valueOf(sel.getId()));
                campoNombre.setText(sel.getNombre());
                campoPorcentaje.setText(String.valueOf(sel.getPorcentaje()));
                comboDia.setValue(sel.getDia());
                comboCategoria.setValue(sel.getCategoria());
                checkActivo.setSelected(sel.isActivo());
            }
        });

        VBox tarjetaTabla = new VBox(12, tituloTabla, tablaDescuentos);
        tarjetaTabla.getStyleClass().add("admin-tarjeta");
        tarjetaTabla.setPadding(new Insets(22));

        getChildren().add(tarjetaTabla);
    }

    private void agregarDescuento() {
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
        } catch (NumberFormatException e) {
            mostrarMensaje("El porcentaje debe ser un número válido.");
            return;
        }

        if (porcentaje <= 0 || porcentaje > 100) {
            mostrarMensaje("El porcentaje debe estar entre 1 y 100.");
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

        try {
            Descuento nuevo = new Descuento(id, nombre, porcentaje, dia, cat, checkActivo.isSelected());
            gestionDescuento.agregarDescuento(nuevo);
            datosTabla.add(nuevo);
            guardarCambios();
            limpiarCampos();
        } catch (IllegalArgumentException ex) {
            mostrarMensaje(ex.getMessage());
        }
    }

    private void modificarDescuento() {
        if (descuentoSeleccionado == null) {
            mostrarMensaje("Selecciona un descuento de la tabla.");
            return;
        }

        String nombre = campoNombre.getText().trim();
        DayOfWeek nuevoDia = comboDia.getValue();
        Categoria nuevaCat = comboCategoria.getValue();

        if (nombre.isEmpty() || campoPorcentaje.getText().trim().isEmpty() || nuevoDia == null || nuevaCat == null) {
            mostrarMensaje("Completa todos los campos.");
            return;
        }

        double porcentaje;
        try {
            porcentaje = Double.parseDouble(campoPorcentaje.getText().trim());
        } catch (NumberFormatException e) {
            mostrarMensaje("El porcentaje debe ser un número válido.");
            return;
        }

        if (porcentaje <= 0 || porcentaje > 100) {
            mostrarMensaje("El porcentaje debe estar entre 1 y 100.");
            return;
        }

        for (Descuento d : gestionDescuento.consultarDescuentos()) {
            if (d != descuentoSeleccionado && d.getDia() == nuevoDia && d.getCategoria() == nuevaCat) {
                mostrarMensaje("Ya existe otro descuento para ese día y categoría.");
                return;
            }
        }

        descuentoSeleccionado.setNombre(nombre);
        descuentoSeleccionado.modificarPorcentaje(porcentaje);
        descuentoSeleccionado.modificarDia(nuevoDia);
        descuentoSeleccionado.setCategoria(nuevaCat);

        if (checkActivo.isSelected()) {
            descuentoSeleccionado.activar();
        } else {
            descuentoSeleccionado.desactivar();
        }

        tablaDescuentos.refresh();
        guardarCambios();
        limpiarCampos();
    }

    private void eliminarDescuento() {
        if (descuentoSeleccionado == null) {
            mostrarMensaje("Selecciona un descuento de la tabla.");
            return;
        }

        gestionDescuento.eliminarDescuento(descuentoSeleccionado);
        datosTabla.remove(descuentoSeleccionado);
        guardarCambios();
        limpiarCampos();
    }

    private int generarSiguienteId() {
        int max = 0;
        for (Descuento d : gestionDescuento.consultarDescuentos()) {
            if (d.getId() > max) {
                max = d.getId();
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
        campoPorcentaje.clear();
        comboDia.getSelectionModel().clearSelection();
        comboCategoria.getSelectionModel().clearSelection();
        checkActivo.setSelected(true);
        tablaDescuentos.getSelectionModel().clearSelection();
        descuentoSeleccionado = null;
    }

    private void mostrarMensaje(String msg) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("Descuentos");
        alerta.setHeaderText(null);
        alerta.setContentText(msg);
        alerta.showAndWait();
    }
}