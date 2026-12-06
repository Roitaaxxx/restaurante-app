
package com.mycompany.restauranteapp;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import javafx.scene.text.Font;

import com.mycompany.restauranteapp.model.Autenticacion;
import com.mycompany.restauranteapp.model.Usuario;
import com.mycompany.restauranteapp.model.Rol;

import com.mycompany.restauranteapp.view.inicio.PortadaView;
import com.mycompany.restauranteapp.view.inicio.LoginView;
import com.mycompany.restauranteapp.view.inicio.RegistroView;

import com.mycompany.restauranteapp.view.administrador.PanelAdministradorView;
import com.mycompany.restauranteapp.view.mesero.PanelMeseroView;
import com.mycompany.restauranteapp.view.cliente.PanelClienteView;

import com.mycompany.restauranteapp.model.Menu;
import com.mycompany.restauranteapp.service.MenuInicializador;

public class App extends Application {

    private Stage escenario;

    // Instancia única de autenticación
    private final Autenticacion autenticacion = new Autenticacion();
    
    private final Menu menu = MenuInicializador.crearMenu();

    @Override
    public void start(Stage escenario) {

        this.escenario = escenario;

        // Cargar fuente de la aplicación
        Font.loadFont(
            getClass().getResourceAsStream(
                "/com/mycompany/restauranteapp/fonts/spicy_sauce.ttf"
            ), 14
        );

        // Mostrar portada
        mostrarPortada();

        escenario.setTitle("ANTOJADOS - ALGO MAS QUE UN ANTOJO");
        escenario.setMinWidth(900);
        escenario.setMinHeight(600);
        escenario.show();
    }

    // =====================================
    // MOSTRAR PORTADA
    // =====================================

    private void mostrarPortada() {

        PortadaView portada = new PortadaView(
            () -> mostrarLogin(),
            () -> mostrarRegistro()
        );

        Scene escena = new Scene(portada, 1200, 750);

        cargarEstilos(escena);

        escenario.setScene(escena);
    }

    // =====================================
    // MOSTRAR LOGIN
    // =====================================

    private void mostrarLogin() {

        LoginView login = new LoginView(
            () -> mostrarRegistro(),
            () -> mostrarPortada(),
            (perfil, correo, contrasena) ->
                iniciarSesion(perfil, correo, contrasena)
        );

        Scene escena = new Scene(login, 1200, 750);

        cargarEstilos(escena);

        escenario.setScene(escena);
    }

    // =====================================
    // MOSTRAR REGISTRO
    // =====================================

    private void mostrarRegistro() {

        RegistroView registro = new RegistroView(
            () -> mostrarLogin(),
            () -> mostrarPortada(),
            (correo, contrasena) -> registrarCliente(correo, contrasena)
        );

        Scene escena = new Scene(registro, 1200, 750);

        cargarEstilos(escena);

        escenario.setScene(escena);
    }

    // =====================================
    // REGISTRAR CLIENTE
    // =====================================

    private void registrarCliente(String correo, String contrasena) {

        Usuario nuevoCliente = autenticacion.registrarCliente(
            correo.trim(),
            contrasena
        );

        if (nuevoCliente == null) {

            mostrarMensaje(
                "Correo registrado",
                "Ya existe una cuenta asociada a este correo."
            );

        } else {

            mostrarMensaje(
                "Registro exitoso",
                "Tu cuenta ha sido creada correctamente."
            );

            mostrarLogin();
        }
    }

    // =====================================
    // INICIAR SESIÓN
    // =====================================

