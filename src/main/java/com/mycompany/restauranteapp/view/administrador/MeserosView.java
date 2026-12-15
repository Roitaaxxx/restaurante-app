package com.mycompany.restauranteapp.view.administrador;

import com.mycompany.restauranteapp.model.ArchivoPersistencia;
import com.mycompany.restauranteapp.model.Mesero;
import com.mycompany.restauranteapp.model.Restaurante;
import com.mycompany.restauranteapp.model.Rol;
import com.mycompany.restauranteapp.model.Usuario;
import com.mycompany.restauranteapp.service.CorreoService;
import java.util.List;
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
 * Vista administrativa para el alta, edición y control de nómina del equipo de meseros.
 *
 * <p>Intención: Gestionar los perfiles de {@code Mesero} y sus credenciales de acceso
 * ({@code Usuario} con {@code Rol.MESERO}), calcular la nómina mensual consolidada y
 * despachar correos de bienvenida con credenciales iniciales de manera asíncrona.</p>
 */
public class MeserosView extends VBox {

    private final Restaurante restaurante;
    private final ArchivoPersistencia persistencia;
    private final ObservableList<Mesero> listaMeseros;

    private Label lblTotalMeserosVal;
    private Label lblActivosVal;
    private Label lblNominaVal;

    private Label lblTituloForm;
    private TextField campoNombre;
    private TextField campoCorreo;
    private PasswordField campoContrasena;
    private TextField campoSalario;
    private CheckBox chkActivo;
    private Button btnGuardar;
    private Button btnLimpiar;

    private TableView<Mesero> tablaMeseros;
    private Mesero meseroSeleccionado = null;

    private static final String SVG_EDITAR = "M3 17.25V21h3.75L17.81 9.94l-3.75-3.75L3 17.25zM20.71 7.04c.39-.39.39-1.02 0-1.41l-2.34-2.34a.995.995 0 0 0-1.41 0l-1.83 1.83 3.75 3.75 1.83-1.83z";
    private static final String SVG_ELIMINAR = "M6 19c0 1.1.9 2 2 2h8c1.1 0 2-.9 2-2V7H6v12zM19 4h-3.5l-1-1h-5l-1 1H5v2h14V4z";

    public MeserosView(Restaurante restaurante, ArchivoPersistencia persistencia) {
        this.restaurante = restaurante;
        this.persistencia = persistencia;
        this.listaMeseros = FXCollections.observableArrayList(restaurante.getMeseros());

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
        colIzq.setPercentWidth(33);
        colIzq.setMinWidth(0);

        ColumnConstraints colDer = new ColumnConstraints();
        colDer.setPercentWidth(67);
        colDer.setMinWidth(0);

        cuerpo.getColumnConstraints().addAll(colIzq, colDer);
        cuerpo.add(construirPanelFormulario(), 0, 0);
        cuerpo.add(construirPanelTabla(), 1, 0);

        getChildren().add(cuerpo);
        actualizarMetricas();
    }

    private void construirCabeceraYMetricas() {
        VBox textos = new VBox(4);
        Label titulo = new Label("Gestión de Meseros");
        titulo.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #2B1E16;");

        Label descripcion = new Label("Administra el personal de salón, sus credenciales y asignación salarial");
        descripcion.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 12.5px; -fx-text-fill: #6E5849;");
        textos.getChildren().addAll(titulo, descripcion);

        Region espaciador = new Region();
        HBox.setHgrow(espaciador, Priority.ALWAYS);

        HBox kpis = new HBox(12);
        kpis.setAlignment(Pos.CENTER_RIGHT);

        lblTotalMeserosVal = new Label("0 Meseros");
        kpis.getChildren().add(crearTarjetaKpi("Personal Total", lblTotalMeserosVal));

        lblActivosVal = new Label("0 Activos");
        lblActivosVal.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #1E7E3E;");
        kpis.getChildren().add(crearTarjetaKpi("Cuentas Activas", lblActivosVal));

        lblNominaVal = new Label("$0");
        lblNominaVal.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 15.5px; -fx-font-weight: bold; -fx-text-fill: #2B1E16;");
        kpis.getChildren().add(crearTarjetaKpi("Nómina Mensual", lblNominaVal));

        HBox filaArriba = new HBox(textos, espaciador, kpis);
        filaArriba.setAlignment(Pos.CENTER_LEFT);
        getChildren().add(filaArriba);
    }

