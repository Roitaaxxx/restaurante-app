package com.mycompany.restauranteapp.view.inicio;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;

import com.mycompany.restauranteapp.model.Localidad;
import javafx.collections.FXCollections;
import javafx.scene.control.ComboBox;
import javafx.util.StringConverter;
import java.util.ArrayList;
import java.io.InputStream;

/**
 * Pantalla de registro de nuevos clientes con soporte para datos personales, dirección y localidad.
 *
 * <p>Intención: Capturar y validar los datos necesarios para crear una cuenta de {@code Cliente}
 * (nombre, teléfono, dirección inicial, {@code Localidad} de cobertura, correo y contraseña
 * confirmada de mínimo 6 caracteres), despachando el resultado hacia {@link RegistroCompletoHandler}
 * o {@link RegistroHandler}.</p>
 */
public class RegistroView extends StackPane {

    /**
     * Handler simplificado para registro únicamente con credenciales.
     */
    @FunctionalInterface
    public interface RegistroHandler {
        void onRegistrar(String correo, String contrasena);
    }

    /**
     * Handler completo con datos de perfil y ubicación inicial del cliente.
     */
    @FunctionalInterface
    public interface RegistroCompletoHandler {
        void onRegistrarCompleto(
                String nombre,
                String telefono,
                String direccion,
                Localidad localidad,
                String correo,
                String contrasena
        );
    }

    private static final String RUTA_FONDO = "/com/mycompany/restauranteapp/images/fondo-login.png";

    private final RegistroHandler registroHandler;
    private final RegistroCompletoHandler registroCompletoHandler;

    private TextField campoNombre;
    private TextField campoTelefono;
    private TextField campoDireccion;
    private TextField campoCorreo;
    private ComboBox<Localidad> campoLocalidad;
    private PasswordField campoContrasena;
    private PasswordField campoConfirmar;
    private Label lblError;

    public RegistroView(Runnable accionLogin, Runnable accionVolver) {
        this(accionLogin, accionVolver, (RegistroHandler) null);
    }

    public RegistroView(Runnable accionLogin, Runnable accionVolver, RegistroHandler registroHandler) {
        this.registroHandler = registroHandler;
        this.registroCompletoHandler = null;
        construirVista(accionLogin, accionVolver);
    }

    public RegistroView(Runnable accionLogin, Runnable accionVolver, RegistroCompletoHandler registroCompletoHandler) {
        this.registroHandler = null;
        this.registroCompletoHandler = registroCompletoHandler;
        construirVista(accionLogin, accionVolver);
    }
    
    public RegistroView(
        Runnable accionLogin,
        Runnable accionVolver,
        ArrayList<Localidad> localidades,
        RegistroCompletoHandler registroCompletoHandler) {

        this.registroHandler = null;
        this.registroCompletoHandler = registroCompletoHandler;

        construirVista(accionLogin, accionVolver);

        campoLocalidad.setItems(
                FXCollections.observableArrayList(localidades)
        );
    }
    
