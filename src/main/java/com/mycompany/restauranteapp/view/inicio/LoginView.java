package com.mycompany.restauranteapp.view.inicio;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;

import java.io.InputStream;

/**
 * Pantalla de inicio de sesión con selección de perfil ({@code Administrador}, {@code Mesero} o {@code Cliente}).
 *
 * <p>Intención: Proveer una interfaz de autenticación con fondo responsivo (escalado tipo
 * <i>cover</i>), validación sintáctica básica de credenciales (presencia de campos y formato
 * de correo electrónico) y delegación del evento de autenticación al controlador principal
 * mediante la interfaz funcional {@link LoginHandler}.</p>
 */
public class LoginView extends StackPane {

    /**
     * Roles disponibles en el selector de perfil de acceso.
     */
    public enum Perfil {
        ADMINISTRADOR("Administrador"),
        MESERO("Mesero"),
        CLIENTE("Cliente");

        private final String etiqueta;

        Perfil(String etiqueta) {
            this.etiqueta = etiqueta;
        }

        public String getEtiqueta() {
            return etiqueta;
        }
    }

    /**
     * Callback invocado cuando el formulario supera las validaciones locales de entrada.
     */
    @FunctionalInterface
    public interface LoginHandler {
        void onLogin(Perfil perfilSeleccionado, String correo, String contrasena);
    }

    private static final String RUTA_FONDO = "/com/mycompany/restauranteapp/images/papas_fondo.jpg";

    private Perfil perfilActual = Perfil.CLIENTE;
    private final LoginHandler loginHandler;

    private TextField txtCorreo;
    private PasswordField pfContrasena;
    private Label lblDescripcion;
    private Label lblError;

    public LoginView(Runnable onIrRegistro, Runnable onVolverPortada) {
        this(onIrRegistro, onVolverPortada, null);
    }

    public LoginView(Runnable onIrRegistro, Runnable onVolverPortada, LoginHandler loginHandler) {
        this.loginHandler = loginHandler;
        construirVista(onIrRegistro, onVolverPortada);
    }

    private void construirVista(Runnable onIrRegistro, Runnable onVolverPortada) {
        getStyleClass().add("login-root");

        Rectangle recortePantalla = new Rectangle();
        recortePantalla.widthProperty().bind(widthProperty());
        recortePantalla.heightProperty().bind(heightProperty());
        setClip(recortePantalla);

        ImageView fondoView = crearFondoImagen();

        Region capaOscura = new Region();
        capaOscura.getStyleClass().add("capa-login");
        capaOscura.prefWidthProperty().bind(widthProperty());
        capaOscura.prefHeightProperty().bind(heightProperty());

        VBox panel = new VBox(14);
        panel.getStyleClass().add("panel-autenticacion");
        panel.setMaxWidth(440);
        panel.setPadding(new Insets(30));

        panel.getChildren().addAll(
                crearEncabezado(),
                crearSelectorPerfil(),
                crearFormulario(onIrRegistro, onVolverPortada)
        );

        StackPane.setAlignment(panel, Pos.CENTER);
        StackPane.setMargin(panel, new Insets(24));

        if (fondoView != null) {
            getChildren().addAll(fondoView, capaOscura, panel);
        } else {
            getChildren().addAll(capaOscura, panel);
        }
    }

    private ImageView crearFondoImagen() {
        try (InputStream stream = getClass().getResourceAsStream(RUTA_FONDO)) {
            if (stream == null) {
                System.err.println("Aviso: No se encontró el recurso de fondo en " + RUTA_FONDO);
                return null;
            }

            Image imagenFondo = new Image(stream);
            ImageView fondoView = new ImageView(imagenFondo);
            fondoView.setPreserveRatio(true);
            fondoView.setSmooth(true);
            StackPane.setAlignment(fondoView, Pos.CENTER);

            widthProperty().addListener((obs, oldVal, newVal) -> ajustarFondo(fondoView, imagenFondo));
            heightProperty().addListener((obs, oldVal, newVal) -> ajustarFondo(fondoView, imagenFondo));
            ajustarFondo(fondoView, imagenFondo);

            return fondoView;
        } catch (Exception ex) {
            System.err.println("Error al cargar imagen de fondo: " + ex.getMessage());
            return null;
        }
    }

    /**
     * Escala proporcionalmente la imagen de fondo tomando el factor máximo entre ancho y alto
     * para cubrir todo el contenedor sin dejar bordes vacíos ni distorsionar la relación de aspecto.
     */
    private void ajustarFondo(ImageView fondoView, Image imagen) {
        double anchoPantalla = getWidth() > 0 ? getWidth() : 1200;
        double altoPantalla = getHeight() > 0 ? getHeight() : 750;
        double anchoImg = imagen.getWidth() > 0 ? imagen.getWidth() : anchoPantalla;
        double altoImg = imagen.getHeight() > 0 ? imagen.getHeight() : altoPantalla;

        double escala = Math.max(anchoPantalla / anchoImg, altoPantalla / altoImg);
        fondoView.setFitWidth(anchoImg * escala);
        fondoView.setFitHeight(altoImg * escala);
    }