    private VBox crearTarjetaKpi(String etiqueta, Label valor) {
        VBox tarjeta = new VBox(3);
        tarjeta.setPrefWidth(135);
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

        lblTituloForm = new Label("Datos del mesero");
        lblTituloForm.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 14.5px; -fx-font-weight: bold; -fx-text-fill: #2B1E16;");

        campoNombre = crearCampo("Nombre completo");
        campoCorreo = crearCampo("mesero@antojados.com");

        campoContrasena = new PasswordField();
        campoContrasena.setPromptText("Mínimo 6 caracteres");
        campoContrasena.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 13px; -fx-padding: 7 10; -fx-background-radius: 6; -fx-border-color: #DCD3C6; -fx-border-radius: 6; -fx-background-color: #FFFFFF;");

        campoSalario = crearCampo("Ej: 1300000");

        chkActivo = new CheckBox("Cuenta activa en sistema");
        chkActivo.setSelected(true);
        chkActivo.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 12px; -fx-text-fill: #4A3C31;");

        btnGuardar = new Button("Registrar mesero");
        btnGuardar.setMaxWidth(Double.MAX_VALUE);
        btnGuardar.setStyle("-fx-background-color: #B92620; -fx-text-fill: #FFFFFF; -fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 13px; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 10; -fx-cursor: hand;");
        btnGuardar.setOnAction(e -> guardarOActualizar());

        btnLimpiar = new Button("Limpiar campos");
        btnLimpiar.setMaxWidth(Double.MAX_VALUE);
        btnLimpiar.setStyle("-fx-background-color: #FAF6F0; -fx-text-fill: #4A3C31; -fx-border-color: #DCD3C6; -fx-border-radius: 8; -fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 12.5px; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 8; -fx-cursor: hand;");
        btnLimpiar.setOnAction(e -> limpiarFormulario());

        tarjeta.getChildren().addAll(
            lblTituloForm,
            new VBox(3, crearEtiqueta("Nombre"), campoNombre),
            new VBox(3, crearEtiqueta("Correo electrónico"), campoCorreo),
            new VBox(3, crearEtiqueta("Contraseña"), campoContrasena),
            new VBox(3, crearEtiqueta("Salario mensual"), campoSalario),
            chkActivo,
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
        Label tituloTabla = new Label("Meseros registrados");
        tituloTabla.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #2B1E16;");
        Label subtituloTabla = new Label("Directorio de personal autorizado");
        subtituloTabla.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 12px; -fx-text-fill: #7C6A5B;");
        titulos.getChildren().addAll(tituloTabla, subtituloTabla);

        tablaMeseros = new TableView<>(listaMeseros);
        VBox.setVgrow(tablaMeseros, Priority.ALWAYS);
        tablaMeseros.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Mesero, String> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(d -> new SimpleStringProperty("#" + d.getValue().getId()));
        colId.setMaxWidth(60);

        TableColumn<Mesero, String> colNombre = new TableColumn<>("Nombre");
        colNombre.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNombre()));
        colNombre.setStyle("-fx-font-weight: bold;");