    private void construirVista(Runnable accionLogin, Runnable accionVolver) {
        getStyleClass().add("login-root");

        Rectangle recortePantalla = new Rectangle();
        recortePantalla.widthProperty().bind(widthProperty());
        recortePantalla.heightProperty().bind(heightProperty());
        setClip(recortePantalla);

        ImageView fondo = crearFondoImagen();

        Region capaOscura = new Region();
        capaOscura.getStyleClass().add("capa-login");
        capaOscura.prefWidthProperty().bind(widthProperty());
        capaOscura.prefHeightProperty().bind(heightProperty());

        VBox encabezado = crearEncabezado();

        Label textoNombre = new Label("NOMBRE COMPLETO");
        textoNombre.getStyleClass().add("etiqueta-registro");

        campoNombre = new TextField();
        campoNombre.setPromptText("Ej: Laura Martínez");
        campoNombre.getStyleClass().add("campo-autenticacion");

        Label textoTelefono = new Label("TELÉFONO");
        textoTelefono.getStyleClass().add("etiqueta-registro");

        campoTelefono = new TextField();
        campoTelefono.setPromptText("Ej: 3001234567");
        campoTelefono.getStyleClass().add("campo-autenticacion");

        Label textoDireccion = new Label("DIRECCIÓN DE ENTREGA");
        textoDireccion.getStyleClass().add("etiqueta-registro");

        campoDireccion = new TextField();
        campoDireccion.setPromptText("Ej: Calle 45 # 12-30, Barrio Centro");
        campoDireccion.getStyleClass().add("campo-autenticacion");
        
        Label textoLocalidad = new Label("LOCALIDAD");
        textoLocalidad.getStyleClass().add("etiqueta-registro");

        campoLocalidad = new ComboBox<>();
        campoLocalidad.setPromptText("Selecciona tu localidad");
        campoLocalidad.setMaxWidth(Double.MAX_VALUE);
        campoLocalidad.getStyleClass().add("campo-autenticacion");

        campoLocalidad.setConverter(new StringConverter<Localidad>() {
            @Override
            public String toString(Localidad localidad) {
                return localidad == null ? "" : localidad.getNombre();
            }

            @Override
            public Localidad fromString(String texto) {
                return null;
            }
        });
        
        Label textoCorreo = new Label("CORREO ELECTRÓNICO");
        textoCorreo.getStyleClass().add("etiqueta-registro");

        campoCorreo = new TextField();
        campoCorreo.setPromptText("correo@antojados.com");
        campoCorreo.getStyleClass().add("campo-autenticacion");

        Label textoContrasena = new Label("CONTRASEÑA");
        textoContrasena.getStyleClass().add("etiqueta-registro");

        campoContrasena = new PasswordField();
        campoContrasena.setPromptText("Crea una contraseña (mín. 6 caracteres)");
        campoContrasena.getStyleClass().add("campo-autenticacion");

        Label textoConfirmar = new Label("CONFIRMAR CONTRASEÑA");
        textoConfirmar.getStyleClass().add("etiqueta-registro");

        campoConfirmar = new PasswordField();
        campoConfirmar.setPromptText("Repite tu contraseña");
        campoConfirmar.getStyleClass().add("campo-autenticacion");

        lblError = new Label();
        lblError.getStyleClass().add("error-login");
        lblError.setWrapText(true);
        lblError.setVisible(false);
        lblError.setManaged(false);

        Button botonRegistro = new Button("CREAR MI CUENTA  →");
        botonRegistro.getStyleClass().add("boton-principal");
        botonRegistro.setMaxWidth(Double.MAX_VALUE);
        botonRegistro.setDefaultButton(true);
        botonRegistro.setOnAction(e -> validarYRegistrar());

        Label pregunta = new Label("¿YA TIENES UNA CUENTA?");
        pregunta.getStyleClass().add("texto-registro");

        Button botonLogin = new Button("INICIAR SESIÓN");
        botonLogin.getStyleClass().add("boton-enlace");
        botonLogin.setOnAction(e -> {
            if (accionLogin != null) {
                accionLogin.run();
            }
        });

        HBox filaLogin = new HBox(6, pregunta, botonLogin);
        filaLogin.setAlignment(Pos.CENTER);

        Button botonVolver = new Button("← Volver a la portada");
        botonVolver.getStyleClass().add("boton-enlace");
        botonVolver.setOnAction(e -> {
            if (accionVolver != null) {
                accionVolver.run();
            }
        });

        HBox filaVolver = new HBox(botonVolver);
        filaVolver.setAlignment(Pos.CENTER);

        campoNombre.setOnAction(e -> campoTelefono.requestFocus());
        campoTelefono.setOnAction(e -> campoDireccion.requestFocus());
        campoDireccion.setOnAction(e -> campoLocalidad.requestFocus());
        campoLocalidad.setOnKeyPressed(e -> {
            if (e.getCode() == javafx.scene.input.KeyCode.ENTER) {
                campoCorreo.requestFocus();
            }
        });
        campoCorreo.setOnAction(e -> campoContrasena.requestFocus());
        campoContrasena.setOnAction(e -> campoConfirmar.requestFocus());
        campoConfirmar.setOnAction(e -> validarYRegistrar());

        VBox formulario = new VBox(
                8,
                encabezado,
                textoNombre,
                campoNombre,
                textoTelefono,
                campoTelefono,
                textoDireccion,
                campoDireccion,
                textoLocalidad,
                campoLocalidad,
                textoCorreo,
                campoCorreo,
                textoContrasena,
                campoContrasena,
                textoConfirmar,
                campoConfirmar,
                lblError,
                botonRegistro,
                filaLogin,
                filaVolver
        );

        formulario.setAlignment(Pos.CENTER_LEFT);
        formulario.setMaxWidth(430);
        formulario.setPadding(new Insets(22, 30, 22, 30));
        formulario.getStyleClass().add("panel-autenticacion");

        ScrollPane scroll = new ScrollPane(formulario);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        scroll.setMaxWidth(455);

        StackPane.setAlignment(scroll, Pos.CENTER_RIGHT);
        StackPane.setMargin(scroll, new Insets(15, 45, 15, 20));

        if (fondo != null) {
            getChildren().addAll(fondo, capaOscura, scroll);
        } else {
            getChildren().addAll(capaOscura, scroll);
        }
    }

