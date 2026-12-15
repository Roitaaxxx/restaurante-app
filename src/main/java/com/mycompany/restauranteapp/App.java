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

/**
 * Controlador principal y punto de entrada de la aplicación JavaFX Restaurante Antojados.
 *
 * <p>Intención: Orquestar el ciclo de vida de la ventana ({@code Stage}), inicializar los
 * recursos tipográficos y estilos CSS globales, coordinar la navegación desacoplada entre
 * las vistas de cada rol (Portada, Administrador, Mesero y Cliente) y garantizar que la
 * autenticación y la persistencia binaria ({@code datos_restaurante.dat}) permanezcan
 * sincronizadas en cada transición.</p>
 */
public class App extends Application {

    private Stage escenario;

    /**
     * Gestor central de credenciales y roles en memoria. Se sincroniza contra el
     * archivo serializado antes de cada validación o registro para reflejar cambios
     * hechos desde el módulo de Administración (ej. creación o desactivación de meseros).
     */
    private final Autenticacion autenticacion = new Autenticacion();

    /**
     * Manejador único de lectura/escritura sobre el archivo binario por defecto,
     * evitando múltiples instancias concurrentes apuntando al mismo recurso en disco.
     */
    private final ArchivoPersistencia persistencia = new ArchivoPersistencia(ArchivoPersistencia.RUTA_POR_DEFECTO);

    /**
     * Configura la ventana principal adaptándose dinámicamente a la resolución del monitor
     * del usuario y registra un listener sobre {@code maximizedProperty} para restaurar
     * dimensiones proporcionales centradas cuando se desmaximiza la ventana.
     */
    @Override
    public void start(Stage escenario) {
        this.escenario = escenario;

        // Las fuentes deben cargarse antes de construir la escena para que CSS las reconozca
        cargarFuentesPersonalizadas();

        // Recupera en memoria los clientes y meseros persistidos en ejecuciones previas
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

    /**
     * Registra en el motor gráfico de JavaFX las tipografías embebidas en resources
     * para mantener la identidad visual de la marca sin depender de fuentes instaladas en el SO.
     */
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

    /**
     * Recupera el grafo completo de objetos del restaurante desde disco o inicializa
     * una instancia base con datos semilla si es la primera ejecución del sistema.
     */
    private Restaurante obtenerOCrearRestaurante() {
        Restaurante r = persistencia.existeArchivo() ? persistencia.cargarDatos() : null;
        if (r == null) {
            r = new Restaurante("Antojados", "/com/mycompany/restauranteapp/images/logo-antojados.png");
            persistencia.guardarDatos(r);
        }
        return r;
    }

    /**
     * Actualiza la tabla interna de usuarios de {@code Autenticacion} con los registros
     * almacenados en {@code Restaurante}, manteniendo consistencia entre el modelo y el login.
     */
    private void sincronizarUsuariosGuardados() {
        if (persistencia.existeArchivo()) {
            Restaurante r = persistencia.cargarDatos();
            if (r != null) {
                autenticacion.sincronizarDesdeRestaurante(r);
            }
        }
    }

    /**
     * Reemplaza el nodo raíz ({@code setRoot}) de la escena existente en lugar de instanciar
     * una {@code Scene} nueva en cada navegación.
     * Justificación: Preserva el estado maximizado de la ventana, evita parpadeos visuales y
     * mantiene cargadas las hojas de estilo CSS sin duplicar recursos en memoria.
     */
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

    /**
     * Ejecuta el alta transaccional de un nuevo cliente:
     * 1) Valida unicidad del correo electrónico.
     * 2) Genera un ID autoincremental seguro y crea la entidad Cliente con su primera Dirección.
     * 3) Persiste en {@code datos_restaurante.dat} y dispara el correo de bienvenida de forma
     *    asíncrona ({@code enviarBienvenidaAsync}) para no congelar el hilo gráfico de JavaFX.
     */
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

    /**
     * Valida en dos etapas el acceso al sistema: primero verifica credenciales y estado
     * activo de la cuenta, y segundo comprueba que el rol del usuario coincida con el
     * perfil seleccionado en la interfaz para evitar escalamiento o acceso cruzado entre módulos.
     */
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

    /**
     * Enruta al usuario autenticado hacia el módulo correspondiente según su {@code Rol}.
     */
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

    /**
     * Resuelve la entidad de dominio {@code Cliente} asociada al {@code Usuario} autenticado
     * antes de construir {@code PanelClienteView}, garantizando que el perfil, direcciones
     * e historial de pedidos correspondan exactamente al cliente en sesión.
     */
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

    /**
     * Carga en cascada todas las hojas de estilo CSS de la aplicación.
     * Justificación: Se registran todos los CSS en la escena raíz para que cualquier cambio
     * dinámico de vista ({@code setRoot}) conserve inmediatamente las reglas visuales sin
     * flashes de contenido sin estilo, validando tempranamente la existencia de cada archivo.
     */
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