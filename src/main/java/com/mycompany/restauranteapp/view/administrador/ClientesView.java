package com.mycompany.restauranteapp.view.administrador;

import com.mycompany.restauranteapp.model.ArchivoPersistencia;
import com.mycompany.restauranteapp.model.Cliente;
import com.mycompany.restauranteapp.model.Direccion;
import com.mycompany.restauranteapp.model.Restaurante;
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

/**
 * Vista administrativa para la consulta, búsqueda y gestión de clientes registrados.
 *
 * <p>Intención: Permitir al Administrador inspeccionar el directorio de consumidores,
 * filtrar registros en tiempo real por nombre, correo o teléfono, actualizar sus datos de
 * contacto y habilitar o suspender lógicamente su cuenta ({@code Usuario}) sin romper
 * la integridad referencial de pedidos históricos.</p>
 */
public class ClientesView extends VBox {

    private final Restaurante restaurante;
    private final ArchivoPersistencia persistencia;
    private final ObservableList<Cliente> datosTabla;

    private Label lblTotalClientesVal;
    private Label lblActivosVal;

    private Label lblTituloForm;
    private TextField campoCorreo;
    private TextField campoNombre;
    private TextField campoTelefono;
    private TextField campoDireccion;
    private CheckBox checkActivo;
    private Button btnGuardar;
    private TextField campoBuscar;

    private TableView<Cliente> tablaClientes;
    private Cliente clienteSeleccionado = null;

    private static final String SVG_EDITAR = "M3 17.25V21h3.75L17.81 9.94l-3.75-3.75L3 17.25zM20.71 7.04c.39-.39.39-1.02 0-1.41l-2.34-2.34a.995.995 0 0 0-1.41 0l-1.83 1.83 3.75 3.75 1.83-1.83z";
    private static final String SVG_ELIMINAR = "M6 19c0 1.1.9 2 2 2h8c1.1 0 2-.9 2-2V7H6v12zM19 4h-3.5l-1-1h-5l-1 1H5v2h14V4z";

    public ClientesView(Restaurante restaurante, ArchivoPersistencia persistencia) {
        this.restaurante = restaurante;
        this.persistencia = persistencia;
        this.datosTabla = FXCollections.observableArrayList(restaurante.getClientes());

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
        colIzq.setPercentWidth(32);
        colIzq.setMinWidth(0);

        ColumnConstraints colDer = new ColumnConstraints();
        colDer.setPercentWidth(68);
        colDer.setMinWidth(0);

        cuerpo.getColumnConstraints().addAll(colIzq, colDer);
        cuerpo.add(construirPanelFormulario(), 0, 0);
        cuerpo.add(construirPanelTabla(), 1, 0);

        getChildren().add(cuerpo);
        actualizarMetricas();
    }

