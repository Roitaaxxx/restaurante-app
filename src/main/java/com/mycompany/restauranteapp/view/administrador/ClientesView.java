
/**
 *
 * @author roita
 */
package com.mycompany.restauranteapp.view.administrador;

import com.mycompany.restauranteapp.model.ArchivoPersistencia;
import com.mycompany.restauranteapp.model.Cliente;
import com.mycompany.restauranteapp.model.Restaurante;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class ClientesView extends VBox {

    private final Restaurante restaurante;
    private final ArchivoPersistencia persistencia;
    private final ObservableList<Cliente> datosTabla;

    private TableView<Cliente> tablaClientes;
    private TextField campoId;
    private TextField campoNombre;
    private TextField campoTelefono;
    private TextField campoBuscar;

    private Cliente clienteSeleccionado;

    public ClientesView(Restaurante restaurante, ArchivoPersistencia persistencia) {
        this.restaurante = restaurante;
        this.persistencia = persistencia;
        this.datosTabla = FXCollections.observableArrayList(restaurante.getClientes());

        setSpacing(20);
        setPadding(new Insets(40));

        construirEncabezado();
        construirFormulario();
        construirTabla();
    }

    private void construirEncabezado() {
        Label titulo = new Label("Gestión de clientes");
        titulo.getStyleClass().add("admin-titulo-principal");

        Label descripcion = new Label("Consulta, actualiza o registra los clientes del restaurante.");
        descripcion.getStyleClass().add("admin-descripcion");

        getChildren().addAll(titulo, descripcion);
    }

    private void construirFormulario() {
        Label tituloFormulario = new Label("Datos del cliente");
        tituloFormulario.getStyleClass().add("admin-subtitulo");

        campoId = new TextField();
        campoId.setPromptText("Automático si se deja vacío");
        campoId.setPrefWidth(180);

        campoNombre = new TextField();
        campoNombre.setPromptText("Nombre completo");
        campoNombre.setPrefWidth(260);

        campoTelefono = new TextField();
        campoTelefono.setPromptText("Ej: 3001234567");
        campoTelefono.setPrefWidth(200);

        GridPane grid = new GridPane();
        grid.setHgap(16);
        grid.setVgap(12);

        grid.add(crearLabel("ID:"), 0, 0);
        grid.add(campoId, 1, 0);
        grid.add(crearLabel("Nombre:"), 2, 0);
        grid.add(campoNombre, 3, 0);
        grid.add(crearLabel("Teléfono:"), 0, 1);
        grid.add(campoTelefono, 1, 1);

        Button btnAgregar = new Button("Registrar cliente");
        btnAgregar.getStyleClass().add("admin-boton-principal");
        btnAgregar.setOnAction(e -> agregarCliente());

        Button btnModificar = new Button("Guardar cambios");
        btnModificar.getStyleClass().add("admin-boton-secundario");
        btnModificar.setOnAction(e -> modificarCliente());

        Button btnEliminar = new Button("Eliminar");
        btnEliminar.getStyleClass().add("admin-boton-secundario");
        btnEliminar.setOnAction(e -> eliminarCliente());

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
        Label tituloTabla = new Label("Clientes registrados");
        tituloTabla.getStyleClass().add("admin-subtitulo");

        campoBuscar = new TextField();
        campoBuscar.setPromptText("Buscar por nombre o teléfono...");
        campoBuscar.setPrefWidth(280);
        campoBuscar.textProperty().addListener((obs, ant, texto) -> filtrarTabla(texto));

        HBox barraTabla = new HBox(15, tituloTabla, campoBuscar);

        tablaClientes = new TableView<>(datosTabla);
        tablaClientes.setPrefHeight(280);

        TableColumn<Cliente, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setPrefWidth(80);

        TableColumn<Cliente, String> colNombre = new TableColumn<>("Nombre");
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colNombre.setPrefWidth(220);

        TableColumn<Cliente, String> colTelefono = new TableColumn<>("Teléfono");
        colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        colTelefono.setPrefWidth(150);

        TableColumn<Cliente, String> colCorreo = new TableColumn<>("Correo / Usuario");
        colCorreo.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getUsuario() != null ? cell.getValue().getUsuario().getCorreo() : "Sin cuenta"
        ));
        colCorreo.setPrefWidth(210);

        TableColumn<Cliente, String> colDireccion = new TableColumn<>("Dirección principal");
        colDireccion.setCellValueFactory(cell -> new SimpleStringProperty(
                (cell.getValue().getDireccion() != null && !cell.getValue().getDireccion().isEmpty())
                        ? cell.getValue().getDireccion().get(0).getDescripcion()
                        : "Sin dirección"
        ));
        colDireccion.setPrefWidth(220);

        tablaClientes.getColumns().addAll(colId, colNombre, colTelefono, colCorreo, colDireccion);

        tablaClientes.getSelectionModel().selectedItemProperty().addListener((obs, ant, sel) -> {
            if (sel != null) {
                clienteSeleccionado = sel;
                campoId.setText(String.valueOf(sel.getId()));
                campoNombre.setText(sel.getNombre());
                campoTelefono.setText(sel.getTelefono());
            }
        });

        VBox tarjetaTabla = new VBox(12, barraTabla, tablaClientes);
        tarjetaTabla.getStyleClass().add("admin-tarjeta");
        tarjetaTabla.setPadding(new Insets(22));

        getChildren().add(tarjetaTabla);
    }

    private void filtrarTabla(String filtro) {
        if (filtro == null || filtro.trim().isEmpty()) {
            datosTabla.setAll(restaurante.getClientes());
            return;
        }
        String f = filtro.toLowerCase().trim();
        datosTabla.clear();
        for (Cliente c : restaurante.getClientes()) {
            boolean coincideNombre = c.getNombre() != null && c.getNombre().toLowerCase().contains(f);
            boolean coincideTel = c.getTelefono() != null && c.getTelefono().toLowerCase().contains(f);
            if (coincideNombre || coincideTel) {
                datosTabla.add(c);
            }
        }
    }

    private void agregarCliente() {
        String nombre = campoNombre.getText().trim();
        String telefono = campoTelefono.getText().trim();

        if (nombre.isEmpty() || telefono.isEmpty()) {
            mostrarMensaje("Debes completar el nombre y el teléfono.");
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

        Cliente nuevo = new Cliente(id, nombre, telefono, null, null);
        restaurante.agregarCliente(nuevo);
        datosTabla.add(nuevo);
        guardarCambios();
        limpiarCampos();
    }

    private void modificarCliente() {
        if (clienteSeleccionado == null) {
            mostrarMensaje("Selecciona un cliente de la tabla.");
            return;
        }

        String nombre = campoNombre.getText().trim();
        String telefono = campoTelefono.getText().trim();

        if (nombre.isEmpty() || telefono.isEmpty()) {
            mostrarMensaje("Completa el nombre y el teléfono.");
            return;
        }

        clienteSeleccionado.actualizarDatos(nombre, telefono);
        tablaClientes.refresh();
        guardarCambios();
        limpiarCampos();
    }

    private void eliminarCliente() {
        if (clienteSeleccionado == null) {
            mostrarMensaje("Selecciona un cliente de la tabla.");
            return;
        }

        restaurante.getClientes().remove(clienteSeleccionado);
        datosTabla.remove(clienteSeleccionado);
        guardarCambios();
        limpiarCampos();
    }

    private int generarSiguienteId() {
        int max = 0;
        for (Cliente c : restaurante.getClientes()) {
            if (c.getId() > max) {
                max = c.getId();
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
        campoTelefono.clear();
        tablaClientes.getSelectionModel().clearSelection();
        clienteSeleccionado = null;
    }

    private void mostrarMensaje(String msg) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("Clientes");
        alerta.setHeaderText(null);
        alerta.setContentText(msg);
        alerta.showAndWait();
    }
}