    private ImageView crearFondoImagen() {
        try (InputStream stream = getClass().getResourceAsStream(RUTA_FONDO)) {
            if (stream == null) {
                return null;
            }
            Image imagen = new Image(stream);
            ImageView fondo = new ImageView(imagen);
            fondo.setPreserveRatio(true);
            fondo.setSmooth(true);
            StackPane.setAlignment(fondo, Pos.CENTER);

            widthProperty().addListener((obs, oldVal, newVal) -> ajustarFondo(fondo, imagen));
            heightProperty().addListener((obs, oldVal, newVal) -> ajustarFondo(fondo, imagen));
            ajustarFondo(fondo, imagen);
            return fondo;
        } catch (Exception ex) {
            return null;
        }
    }

    /**
     * Escala proporcionalmente la imagen de fondo para cubrir toda la ventana sin bandas vacías.
     */
    private void ajustarFondo(ImageView fondo, Image imagen) {
        double anchoPantalla = getWidth() > 0 ? getWidth() : 1200;
        double altoPantalla = getHeight() > 0 ? getHeight() : 750;
        double anchoImg = imagen.getWidth() > 0 ? imagen.getWidth() : anchoPantalla;
        double altoImg = imagen.getHeight() > 0 ? imagen.getHeight() : altoPantalla;

        double escala = Math.max(anchoPantalla / anchoImg, altoPantalla / altoImg);
        fondo.setFitWidth(anchoImg * escala);
        fondo.setFitHeight(altoImg * escala);
    }

    private VBox crearEncabezado() {
        Label bienvenida = new Label("ÚNETE A ANTOJADOS");
        bienvenida.getStyleClass().add("bienvenida-registro");

        Label titulo = new Label("CREAR CUENTA");
        titulo.getStyleClass().add("titulo-registro");

        Label descripcion = new Label("Completa tus datos personales para disfrutar de tus antojos favoritos.");
        descripcion.getStyleClass().add("descripcion-registro");
        descripcion.setWrapText(true);

        VBox encabezado = new VBox(4, bienvenida, titulo, descripcion);
        encabezado.setAlignment(Pos.CENTER_LEFT);
        return encabezado;
    }

    /**
     * Verifica campos obligatorios, selección de localidad, formato de correo, longitud mínima
     * y coincidencia de contraseñas antes de ejecutar el handler de registro configurado.
     */
    private void validarYRegistrar() {
        String nombre = campoNombre.getText() != null ? campoNombre.getText().trim() : "";
        String telefono = campoTelefono.getText() != null ? campoTelefono.getText().trim() : "";
        String direccion = campoDireccion.getText() != null ? campoDireccion.getText().trim() : "";
        String correo = campoCorreo.getText() != null ? campoCorreo.getText().trim() : "";
        String pass = campoContrasena.getText() != null ? campoContrasena.getText() : "";
        String confirmar = campoConfirmar.getText() != null ? campoConfirmar.getText() : "";
        if (registroCompletoHandler != null && campoLocalidad.getValue() == null) {
            mostrarError("Selecciona la localidad donde recibirás tus pedidos.");
            return;
        }
        if (nombre.isEmpty() || telefono.isEmpty() || direccion.isEmpty()
                || correo.isEmpty() || pass.isEmpty() || confirmar.isEmpty()) {
            mostrarError("Completa todos los campos para crear tu cuenta.");
            return;
        }

        if (!correo.contains("@") || !correo.contains(".")) {
            mostrarError("Ingresa un correo electrónico válido.");
            return;
        }

        if (pass.length() < 6) {
            mostrarError("La contraseña debe tener al menos 6 caracteres.");
            return;
        }

        if (!pass.equals(confirmar)) {
            mostrarError("Las contraseñas no coinciden.");
            return;
        }

        ocultarError();

        if (registroCompletoHandler != null) {
            registroCompletoHandler.onRegistrarCompleto(
                nombre,
                telefono,
                direccion,
                campoLocalidad.getValue(),
                correo,
                pass
        );
        } else if (registroHandler != null) {
            registroHandler.onRegistrar(correo, pass);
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
}