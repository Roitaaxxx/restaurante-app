package com.mycompany.restauranteapp;

import javafx.application.Application;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.scene.text.Font;

import com.mycompany.restauranteapp.model.Autenticacion;
import com.mycompany.restauranteapp.model.Usuario;
import com.mycompany.restauranteapp.model.Rol;
import com.mycompany.restauranteapp.model.ArchivoPersistencia;
import com.mycompany.restauranteapp.model.Cliente;
import com.mycompany.restauranteapp.model.Direccion;
import com.mycompany.restauranteapp.model.Restaurante;
import com.mycompany.restauranteapp.model.Menu;
import com.mycompany.restauranteapp.model.Localidad;

import com.mycompany.restauranteapp.view.inicio.PortadaView;
import com.mycompany.restauranteapp.view.inicio.LoginView;
import com.mycompany.restauranteapp.view.inicio.RegistroView;

import com.mycompany.restauranteapp.view.administrador.PanelAdministradorView;
import com.mycompany.restauranteapp.view.mesero.PanelMeseroView;
import com.mycompany.restauranteapp.view.cliente.PanelClienteView;

import com.mycompany.restauranteapp.service.CorreoService;

import java.io.InputStream;
import java.util.ArrayList;

public class App extends Application {

    private Stage escenario;
    private final Autenticacion autenticacion = new Autenticacion();
    private final ArchivoPersistencia persistencia = new ArchivoPersistencia(ArchivoPersistencia.RUTA_POR_DEFECTO);

    @Override
    public void start(Stage escenario) {
        this.escenario = escenario;

        // Cargar las 4 fuentes reales del paquete com.mycompany.restauranteapp.fonts
        cargarFuentesPersonalizadas();

        // Sincronizar clientes y meseros guardados en datos_restaurante.dat
        sincronizarUsuariosGuardados();

        Rectangle2D limitesPantalla = Screen.getPrimary().getVisualBounds();
        double anchoSeguro = Math.min(1100, limitesPantalla.getWidth() - 80);
        double altoSeguro = Math.min(640, limitesPantalla.getHeight() - 80);

        escenario.setTitle("ANTOJADOS - ALGO MAS QUE UN ANTOJO");
        escenario.setMinWidth(850);
        escenario.setMinHeight(550);
        escenario.setWidth(anchoSeguro);
        escenario.setHeight(altoSeguro);
        escenario.centerOnScreen();

        mostrarPortada();

        escenario.show();
        escenario.setMaximized(true);

        escenario.maximizedProperty().addListener((obs, estabaMax, estaMax) -> {
            if (!estaMax) {
                escenario.setWidth(anchoSeguro);
                escenario.setHeight(altoSeguro);
                escenario.centerOnScreen();
            }
        });
    }

    private void cargarFuentesPersonalizadas() {
        String[] archivosFuentes = {
            "/com/mycompany/restauranteapp/fonts/Crazy Blocks.otf",
            "/com/mycompany/restauranteapp/fonts/Spicy Sauce.ttf",
            "/com/mycompany/restauranteapp/fonts/mochilo.otf",
            "/com/mycompany/restauranteapp/fonts/ragick.otf"
        };

        for (String ruta : archivosFuentes) {
            try (InputStream is = getClass().getResourceAsStream(ruta)) {
                if (is != null) {
                    Font f = Font.loadFont(is, 14);
                    if (f != null) {
                        System.out.println("Fuente cargada -> " + ruta + " | Nombre CSS: '" + f.getFamily() + "'");
                    }
                } else {
                    System.err.println("No se encontró la fuente: " + ruta);
                }
            } catch (Exception e) {
                System.err.println("Error al cargar fuente " + ruta + ": " + e.getMessage());
            }
        }
    }

    private Restaurante obtenerOCrearRestaurante() {
        Restaurante r = persistencia.existeArchivo() ? persistencia.cargarDatos() : null;
        if (r == null) {
            r = new Restaurante("Antojados", "/com/mycompany/restauranteapp/images/logo-antojados.png");
            persistencia.guardarDatos(r);
        }
        return r;
    }

    private void sincronizarUsuariosGuardados() {
        if (persistencia.existeArchivo()) {
            Restaurante r = persistencia.cargarDatos();
            if (r != null) {
                autenticacion.sincronizarDesdeRestaurante(r);
            }
        }
    }

