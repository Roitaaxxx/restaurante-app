
/**
 *
 * @author johan
 */
package com.mycompany.restauranteapp.view.administrador;

import com.mycompany.restauranteapp.model.ArchivoPersistencia;
import com.mycompany.restauranteapp.model.Mesero;
import com.mycompany.restauranteapp.model.Restaurante;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class MeserosView extends VBox {

    private final Restaurante restaurante;
    private final ArchivoPersistencia persistencia;
    private final ObservableList<Mesero> datosTabla;

    private TableView<Mesero> tablaMeseros;
    private TextField campoId;
    private TextField campoNombre;
    private TextField campoSalario;
    private TextField campoPropina;

    private Mesero meseroSeleccionado;

    public MeserosView(Restaurante restaurante, ArchivoPersistencia persistencia) {
        this.restaurante = restaurante;
        this.persistencia = persistencia;
        this.datosTabla = FXCollections.observableArrayList(restaurante.getMeseros());

        setSpacing(20);
        setPadding(new Insets(40));

        construirEncabezado();
        construirFormulario();
        construirTabla();
    }

    private void construirEncabezado() {
        Label titulo = new Label("Gestión de meseros");
        titulo.getStyleClass().add("admin-titulo-principal");

        Label descripcion = new Label("Administra el equipo de servicio, salarios base y propinas acumuladas.");
        descripcion.getStyleClass().add("admin-descripcion");

        getChildren().addAll(titulo, descripcion);
    }

    private void construirFormulario() {
        Label tituloFormulario = new Label("Datos del mesero");
        tituloFormulario.getStyleClass().add("admin-subtitulo");

        campoId = new TextField();
        campoId.setPromptText("Automático si se deja vacío");
        campoId.setPrefWidth(180);

        campoNombre = new TextField();
        campoNombre.setPromptText("Nombre completo del mesero");
        campoNombre.setPrefWidth(250);

        campoSalario = new TextField();
        campoSalario.setPromptText("Ej: 1300000");
        campoSalario.setPrefWidth(180);

        campoPropina = new TextField();
        campoPropina.setPromptText("Valor propina a sumar (opcional)");
        campoPropina.setPrefWidth(210);

        GridPane grid = new GridPane();
        grid.setHgap(16);
        grid.setVgap(12);

        grid.add(crearLabel("ID:"), 0, 0);
        grid.add(campoId, 1, 0);
        grid.add(crearLabel("Nombre:"), 2, 0);
        grid.add(campoNombre, 3, 0);

        grid.add(crearLabel("Salario base ($):"), 0, 1);
        grid.add(campoSalario, 1, 1);
        grid.add(crearLabel("Sumar propina ($):"), 2, 1);
        grid.add(campoPropina, 3, 1);

        Button btnAgregar = new Button("Registrar mesero");
        btnAgregar.getStyleClass().add("admin-boton-principal");
        btnAgregar.setOnAction(e -> agregarMesero());

        Button btnModificar = new Button("Guardar cambios");
        btnModificar.getStyleClass().add("admin-boton-secundario");
        btnModificar.setOnAction(e -> modificarMesero());

        Button btnEliminar = new Button("Eliminar");
        btnEliminar.getStyleClass().add("admin-boton-secundario");
        btnEliminar.setOnAction(e -> eliminarMesero());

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
        Label tituloTabla = new Label("Meseros registrados");
        tituloTabla.getStyleClass().add("admin-subtitulo");

        tablaMeseros = new TableView<>(datosTabla);
        tablaMeseros.setPrefHeight(280);

        TableColumn<Mesero, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setPrefWidth(80);

        TableColumn<Mesero, String> colNombre = new TableColumn<>("Nombre");
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colNombre.setPrefWidth(220);

        TableColumn<Mesero, Double> colSalario = new TableColumn<>("Salario base");
        colSalario.setCellValueFactory(new PropertyValueFactory<>("salario"));
        colSalario.setPrefWidth(150);

        TableColumn<Mesero, Number> colTotal = new TableColumn<>("Sueldo + Propinas");
        colTotal.setCellValueFactory(cell -> new SimpleDoubleProperty(cell.getValue().calcularSueldoTotal()));
        colTotal.setPrefWidth(160);

        TableColumn<Mesero, String> colUsuario = new TableColumn<>("Cuenta asociada");
        colUsuario.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getUsuario() != null ? cell.getValue().getUsuario().getCorreo() : "Sin usuario"
        ));
        colUsuario.setPrefWidth(210);

        tablaMeseros.getColumns().addAll(colId, colNombre, colSalario, colTotal, colUsuario);

        tablaMeseros.getSelectionModel().selectedItemProperty().addListener((obs, ant, sel) -> {
            if (sel != null) {
                meseroSeleccionado = sel;
                campoId.setText(String.valueOf(sel.getId()));
                campoNombre.setText(sel.getNombre());
                campoSalario.setText(String.valueOf(sel.getSalario()));
                campoPropina.clear();
            }
        });

        VBox tarjetaTabla = new VBox(12, tituloTabla, tablaMeseros);
        tarjetaTabla.getStyleClass().add("admin-tarjeta");
        tarjetaTabla.setPadding(new Insets(22));

        getChildren().add(tarjetaTabla);
    }

    private void agregarMesero() {
        String nombre = campoNombre.getText().trim();
        if (nombre.isEmpty() || campoSalario.getText().trim().isEmpty()) {
            mostrarMensaje("Debes completar el nombre y el salario base.");
            return;
        }

        double salario;
        try {
            salario = Double.parseDouble(campoSalario.getText().trim());
        } catch (NumberFormatException e) {
            mostrarMensaje("El salario debe ser un número válido.");
            return;
        }

        if (salario <= 0) {
            mostrarMensaje("El salario debe ser mayor que cero.");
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

        Mesero nuevo = new Mesero(id, nombre, salario, null);

        if (!campoPropina.getText().trim().isEmpty()) {
            try {
                double propina = Double.parseDouble(campoPropina.getText().trim());
                if (propina > 0) {
                    nuevo.agregarPropina(propina);
                }
            } catch (NumberFormatException e) {
                mostrarMensaje("La propina debe ser un número válido.");
                return;
            }
        }

        restaurante.getMeseros().add(nuevo);
        datosTabla.add(nuevo);
        guardarCambios();
        limpiarCampos();
    }

    private void modificarMesero() {
        if (meseroSeleccionado == null) {
            mostrarMensaje("Selecciona un mesero de la tabla.");
            return;
        }

        String nombre = campoNombre.getText().trim();
        if (nombre.isEmpty() || campoSalario.getText().trim().isEmpty()) {
            mostrarMensaje("Completa el nombre y el salario.");
            return;
        }

        double salario;
        try {
            salario = Double.parseDouble(campoSalario.getText().trim());
        } catch (NumberFormatException e) {
            mostrarMensaje("El salario debe ser un número válido.");
            return;
        }

        if (salario <= 0) {
            mostrarMensaje("El salario debe ser mayor que cero.");
            return;
        }

        if (!campoPropina.getText().trim().isEmpty()) {
            try {
                double propinaExtra = Double.parseDouble(campoPropina.getText().trim());
                if (propinaExtra > 0) {
                    meseroSeleccionado.agregarPropina(propinaExtra);
                }
            } catch (NumberFormatException e) {
                mostrarMensaje("La propina debe ser un número válido.");
                return;
            }
        }

        meseroSeleccionado.setNombre(nombre);
        meseroSeleccionado.actualizarSalarario(salario);

        tablaMeseros.refresh();
        guardarCambios();
        limpiarCampos();
    }

    private void eliminarMesero() {
        if (meseroSeleccionado == null) {
            mostrarMensaje("Selecciona un mesero de la tabla.");
            return;
        }

        restaurante.getMeseros().remove(meseroSeleccionado);
        datosTabla.remove(meseroSeleccionado);
        guardarCambios();
        limpiarCampos();
    }

    private int generarSiguienteId() {
        int max = 0;
        for (Mesero m : restaurante.getMeseros()) {
            if (m.getId() > max) {
                max = m.getId();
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
        campoSalario.clear();
        campoPropina.clear();
        tablaMeseros.getSelectionModel().clearSelection();
        meseroSeleccionado = null;
    }

    private void mostrarMensaje(String msg) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("Meseros");
        alerta.setHeaderText(null);
        alerta.setContentText(msg);
        alerta.showAndWait();
    }
}