    private VBox crearEncabezado() {
        Label lblMarca = new Label("ANTOJADOS");
        lblMarca.getStyleClass().add("etiqueta-login");

        Label lblTitulo = new Label("Iniciar sesion");
        lblTitulo.getStyleClass().add("titulo-login");

        lblDescripcion = new Label("Perfil seleccionado: Cliente");
        lblDescripcion.getStyleClass().add("descripcion-login");

        VBox box = new VBox(4, lblMarca, lblTitulo, lblDescripcion);
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }

    private VBox crearSelectorPerfil() {
        Label lblEtiqueta = new Label("Selecciona tu perfil");
        lblEtiqueta.getStyleClass().add("etiqueta-campo");

        ToggleGroup grupoPerfiles = new ToggleGroup();
        HBox filaPerfiles = new HBox(8);
        filaPerfiles.getStyleClass().add("selector-perfil");
        filaPerfiles.setAlignment(Pos.CENTER);

        for (Perfil perfil : Perfil.values()) {
            ToggleButton btnPerfil = new ToggleButton(perfil.getEtiqueta());
            btnPerfil.setToggleGroup(grupoPerfiles);
            btnPerfil.getStyleClass().add("boton-perfil");
            btnPerfil.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(btnPerfil, Priority.ALWAYS);

            if (perfil == Perfil.CLIENTE) {
                btnPerfil.setSelected(true);
            }

            btnPerfil.setOnAction(e -> {
                if (btnPerfil.isSelected()) {
                    perfilActual = perfil;
                    lblDescripcion.setText("Perfil seleccionado: " + perfil.getEtiqueta());
                    ocultarError();
                } else {
                    btnPerfil.setSelected(true);
                }
            });

            filaPerfiles.getChildren().add(btnPerfil);
        }

        return new VBox(8, lblEtiqueta, filaPerfiles);
    }

    private VBox crearFormulario(Runnable onIrRegistro, Runnable onVolverPortada) {
        Label lblCorreo = new Label("Correo electrónico");
        lblCorreo.getStyleClass().add("etiqueta-campo");

        txtCorreo = new TextField();
        txtCorreo.setPromptText("correo@antojados.com");
        txtCorreo.getStyleClass().add("campo-autenticacion");

        Label lblContrasena = new Label("Contraseña");
        lblContrasena.getStyleClass().add("etiqueta-campo");

        pfContrasena = new PasswordField();
        pfContrasena.setPromptText("Ingresa tu contraseña");
        pfContrasena.getStyleClass().add("campo-autenticacion");

        lblError = new Label();
        lblError.getStyleClass().add("error-login");
        lblError.setWrapText(true);
        lblError.setVisible(false);
        lblError.setManaged(false);

        Button btnIngresar = new Button("Ingresar");
        btnIngresar.getStyleClass().add("boton-principal");
        btnIngresar.setMaxWidth(Double.MAX_VALUE);
        btnIngresar.setDefaultButton(true);
        btnIngresar.setOnAction(e -> validarYEnviar());

        Button btnRegistro = new Button("Crear cuenta");
        btnRegistro.getStyleClass().add("boton-secundario");
        btnRegistro.setMaxWidth(Double.MAX_VALUE);
        btnRegistro.setOnAction(e -> {
            if (onIrRegistro != null) {
                onIrRegistro.run();
            }
        });

        Button btnVolver = new Button("Volver a portada");
        btnVolver.getStyleClass().add("boton-enlace");
        btnVolver.setOnAction(e -> {
            if (onVolverPortada != null) {
                onVolverPortada.run();
            }
        });

        HBox filaVolver = new HBox(btnVolver);
        filaVolver.setAlignment(Pos.CENTER);

        txtCorreo.setOnAction(e -> pfContrasena.requestFocus());
        pfContrasena.setOnAction(e -> validarYEnviar());

        Region espacio = new Region();
        espacio.setPrefHeight(4);

        return new VBox(10,
                lblCorreo,
                txtCorreo,
                lblContrasena,
                pfContrasena,
                lblError,
                espacio,
                btnIngresar,
                btnRegistro,
                filaVolver
        );
    }

    /**
     * Valida que los campos no estén vacíos y que el correo tenga formato básico
     * antes de invocar al {@link LoginHandler} con el perfil activo.
     */
    private void validarYEnviar() {
        String correo = txtCorreo.getText() != null ? txtCorreo.getText().trim() : "";
        String contrasena = pfContrasena.getText() != null ? pfContrasena.getText() : "";

        if (correo.isEmpty() || contrasena.isEmpty()) {
            mostrarError("Debes ingresar tu correo y contraseña.");
            return;
        }

        if (!correo.contains("@") || !correo.contains(".")) {
            mostrarError("Ingresa un correo electrónico válido.");
            return;
        }

        ocultarError();

        if (loginHandler != null) {
            loginHandler.onLogin(perfilActual, correo, contrasena);
        }
    }

    public void mostrarError(String mensaje) {
        lblError.setText(mensaje);
        lblError.setVisible(true);
        lblError.setManaged(true);
    }

    public void ocultarError() {
        lblError.setText("");
        lblError.setVisible(false);
        lblError.setManaged(false);
    }

    public Perfil getPerfilActual() {
        return perfilActual;
    }
}