    private void cambiarEscena(Parent raiz) {
        if (escenario.getScene() == null) {
            Rectangle2D limites = Screen.getPrimary().getVisualBounds();
            Scene escena = new Scene(
                raiz,
                Math.min(1100, limites.getWidth() - 80),
                Math.min(640, limites.getHeight() - 80)
            );
            cargarEstilos(escena);
            escenario.setScene(escena);
        } else {
            escenario.getScene().setRoot(raiz);
        }
    }

    private void mostrarPortada() {
        PortadaView portada = new PortadaView(
            () -> mostrarLogin(),
            () -> mostrarRegistro()
        );
        cambiarEscena(portada);
    }

    private void mostrarLogin() {
        LoginView login = new LoginView(
            () -> mostrarRegistro(),
            () -> mostrarPortada(),
            (perfil, correo, contrasena) -> iniciarSesion(perfil, correo, contrasena)
        );
        cambiarEscena(login);
    }

    private void mostrarRegistro() {

        Restaurante restaurante = obtenerOCrearRestaurante();

        RegistroView registro = new RegistroView(
            () -> mostrarLogin(),
            () -> mostrarPortada(),
            restaurante.getLocalidades(),
            (nombre, telefono, direccion, localidad, correo, contrasena) ->
                registrarCliente(nombre, telefono, direccion, localidad, correo, contrasena)
        );

        cambiarEscena(registro);
    }

    private void registrarCliente(
        String nombre,
        String telefono,
        String direccionTexto,
        Localidad localidad,
        String correo,
        String contrasena) {

        sincronizarUsuariosGuardados();

        Usuario nuevoUsuario = autenticacion.registrarCliente(
            correo.trim(),
            contrasena
        );

        if (nuevoUsuario == null) {
            mostrarMensaje(
                "Correo registrado",
                "Ya existe una cuenta asociada a este correo."
            );
            return;
        }

        Restaurante restaurante = obtenerOCrearRestaurante();

        int nuevoId = restaurante.getClientes().stream()
                .mapToInt(Cliente::getId)
                .max()
                .orElse(0) + 1;

        ArrayList<Direccion> direcciones = new ArrayList<>();
        direcciones.add(new Direccion(1, direccionTexto.trim(), localidad));

        Cliente cliente = new Cliente(nuevoId, nombre.trim(), telefono.trim(), nuevoUsuario, direcciones);
        restaurante.agregarCliente(cliente);
        persistencia.guardarDatos(restaurante);

        CorreoService.enviarBienvenidaAsync(correo.trim(), nombre.trim());

        mostrarMensaje(
            "Registro exitoso",
            "Tu cuenta ha sido creada correctamente. Te enviamos un correo de bienvenida."
        );

        mostrarLogin();
    }

    private void iniciarSesion(
            LoginView.Perfil perfilSeleccionado,
            String correo,
            String contrasena) {

        sincronizarUsuariosGuardados();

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

        abrirAplicacion(usuario);
    }

    private void abrirAplicacion(Usuario usuario) {
        switch (usuario.getRol()) {
            case ADMINISTRADOR:
                mostrarPanelAdministrador();
                break;
            case MESERO:
                mostrarPanelMesero();
                break;
            case CLIENTE:
                mostrarPanelCliente(usuario);
                break;
            default:
                mostrarMensaje("Error", "El usuario no tiene un rol válido.");
                break;
        }
    }

    private void mostrarPanelAdministrador() {
        PanelAdministradorView panel = new PanelAdministradorView(
            () -> mostrarLogin()
        );
        cambiarEscena(panel);
    }

    private void mostrarPanelMesero() {
    Restaurante restauranteGuardado = obtenerOCrearRestaurante();
    PanelMeseroView panel = new PanelMeseroView(
            restauranteGuardado,
            persistencia,
            () -> mostrarPortada()
    );
    cambiarEscena(panel);
    }

    private void mostrarPanelCliente(Usuario usuario) {
        Restaurante restauranteGuardado = obtenerOCrearRestaurante();
        Menu menuActual = restauranteGuardado.getMenu();

        Cliente clienteActual = null;
        if (restauranteGuardado.getClientes() != null) {
            for (Cliente c : restauranteGuardado.getClientes()) {
                if (c.getUsuario() != null && c.getUsuario().getCorreo().equalsIgnoreCase(usuario.getCorreo())) {
                    clienteActual = c;
                    break;
                }
            }
        }

        PanelClienteView panel = new PanelClienteView(
            menuActual,
            clienteActual,
            restauranteGuardado,
            persistencia,
            () -> mostrarLogin()
        );

        cambiarEscena(panel);
    }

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