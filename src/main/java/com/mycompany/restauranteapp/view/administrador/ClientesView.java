
/**
 *
 * @author roita
 */
package com.mycompany.restauranteapp.view.administrador;

import com.mycompany.restauranteapp.model.ArchivoPersistencia;
import com.mycompany.restauranteapp.model.Cliente;
import com.mycompany.restauranteapp.model.Direccion;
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
    private TextField campoCorreo;
    private TextField campoNombre;
    private TextField campoTelefono;
    private TextField campoDireccion;
    private CheckBox checkActivo;
    private TextField campoBuscar;

    private Cliente clienteSeleccionado;

    public ClientesView(Restaurante restaurante, ArchivoPersistencia persistencia) {
        this.restaurante = restaurante;
        this.persistencia = persistencia;
        this.datosTabla = FXCollections.observableArrayList(restaurante.getClientes());

        setSpacing(20);
        setPadding(new Insets(40));

        construirEncabezado();
        construirFormularioEdicion();
        construirTabla();
    }

    private void construirEncabezado() {
        Label titulo = new Label("Gestión de clientes");
        titulo.getStyleClass().add("admin-titulo-principal");

        Label descripcion = new Label("Consulta, actualiza datos de contacto o administra las cuentas registradas por los clientes.");
        descripcion.getStyleClass().add("admin-descripcion");

        getChildren().addAll(titulo, descripcion);
    }

    private void construirFormularioEdicion() {
        Label tituloFormulario = new Label("Detalle del cliente seleccionado");
        tituloFormulario.getStyleClass().add("admin-subtitulo");

        campoCorreo = new TextField();
        campoCorreo.setPromptText("Se asigna al registrarse");
        campoCorreo.setEditable(false);
        campoCorreo.setPrefWidth(240);

        campoNombre = new TextField();
        campoNombre.setPromptText("Nombre completo");
        campoNombre.setPrefWidth(240);

        campoTelefono = new TextField();
        campoTelefono.setPromptText("Teléfono");
        campoTelefono.setPrefWidth(200);

        campoDireccion = new TextField();
        campoDireccion.setPromptText("Dirección principal");
        campoDireccion.setPrefWidth(320);

        checkActivo = new CheckBox("Cuenta activa");
        checkActivo.setSelected(true);
        checkActivo.getStyleClass().add("form-label");

        GridPane grid = new GridPane();
        grid.setHgap(16);
        grid.setVgap(12);

        grid.add(crearLabel("Correo:"), 0, 0);
        grid.add(campoCorreo, 1, 0);
        grid.add(crearLabel("Nombre:"), 2, 0);
        grid.add(campoNombre, 3, 0);

        grid.add(crearLabel("Teléfono:"), 0, 1);
        grid.add(campoTelefono, 1, 1);
        grid.add(crearLabel("Dirección:"), 2, 1);
        grid.add(campoDireccion, 3, 1);

        grid.add(checkActivo, 1, 2);

        Button btnModificar = new Button("Guardar cambios");
        btnModificar.getStyleClass().add("admin-boton-principal");
        btnModificar.setOnAction(e -> modificarCliente());

        Button btnEliminar = new Button("Eliminar cliente");
        btnEliminar.getStyleClass().add("admin-boton-secundario");
        btnEliminar.setOnAction(e -> eliminarCliente());

        Button btnLimpiar = new Button("Limpiar selección");
        btnLimpiar.getStyleClass().add("admin-boton-secundario");
        btnLimpiar.setOnAction(e -> limpiarCampos());

        HBox botones = new HBox(10, btnModificar, btnEliminar, btnLimpiar);

        VBox tarjetaForm = new VBox(15, tituloFormulario, grid, botones);
        tarjetaForm.getStyleClass().add("admin-tarjeta");
        tarjetaForm.setPadding(new Insets(22));

        getChildren().add(tarjetaForm);
    }

    private void construirTabla() {
        Label tituloTabla = new Label("Clientes registrados");
        tituloTabla.getStyleClass().add("admin-subtitulo");

        campoBuscar = new TextField();
        campoBuscar.setPromptText("Buscar por nombre, correo o teléfono...");
        campoBuscar.setPrefWidth(300);
        campoBuscar.textProperty().addListener((obs, ant, texto) -> filtrarTabla(texto));

        HBox barraTabla = new HBox(15, tituloTabla, campoBuscar);

        tablaClientes = new TableView<>(datosTabla);
        tablaClientes.setPrefHeight(290);

        TableColumn<Cliente, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setPrefWidth(65);

        TableColumn<Cliente, String> colNombre = new TableColumn<>("Nombre");
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colNombre.setPrefWidth(190);

        TableColumn<Cliente, String> colCorreo = new TableColumn<>("Correo");
        colCorreo.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getUsuario() != null ? cell.getValue().getUsuario().getCorreo() : "Sin correo"
        ));
        colCorreo.setPrefWidth(200);

        TableColumn<Cliente, String> colTelefono = new TableColumn<>("Teléfono");
        colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        colTelefono.setPrefWidth(130);

        TableColumn<Cliente, String> colDireccion = new TableColumn<>("Dirección principal");
        colDireccion.setCellValueFactory(cell -> new SimpleStringProperty(
                (cell.getValue().getDireccion() != null && !cell.getValue().getDireccion().isEmpty())
                        ? cell.getValue().getDireccion().get(0).getDescripcion()
                        : "Sin dirección"
        ));
        colDireccion.setPrefWidth(210);

        TableColumn<Cliente, String> colEstado = new TableColumn<>("Cuenta");
        colEstado.setCellValueFactory(cell -> new SimpleStringProperty(
                (cell.getValue().getUsuario() != null && cell.getValue().getUsuario().isActivo())
                        ? "Activa" : "Inactiva"
        ));
        colEstado.setPrefWidth(95);

        tablaClientes.getColumns().addAll(colId, colNombre, colCorreo, colTelefono, colDireccion, colEstado);

        tablaClientes.getSelectionModel().selectedItemProperty().addListener((obs, ant, sel) -> {
            if (sel != null) {
                clienteSeleccionado = sel;
                campoCorreo.setText(sel.getUsuario() != null ? sel.getUsuario().getCorreo() : "Sin cuenta");
                campoNombre.setText(sel.getNombre() != null ? sel.getNombre() : "");
                campoTelefono.setText(sel.getTelefono() != null ? sel.getTelefono() : "");
                campoDireccion.setText(
                        (sel.getDireccion() != null && !sel.getDireccion().isEmpty())
                                ? sel.getDireccion().get(0).getDescripcion()
                                : ""
                );
                checkActivo.setSelected(sel.getUsuario() != null && sel.getUsuario().isActivo());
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
            boolean coincideCorreo = c.getUsuario() != null && c.getUsuario().getCorreo() != null
                    && c.getUsuario().getCorreo().toLowerCase().contains(f);
            if (coincideNombre || coincideTel || coincideCorreo) {
                datosTabla.add(c);
            }
        }
    }

    private void modificarCliente() {
        if (clienteSeleccionado == null) {
            mostrarMensaje("Selecciona un cliente de la tabla para modificar sus datos.");
            return;
        }

        String nombre = campoNombre.getText().trim();
        String telefono = campoTelefono.getText().trim();
        String dirTexto = campoDireccion.getText().trim();

        if (nombre.isEmpty() || telefono.isEmpty()) {
            mostrarMensaje("El nombre y el teléfono no pueden quedar vacíos.");
            return;
        }

        clienteSeleccionado.actualizarDatos(nombre, telefono);

        if (!dirTexto.isEmpty()) {
            if (clienteSeleccionado.getDireccion().isEmpty()) {
                clienteSeleccionado.agregarDireccion(new Direccion(1, dirTexto, null));
            } else {
                clienteSeleccionado.getDireccion().get(0).actualizarDescripcion(dirTexto);
            }
        }

        if (clienteSeleccionado.getUsuario() != null) {
            if (checkActivo.isSelected()) {
                clienteSeleccionado.getUsuario().activarCuenta();
            } else {
                clienteSeleccionado.getUsuario().desactivarCuenta();
            }
        }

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
        campoCorreo.clear();
        campoNombre.clear();
        campoTelefono.clear();
        campoDireccion.clear();
        checkActivo.setSelected(true);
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