    private void construirCabeceraYMetricas() {
        VBox textos = new VBox(4);
        Label titulo = new Label("Gestión de Clientes");
        titulo.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #2B1E16;");

        Label descripcion = new Label("Consulta, actualiza datos de contacto y administra las cuentas registradas");
        descripcion.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 12.5px; -fx-text-fill: #6E5849;");
        textos.getChildren().addAll(titulo, descripcion);

        Region espaciador = new Region();
        HBox.setHgrow(espaciador, Priority.ALWAYS);

        HBox kpis = new HBox(12);
        kpis.setAlignment(Pos.CENTER_RIGHT);

        lblTotalClientesVal = new Label("0 Clientes");
        kpis.getChildren().add(crearTarjetaKpi("Registrados", lblTotalClientesVal));

        lblActivosVal = new Label("0 Activos");
        lblActivosVal.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #1E7E3E;");
        kpis.getChildren().add(crearTarjetaKpi("Cuentas Activas", lblActivosVal));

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
     * Construye la ficha lateral de edición manteniendo el correo electrónico como campo de solo
     * lectura para preservar la identidad única de autenticación del cliente.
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

        lblTituloForm = new Label("Ficha del cliente");
        lblTituloForm.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 14.5px; -fx-font-weight: bold; -fx-text-fill: #2B1E16;");

        campoCorreo = crearCampo("Selecciona un cliente");
        campoCorreo.setEditable(false);
        campoCorreo.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 13px; -fx-padding: 7 10; -fx-background-radius: 6; -fx-border-color: #E6DDD0; -fx-border-radius: 6; -fx-background-color: #FAF6F0; -fx-text-fill: #6E5849;");

        campoNombre = crearCampo("Nombre completo");
        campoTelefono = crearCampo("Teléfono de contacto");
        campoDireccion = crearCampo("Dirección principal");

        checkActivo = new CheckBox("Cuenta activa");
        checkActivo.setSelected(true);
        checkActivo.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 12px; -fx-text-fill: #4A3C31;");

        btnGuardar = new Button("Guardar cambios");
        btnGuardar.setMaxWidth(Double.MAX_VALUE);
        btnGuardar.setDisable(true);
        btnGuardar.setStyle("-fx-background-color: #C99B42; -fx-text-fill: #1F1A17; -fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 13px; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 10; -fx-cursor: hand;");
        btnGuardar.setOnAction(e -> modificarCliente());

        Button btnLimpiar = new Button("Limpiar selección");
        btnLimpiar.setMaxWidth(Double.MAX_VALUE);
        btnLimpiar.setStyle("-fx-background-color: #FAF6F0; -fx-text-fill: #4A3C31; -fx-border-color: #DCD3C6; -fx-border-radius: 8; -fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 12.5px; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 8; -fx-cursor: hand;");
        btnLimpiar.setOnAction(e -> limpiarCampos());

        tarjeta.getChildren().addAll(
            lblTituloForm,
            new VBox(3, crearEtiqueta("Correo electrónico"), campoCorreo),
            new VBox(3, crearEtiqueta("Nombre completo"), campoNombre),
            new VBox(3, crearEtiqueta("Teléfono"), campoTelefono),
            new VBox(3, crearEtiqueta("Dirección principal"), campoDireccion),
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
        Label tituloTabla = new Label("Clientes registrados");
        tituloTabla.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #2B1E16;");
        Label subtituloTabla = new Label("Base de datos de clientes en la plataforma");
        subtituloTabla.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 12px; -fx-text-fill: #7C6A5B;");
        titulos.getChildren().addAll(tituloTabla, subtituloTabla);

        campoBuscar = crearCampo("Buscar por nombre, correo o teléfono...");
        campoBuscar.setPrefWidth(240);
        campoBuscar.textProperty().addListener((obs, ant, texto) -> filtrarTabla(texto));

        Region esp = new Region();
        HBox.setHgrow(esp, Priority.ALWAYS);

        HBox barraSuperior = new HBox(10, titulos, esp, campoBuscar);
        barraSuperior.setAlignment(Pos.CENTER_LEFT);

        tablaClientes = new TableView<>(datosTabla);
        VBox.setVgrow(tablaClientes, Priority.ALWAYS);
        tablaClientes.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Cliente, String> colNombre = new TableColumn<>("Cliente");
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colNombre.setStyle("-fx-font-weight: bold;");

        TableColumn<Cliente, String> colCorreo = new TableColumn<>("Correo");
        colCorreo.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getUsuario() != null ? cell.getValue().getUsuario().getCorreo() : "Sin correo"
        ));

