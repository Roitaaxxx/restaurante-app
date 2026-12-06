package com.mycompany.restauranteapp.view.inicio;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;

import java.io.InputStream;

public class RegistroView extends StackPane {

    @FunctionalInterface
    public interface RegistroHandler {
        void onRegistrar(String correo, String contrasena);
    }

    private static final String RUTA_FONDO = "/com/mycompany/restauranteapp/images/fondo-login.png";

    private final RegistroHandler registroHandler;

    private TextField campoCorreo;
    private PasswordField campoContrasena;
    private PasswordField campoConfirmar;
    private Label lblError;

    public RegistroView(Runnable accionLogin, Runnable accionVolver) {
        this(accionLogin, accionVolver, null);
    }

    public RegistroView(Runnable accionLogin, Runnable accionVolver, RegistroHandler registroHandler) {
        this.registroHandler = registroHandler;
        construirVista(accionLogin, accionVolver);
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

        Label textoCorreo = new Label("CORREO ELECTRÓNICO");
        textoCorreo.getStyleClass().add("etiqueta-registro");

        campoCorreo = new TextField();
        campoCorreo.setPromptText("correo@antojados.com");
        campoCorreo.getStyleClass().add("campo-autenticacion");

        Label textoContrasena = new Label("CONTRASEÑA");
        textoContrasena.getStyleClass().add("etiqueta-registro");

        campoContrasena = new PasswordField();
        campoContrasena.setPromptText("Crea una contraseña");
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

        campoCorreo.setOnAction(e -> campoContrasena.requestFocus());
        campoContrasena.setOnAction(e -> campoConfirmar.requestFocus());
        campoConfirmar.setOnAction(e -> validarYRegistrar());

        Region espacio = new Region();
        espacio.setPrefHeight(2);

        VBox formulario = new VBox(
                10,
                encabezado,
                textoCorreo,
                campoCorreo,
                textoContrasena,
                campoContrasena,
                textoConfirmar,
                campoConfirmar,
                lblError,
                espacio,
                botonRegistro,
                filaLogin,
                filaVolver
        );

        formulario.setAlignment(Pos.CENTER_LEFT);
        formulario.setMaxWidth(420);
        formulario.setPadding(new Insets(28, 32, 28, 32));
        formulario.getStyleClass().add("panel-autenticacion");

        StackPane.setAlignment(formulario, Pos.CENTER_RIGHT);
        StackPane.setMargin(formulario, new Insets(20, 55, 20, 20));

        if (fondo != null) {
            getChildren().addAll(fondo, capaOscura, formulario);
        } else {
            getChildren().addAll(capaOscura, formulario);
        }
    }

    private ImageView crearFondoImagen() {
        try (InputStream stream = getClass().getResourceAsStream(RUTA_FONDO)) {
            if (stream == null) {
                System.err.println("Aviso: No se encontró el recurso de fondo en " + RUTA_FONDO);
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
            System.err.println("Error al cargar fondo de registro: " + ex.getMessage());
            return null;
        }
    }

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

        Label descripcion = new Label("Regístrate y comienza a disfrutar de tus antojos favoritos.");
        descripcion.getStyleClass().add("descripcion-registro");
        descripcion.setWrapText(true);

        VBox encabezado = new VBox(6, bienvenida, titulo, descripcion);
        encabezado.setAlignment(Pos.CENTER_LEFT);
        return encabezado;
    }

    private void validarYRegistrar() {
        String correo = campoCorreo.getText() != null ? campoCorreo.getText().trim() : "";
        String pass = campoContrasena.getText() != null ? campoContrasena.getText() : "";
        String confirmar = campoConfirmar.getText() != null ? campoConfirmar.getText() : "";

        if (correo.isEmpty() || pass.isEmpty() || confirmar.isEmpty()) {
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

        if (registroHandler != null) {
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