    private void iniciarSesion(
        LoginView.Perfil perfilSeleccionado,
        String correo,
        String contrasena) {

        Usuario usuario = autenticacion.validarCredenciales(
            correo.trim(),
            contrasena
        );

        if (usuario == null) {

            mostrarMensaje(
                "Error de inicio de sesión",
                "El correo o la contraseña son incorrectos, o la cuenta está inactiva."
            );

            return;
        }

        // Comprobar que el perfil seleccionado coincida con el rol del usuario
        boolean perfilCorrecto = false;

        switch (perfilSeleccionado) {

            case ADMINISTRADOR:
                perfilCorrecto = usuario.getRol() == Rol.ADMINISTRADOR;
                break;

            case MESERO:
                perfilCorrecto = usuario.getRol() == Rol.MESERO;
                break;

            case CLIENTE:
                perfilCorrecto = usuario.getRol() == Rol.CLIENTE;
                break;
        }

        if (!perfilCorrecto) {

            mostrarMensaje(
                "Perfil incorrecto",
                "La cuenta no pertenece al perfil seleccionado."
            );

            return;
        }

        // Abrir la aplicación según el rol del usuario
        abrirAplicacion(usuario);
    }

    // =====================================
    // ABRIR APLICACIÓN SEGÚN EL ROL
    // =====================================

    private void abrirAplicacion(Usuario usuario) {

        switch (usuario.getRol()) {

            case ADMINISTRADOR:

                mostrarPanelAdministrador();
                break;

            case MESERO:

                mostrarPanelMesero();
                break;

            case CLIENTE:

                mostrarPanelCliente();
                break;

            default:

                mostrarMensaje(
                    "Error",
                    "El usuario no tiene un rol válido."
                );
                break;
        }
    }

    // =====================================
    // PANEL ADMINISTRADOR
    // =====================================

    private void mostrarPanelAdministrador() {

        PanelAdministradorView panel = new PanelAdministradorView(
            () -> mostrarLogin()
        );

        Scene escena = new Scene(panel, 1200, 750);
        cargarEstilos(escena);
        escenario.setScene(escena);
    }

    // =====================================
    // PANEL MESERO
    // =====================================

    private void mostrarPanelMesero() {

        PanelMeseroView panel = new PanelMeseroView();

        Scene escena = new Scene(panel, 1200, 750);

        cargarEstilos(escena);

        escenario.setScene(escena);
    }

    // =====================================
    // PANEL CLIENTE
    // =====================================

    private void mostrarPanelCliente() {

        PanelClienteView panel = new PanelClienteView(
            menu,
            () -> mostrarLogin()
        );

        Scene escena = new Scene(panel, 1200, 750);

        cargarEstilos(escena);

        escenario.setScene(escena);
    }
    
    // =====================================
    // CARGAR ESTILOS CSS
    // =====================================

    private void cargarEstilos(Scene escena) {

        var estiloGlobal = App.class.getResource("global.css");
        var estiloInicio = App.class.getResource("inicio.css");
        var estiloAutenticacion = App.class.getResource("autenticacion.css");
        var estiloCliente = App.class.getResource("cliente.css");

        if (estiloCliente == null) {
            throw new RuntimeException("No se encontró cliente.css");
        }

        escena.getStylesheets().add(estiloCliente.toExternalForm());

        if (estiloGlobal == null) {
            throw new RuntimeException("No se encontró global.css");
        }

        if (estiloInicio == null) {
            throw new RuntimeException("No se encontró inicio.css");
        }

        if (estiloAutenticacion == null) {
            throw new RuntimeException("No se encontró autenticacion.css");
        }
        
        var estiloAdmin = App.class.getResource("administrador.css");

        if (estiloAdmin != null) {
            escena.getStylesheets().add(estiloAdmin.toExternalForm());
        }
        escena.getStylesheets().add(estiloGlobal.toExternalForm());
        escena.getStylesheets().add(estiloInicio.toExternalForm());
        escena.getStylesheets().add(estiloAutenticacion.toExternalForm());
    }

    // =====================================
    // MOSTRAR MENSAJES
    // =====================================

    private void mostrarMensaje(String titulo, String mensaje) {

        Alert alerta = new Alert(Alert.AlertType.INFORMATION);

        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);

        alerta.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
