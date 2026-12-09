
/**
 *
 * @author johan
 */
package com.mycompany.restauranteapp.view.administrador;

import com.mycompany.restauranteapp.model.ArchivoPersistencia;
import com.mycompany.restauranteapp.model.Mesero;
import com.mycompany.restauranteapp.model.Restaurante;
import com.mycompany.restauranteapp.model.Rol;
import com.mycompany.restauranteapp.model.Usuario;
import com.mycompany.restauranteapp.service.CorreoService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class MeserosView extends VBox {

    private final Restaurante restaurante;
    private final ArchivoPersistencia persistencia;
    private final ObservableList<Mesero> listaMeseros;

    private TextField campoNombre;
    private TextField campoCorreo;
    private PasswordField campoContrasena;
    private TextField campoSalario;
    private CheckBox chkActivo;
    private TableView<Mesero> tablaMeseros;
    private Mesero meseroSeleccionado;

    public MeserosView(Restaurante restaurante, ArchivoPersistencia persistencia) {
        this.restaurante = restaurante;
        this.persistencia = persistencia;
        this.listaMeseros = FXCollections.observableArrayList(restaurante.getMeseros());

        setSpacing(22);
        setPadding(new Insets(20, 40, 40, 40));

        construirEncabezado();
        construirFormulario();
        construirTabla();
    }

    private void construirEncabezado() {
        Label titulo = new Label("Gestión de meseros");
        titulo.getStyleClass().add("admin-titulo-principal");

        Label descripcion = new Label("Registra al personal de servicio, gestiona sus credenciales y envía su correo de bienvenida.");
        descripcion.getStyleClass().add("admin-descripcion");

        VBox encabezado = new VBox(5, titulo, descripcion);
        getChildren().add(encabezado);
    }

    private Label crearEtiqueta(String texto) {
        Label lbl = new Label(texto);
        lbl.setStyle("-fx-text-fill: #641418; -fx-font-weight: bold; -fx-font-size: 13px;");
        return lbl;
    }

    private void construirFormulario() {
        VBox tarjeta = new VBox(18);
        tarjeta.getStyleClass().add("admin-tarjeta");
        tarjeta.setPadding(new Insets(24, 28, 24, 28));

        Label subtituloTarjeta = new Label("Detalle del mesero");
        subtituloTarjeta.setStyle("-fx-text-fill: #641418; -fx-font-weight: bold; -fx-font-size: 15px;");

        GridPane grid = new GridPane();
        grid.setHgap(18);
        grid.setVgap(14);
        grid.setAlignment(Pos.CENTER_LEFT);

        Label lblNombre = crearEtiqueta("Nombre:");
        lblNombre.setMinWidth(85);
        campoNombre = new TextField();
        campoNombre.setPromptText("Nombre completo");
        campoNombre.setPrefWidth(260);
        campoNombre.getStyleClass().add("admin-campo");

        Label lblCorreo = crearEtiqueta("Correo:");
        lblCorreo.setMinWidth(85);
        campoCorreo = new TextField();
        campoCorreo.setPromptText("mesero@antojados.com");
        campoCorreo.setPrefWidth(260);
        campoCorreo.getStyleClass().add("admin-campo");

        Label lblContrasena = crearEtiqueta("Contraseña:");
        lblContrasena.setMinWidth(85);
        campoContrasena = new PasswordField();
        campoContrasena.setPromptText("Mínimo 6 caracteres");
        campoContrasena.setPrefWidth(260);
        campoContrasena.getStyleClass().add("admin-campo");

        Label lblSalario = crearEtiqueta("Salario:");
        lblSalario.setMinWidth(85);
        campoSalario = new TextField();
        campoSalario.setPromptText("Ej: 1300000");
        campoSalario.setPrefWidth(260);
        campoSalario.getStyleClass().add("admin-campo");

        chkActivo = new CheckBox("Cuenta activa");
        chkActivo.setSelected(true);
        chkActivo.setStyle("-fx-text-fill: #641418; -fx-font-weight: bold; -fx-font-size: 13px;");

        grid.add(lblNombre, 0, 0);
        grid.add(campoNombre, 1, 0);
        grid.add(lblCorreo, 2, 0);
        grid.add(campoCorreo, 3, 0);

        grid.add(lblContrasena, 0, 1);
        grid.add(campoContrasena, 1, 1);
        grid.add(lblSalario, 2, 1);
        grid.add(campoSalario, 3, 1);

        grid.add(chkActivo, 1, 2);

        Button btnGuardar = new Button("Registrar mesero");
        btnGuardar.setStyle("-fx-background-color: #c8332b; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 13px; -fx-background-radius: 22; -fx-padding: 10 24; -fx-cursor: hand;");
        btnGuardar.setOnAction(e -> guardarMesero());

        Button btnActualizar = new Button("Guardar cambios");
        btnActualizar.getStyleClass().add("admin-boton-secundario");
        btnActualizar.setOnAction(e -> actualizarMesero());

        Button btnEliminar = new Button("Eliminar mesero");
        btnEliminar.getStyleClass().add("admin-boton-secundario");
        btnEliminar.setOnAction(e -> eliminarMesero());

        Button btnLimpiar = new Button("Limpiar selección");
        btnLimpiar.getStyleClass().add("admin-boton-secundario");
        btnLimpiar.setOnAction(e -> limpiarFormulario());

        HBox botones = new HBox(12, btnGuardar, btnActualizar, btnEliminar, btnLimpiar);
        botones.setAlignment(Pos.CENTER_LEFT);

        tarjeta.getChildren().addAll(subtituloTarjeta, grid, botones);
        getChildren().add(tarjeta);
    }

    private void construirTabla() {
        VBox tarjetaTabla = new VBox(14);
        tarjetaTabla.getStyleClass().add("admin-tarjeta");
        tarjetaTabla.setPadding(new Insets(22, 26, 22, 26));

        Label tituloTabla = new Label("Meseros registrados");
        tituloTabla.setStyle("-fx-text-fill: #641418; -fx-font-weight: bold; -fx-font-size: 15px;");

        tablaMeseros = new TableView<>(listaMeseros);
        tablaMeseros.setPrefHeight(260);
        tablaMeseros.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tablaMeseros.getStyleClass().add("admin-tabla");

        TableColumn<Mesero, String> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().getId())));
        colId.setMaxWidth(80);

        TableColumn<Mesero, String> colNombre = new TableColumn<>("Nombre");
        colNombre.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNombre()));

        TableColumn<Mesero, String> colCorreo = new TableColumn<>("Correo");
        colCorreo.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getUsuario() != null ? data.getValue().getUsuario().getCorreo() : ""
        ));

        TableColumn<Mesero, String> colSalario = new TableColumn<>("Salario");
        colSalario.setCellValueFactory(data -> new SimpleStringProperty(
                String.format("$%,.0f", data.getValue().getSalario())
        ));

        TableColumn<Mesero, String> colEstado = new TableColumn<>("Cuenta");
        colEstado.setCellValueFactory(data -> new SimpleStringProperty(
                (data.getValue().getUsuario() != null && data.getValue().getUsuario().isActivo()) ? "Activa" : "Inactiva"
        ));

        tablaMeseros.getColumns().addAll(colId, colNombre, colCorreo, colSalario, colEstado);

        tablaMeseros.getSelectionModel().selectedItemProperty().addListener((obs, ant, sel) -> {
            if (sel != null) {
                meseroSeleccionado = sel;
                campoNombre.setText(sel.getNombre());
                campoSalario.setText(String.valueOf(sel.getSalario()));
                if (sel.getUsuario() != null) {
                    campoCorreo.setText(sel.getUsuario().getCorreo());
                    campoContrasena.setText(sel.getUsuario().getContrasena());
                    chkActivo.setSelected(sel.getUsuario().isActivo());
                }
            }
        });

        tarjetaTabla.getChildren().addAll(tituloTabla, tablaMeseros);
        getChildren().add(tarjetaTabla);
    }

    private void guardarMesero() {
        String nombre = campoNombre.getText() != null ? campoNombre.getText().trim() : "";
        String correo = campoCorreo.getText() != null ? campoCorreo.getText().trim() : "";
        String pass = campoContrasena.getText() != null ? campoContrasena.getText() : "";
        String salarioTxt = campoSalario.getText() != null ? campoSalario.getText().trim() : "";

        if (nombre.isEmpty() || correo.isEmpty() || pass.isEmpty() || salarioTxt.isEmpty()) {
            mostrarAlerta("Campos incompletos", "Completa nombre, correo, contraseña y salario del mesero.");
            return;
        }
        if (pass.length() < 6) {
            mostrarAlerta("Contraseña corta", "La contraseña debe tener al menos 6 caracteres.");
            return;
        }

        double salario;
        try {
            salario = Double.parseDouble(salarioTxt);
            if (salario < 0) {
                mostrarAlerta("Salario inválido", "El salario no puede ser negativo.");
                return;
            }
        } catch (NumberFormatException ex) {
            mostrarAlerta("Salario inválido", "Ingresa un valor numérico válido para el salario.");
            return;
        }

        for (Mesero m : restaurante.getMeseros()) {
            if (m.getUsuario() != null && m.getUsuario().getCorreo().equalsIgnoreCase(correo)) {
                mostrarAlerta("Correo duplicado", "Ya existe un mesero con ese correo.");
                return;
            }
        }

        int nuevoId = restaurante.getMeseros().size() + 1;
        Usuario usuarioMesero = new Usuario(nuevoId + 100, correo, pass, Rol.MESERO, chkActivo.isSelected());
        Mesero nuevoMesero = new Mesero(nuevoId, nombre, salario, usuarioMesero);

        restaurante.getMeseros().add(nuevoMesero);
        persistencia.guardarDatos(restaurante);
        listaMeseros.setAll(restaurante.getMeseros());

        CorreoService.enviarBienvenidaMeseroAsync(correo, nombre, pass);

        limpiarFormulario();
        mostrarAlerta("Mesero registrado", "El mesero fue registrado y se envió su correo de bienvenida con sus credenciales.");
    }

    private void actualizarMesero() {
        if (meseroSeleccionado == null) {
            mostrarAlerta("Sin selección", "Selecciona un mesero de la tabla para actualizarlo.");
            return;
        }
        String nombre = campoNombre.getText() != null ? campoNombre.getText().trim() : "";
        String correo = campoCorreo.getText() != null ? campoCorreo.getText().trim() : "";
        String pass = campoContrasena.getText() != null ? campoContrasena.getText() : "";
        String salarioTxt = campoSalario.getText() != null ? campoSalario.getText().trim() : "";

        if (nombre.isEmpty() || correo.isEmpty() || pass.isEmpty() || salarioTxt.isEmpty()) {
            mostrarAlerta("Campos incompletos", "Todos los campos son obligatorios.");
            return;
        }

        double salario;
        try {
            salario = Double.parseDouble(salarioTxt);
        } catch (NumberFormatException ex) {
            mostrarAlerta("Salario inválido", "Ingresa un valor numérico válido para el salario.");
            return;
        }

        meseroSeleccionado.setNombre(nombre);
        meseroSeleccionado.setSalario(salario);

        int idUsuario = (meseroSeleccionado.getUsuario() != null)
                ? meseroSeleccionado.getUsuario().getId()
                : meseroSeleccionado.getId() + 100;
        meseroSeleccionado.setUsuario(
                new Usuario(idUsuario, correo, pass, Rol.MESERO, chkActivo.isSelected())
        );

        persistencia.guardarDatos(restaurante);
        tablaMeseros.refresh();
        limpiarFormulario();
        mostrarAlerta("Mesero actualizado", "Los datos del mesero se actualizaron correctamente.");
    }

    private void eliminarMesero() {
        if (meseroSeleccionado == null) {
            mostrarAlerta("Sin selección", "Selecciona un mesero de la tabla para eliminarlo.");
            return;
        }
        restaurante.getMeseros().remove(meseroSeleccionado);
        persistencia.guardarDatos(restaurante);
        listaMeseros.setAll(restaurante.getMeseros());
        limpiarFormulario();
    }

    private void limpiarFormulario() {
        meseroSeleccionado = null;
        campoNombre.clear();
        campoCorreo.clear();
        campoContrasena.clear();
        campoSalario.clear();
        chkActivo.setSelected(true);
        tablaMeseros.getSelectionModel().clearSelection();
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}