        TableColumn<Cliente, String> colTelefono = new TableColumn<>("Teléfono");
        colTelefono.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTelefono()));

        TableColumn<Cliente, String> colDireccion = new TableColumn<>("Dirección");
        colDireccion.setCellValueFactory(cell -> new SimpleStringProperty(
                (cell.getValue().getDireccion() != null && !cell.getValue().getDireccion().isEmpty())
                        ? cell.getValue().getDireccion().get(0).getDescripcion()
                        : "Sin dirección"
        ));

        TableColumn<Cliente, Boolean> colEstado = new TableColumn<>("Cuenta");
        colEstado.setCellValueFactory(cell -> new SimpleObjectProperty<>(
                cell.getValue().getUsuario() != null && cell.getValue().getUsuario().isActivo()
        ));
        colEstado.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Boolean activa, boolean empty) {
                super.updateItem(activa, empty);
                if (empty || activa == null) {
                    setGraphic(null);
                } else {
                    Label pill = new Label(activa ? "Activa" : "Inactiva");
                    pill.setStyle(
                        (activa
                            ? "-fx-background-color: #E2F3E8; -fx-text-fill: #1E7E3E;"
                            : "-fx-background-color: #FBEAE8; -fx-text-fill: #B92620;")
                        + " -fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 3 9; -fx-background-radius: 6;"
                    );
                    setGraphic(pill);
                }
            }
        });

        TableColumn<Cliente, Cliente> colAcciones = new TableColumn<>("Acciones");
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
                btnEdit.setOnAction(e -> { if (getItem() != null) seleccionarCliente(getItem()); });
                btnDel.setOnAction(e -> { if (getItem() != null) confirmarEliminar(getItem()); });
            }

            @Override
            protected void updateItem(Cliente item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty || item == null ? null : caja);
            }
        });

        tablaClientes.getColumns().addAll(colNombre, colCorreo, colTelefono, colDireccion, colEstado, colAcciones);
        tablaClientes.getSelectionModel().selectedItemProperty().addListener((obs, ant, sel) -> {
            if (sel != null) seleccionarCliente(sel);
        });

        tarjeta.getChildren().addAll(barraSuperior, tablaClientes);
        return tarjeta;
    }

    private void seleccionarCliente(Cliente sel) {
        clienteSeleccionado = sel;
        lblTituloForm.setText("Editando: " + sel.getNombre());
        campoCorreo.setText(sel.getUsuario() != null ? sel.getUsuario().getCorreo() : "Sin cuenta");
        campoNombre.setText(sel.getNombre() != null ? sel.getNombre() : "");
        campoTelefono.setText(sel.getTelefono() != null ? sel.getTelefono() : "");
        campoDireccion.setText(
                (sel.getDireccion() != null && !sel.getDireccion().isEmpty())
                        ? sel.getDireccion().get(0).getDescripcion()
                        : ""
        );
        checkActivo.setSelected(sel.getUsuario() != null && sel.getUsuario().isActivo());
        btnGuardar.setDisable(false);
    }

    /**
     * Filtra dinámicamente los registros visibles en la tabla evaluando coincidencias
     * parciales insensibles a mayúsculas en nombre, teléfono o correo electrónico.
     */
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

    /**
     * Persiste las modificaciones del cliente seleccionado: actualiza sus datos de contacto,
     * sincroniza su dirección principal y activa o suspende su credencial de inicio de sesión.
     */
    private void modificarCliente() {
        if (clienteSeleccionado == null) return;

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
            if (checkActivo.isSelected()) clienteSeleccionado.getUsuario().activarCuenta();
            else clienteSeleccionado.getUsuario().desactivarCuenta();
        }

        tablaClientes.refresh();
        if (persistencia != null) persistencia.guardarDatos(restaurante);
        actualizarMetricas();
        limpiarCampos();
        mostrarMensaje("Datos del cliente actualizados.");
    }

    private void confirmarEliminar(Cliente c) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Eliminar cliente");
        confirm.setHeaderText(null);
        confirm.setContentText("¿Eliminar a '" + c.getNombre() + "' del sistema?");
        confirm.showAndWait().ifPresent(res -> {
            if (res == ButtonType.OK) {
                restaurante.getClientes().remove(c);
                datosTabla.remove(c);
                if (persistencia != null) persistencia.guardarDatos(restaurante);
                actualizarMetricas();
                if (clienteSeleccionado == c) limpiarCampos();
            }
        });
    }

    private void actualizarMetricas() {
        int activos = 0;
        for (Cliente c : restaurante.getClientes()) {
            if (c.getUsuario() != null && c.getUsuario().isActivo()) activos++;
        }
        lblTotalClientesVal.setText(restaurante.getClientes().size() + " Clientes");
        lblActivosVal.setText(activos + " Activos");
    }

    private void limpiarCampos() {
        clienteSeleccionado = null;
        lblTituloForm.setText("Ficha del cliente");
        campoCorreo.clear();
        campoNombre.clear();
        campoTelefono.clear();
        campoDireccion.clear();
        checkActivo.setSelected(true);
        btnGuardar.setDisable(true);
        tablaClientes.getSelectionModel().clearSelection();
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
        alerta.setTitle("Clientes");
        alerta.setHeaderText(null);
        alerta.setContentText(msg);
        alerta.showAndWait();
    }
}