        TableColumn<Mesero, String> colCorreo = new TableColumn<>("Correo");
        colCorreo.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getUsuario() != null ? d.getValue().getUsuario().getCorreo() : ""
        ));

        TableColumn<Mesero, String> colSalario = new TableColumn<>("Salario");
        colSalario.setCellValueFactory(d -> new SimpleStringProperty(
                String.format("$%,.0f", d.getValue().getSalario())
        ));

        TableColumn<Mesero, Boolean> colEstado = new TableColumn<>("Cuenta");
        colEstado.setCellValueFactory(d -> new SimpleObjectProperty<>(
                d.getValue().getUsuario() != null && d.getValue().getUsuario().isActivo()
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

        TableColumn<Mesero, Mesero> colAcciones = new TableColumn<>("Acciones");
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
                btnEdit.setOnAction(e -> { if (getItem() != null) seleccionarMesero(getItem()); });
                btnDel.setOnAction(e -> { if (getItem() != null) confirmarEliminar(getItem()); });
            }

            @Override
            protected void updateItem(Mesero item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty || item == null ? null : caja);
            }
        });

        tablaMeseros.getColumns().addAll(colId, colNombre, colCorreo, colSalario, colEstado, colAcciones);
        tablaMeseros.getSelectionModel().selectedItemProperty().addListener((obs, ant, sel) -> {
            if (sel != null) seleccionarMesero(sel);
        });

        tarjeta.getChildren().addAll(titulos, tablaMeseros);
        return tarjeta;
    }

    private void seleccionarMesero(Mesero sel) {
        meseroSeleccionado = sel;
        campoNombre.setText(sel.getNombre());
        campoSalario.setText(String.format("%.0f", sel.getSalario()));
        if (sel.getUsuario() != null) {
            campoCorreo.setText(sel.getUsuario().getCorreo());
            campoContrasena.setText(sel.getUsuario().getContrasena());
            chkActivo.setSelected(sel.getUsuario().isActivo());
        }
        lblTituloForm.setText("Editando: " + sel.getNombre());
        btnGuardar.setText("Actualizar mesero");
        btnGuardar.setStyle("-fx-background-color: #C99B42; -fx-text-fill: #1F1A17; -fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 13px; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 10; -fx-cursor: hand;");
    }

    /**
     * Valida credenciales (longitud mínima de contraseña y unicidad de correo) y salario.
     *
     * <p>En registros nuevos, dispara {@code CorreoService.enviarBienvenidaMeseroAsync} en segundo
     * plano para notificar sus credenciales sin congelar el hilo gráfico de JavaFX.</p>
     */
    private void guardarOActualizar() {
        String nombre = campoNombre.getText().trim();
        String correo = campoCorreo.getText().trim();
        String pass = campoContrasena.getText();
        String salarioTxt = campoSalario.getText().trim();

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
            mostrarAlerta("Salario inválido", "Ingresa un valor numérico válido.");
            return;
        }

        if (meseroSeleccionado != null) {
            meseroSeleccionado.setNombre(nombre);
            meseroSeleccionado.setSalario(salario);
            int idUsuario = meseroSeleccionado.getUsuario() != null
                    ? meseroSeleccionado.getUsuario().getId()
                    : meseroSeleccionado.getId() + 100;
            meseroSeleccionado.setUsuario(new Usuario(idUsuario, correo, pass, Rol.MESERO, chkActivo.isSelected()));
            tablaMeseros.refresh();
            mostrarAlerta("Mesero actualizado", "Los datos se actualizaron correctamente.");
        } else {
            for (Mesero m : restaurante.getMeseros()) {
                if (m.getUsuario() != null && m.getUsuario().getCorreo().equalsIgnoreCase(correo)) {
                    mostrarAlerta("Correo duplicado", "Ya existe un mesero con ese correo.");
                    return;
                }
            }
            int nuevoId = restaurante.getMeseros().stream().mapToInt(Mesero::getId).max().orElse(0) + 1;
            Usuario usuarioMesero = new Usuario(nuevoId + 100, correo, pass, Rol.MESERO, chkActivo.isSelected());
            Mesero nuevoMesero = new Mesero(nuevoId, nombre, salario, usuarioMesero);
            restaurante.getMeseros().add(nuevoMesero);
            listaMeseros.add(nuevoMesero);
            CorreoService.enviarBienvenidaMeseroAsync(correo, nombre, pass);
            mostrarAlerta("Mesero registrado", "Mesero creado y correo de bienvenida enviado.");
        }

        if (persistencia != null) persistencia.guardarDatos(restaurante);
        actualizarMetricas();
        limpiarFormulario();
    }

    private void confirmarEliminar(Mesero m) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Eliminar mesero");
        confirm.setHeaderText(null);
        confirm.setContentText("¿Eliminar a " + m.getNombre() + " del sistema?");
        confirm.showAndWait().ifPresent(res -> {
            if (res == ButtonType.OK) {
                restaurante.getMeseros().remove(m);
                listaMeseros.remove(m);
                if (persistencia != null) persistencia.guardarDatos(restaurante);
                actualizarMetricas();
                if (meseroSeleccionado == m) limpiarFormulario();
            }
        });
    }

    private void actualizarMetricas() {
        List<Mesero> lista = restaurante.getMeseros();
        int activos = 0;
        double nomina = 0;
        for (Mesero m : lista) {
            if (m.getUsuario() != null && m.getUsuario().isActivo()) activos++;
            nomina += m.getSalario();
        }
        lblTotalMeserosVal.setText(lista.size() + " Meseros");
        lblActivosVal.setText(activos + " Activos");
        lblNominaVal.setText(String.format("$%,.0f", nomina));
    }

    private void limpiarFormulario() {
        meseroSeleccionado = null;
        campoNombre.clear();
        campoCorreo.clear();
        campoContrasena.clear();
        campoSalario.clear();
        chkActivo.setSelected(true);
        lblTituloForm.setText("Datos del mesero");
        btnGuardar.setText("Registrar mesero");
        btnGuardar.setStyle("-fx-background-color: #B92620; -fx-text-fill: #FFFFFF; -fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 13px; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 10; -fx-cursor: hand;");
        tablaMeseros.getSelectionModel().clearSelection();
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

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}