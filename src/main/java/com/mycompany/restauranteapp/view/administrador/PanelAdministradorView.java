package com.mycompany.restauranteapp.view.administrador;

import com.mycompany.restauranteapp.model.ArchivoPersistencia;
import com.mycompany.restauranteapp.model.Localidad;
import com.mycompany.restauranteapp.model.Restaurante;
import java.util.ArrayList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class PanelAdministradorView extends BorderPane {

    private BorderPane contenido;
    private ScrollPane scrollContenido;
    private Button botonActivo;
    private Runnable accionCerrarSesion;
    private ArrayList<Localidad> localidades = new ArrayList<>();

    private Restaurante restaurante;
    private ArchivoPersistencia persistencia;

    public PanelAdministradorView(Runnable accionCerrarSesion) {
        this.accionCerrarSesion = accionCerrarSesion;

        this.persistencia = new ArchivoPersistencia("datos_restaurante.dat");
        if (this.persistencia.existeArchivo()) {
            this.restaurante = this.persistencia.cargarDatos();
        }
        if (this.restaurante == null) {
            this.restaurante = new Restaurante("Antojados", "/com/mycompany/restauranteapp/images/logo-antojados.png");
        }

        getStyleClass().add("admin-root");

        construirMenuLateral();
        construirContenido();

        mostrarInicio();
    }

    private void construirMenuLateral() {
        VBox menu = new VBox(5);
        menu.setPadding(new Insets(18, 14, 16, 14));
        menu.setPrefWidth(225);
        menu.getStyleClass().add("admin-sidebar");

        Label logo = new Label("ANTOJADOS");
        logo.getStyleClass().add("admin-logo");

        Label eslogan = new Label("ALGO MÁS QUE UN ANTOJO");
        eslogan.getStyleClass().add("admin-eslogan");

        VBox marca = new VBox(2, logo, eslogan);
        marca.setPadding(new Insets(0, 0, 14, 5));

        Label tituloMenu = new Label("ADMINISTRACIÓN");
        tituloMenu.getStyleClass().add("admin-titulo-menu");

        menu.getChildren().addAll(marca, tituloMenu);

        Button btnInicio = agregarBoton(menu, "Inicio", this::mostrarInicio);
        agregarBoton(menu, "Productos", this::mostrarProductos);
        agregarBoton(menu, "Categorías", this::mostrarCategorias);
        agregarBoton(menu, "Localidades", this::mostrarLocalidades);
        agregarBoton(menu, "Descuentos", this::mostrarDescuentos);
        agregarBoton(menu, "Mesas", this::mostrarMesas);
        agregarBoton(menu, "Meseros", this::mostrarMeseros);
        agregarBoton(menu, "Clientes", this::mostrarClientes);
        agregarBoton(menu, "Pedidos", this::mostrarPedidos);
        agregarBoton(menu, "Reservas", this::mostrarReservas);
        agregarBoton(menu, "Facturas", this::mostrarFacturas);

        botonActivo = btnInicio;
        botonActivo.getStyleClass().add("admin-menu-activo");

        setLeft(menu);
    }

    private Button agregarBoton(VBox menu, String texto, Runnable accion) {
        Button boton = new Button(texto);
        boton.getStyleClass().add("admin-menu-boton");
        boton.setMaxWidth(Double.MAX_VALUE);

        boton.setOnAction(e -> {
            if (botonActivo != null) {
                botonActivo.getStyleClass().remove("admin-menu-activo");
            }

            botonActivo = boton;

            if (!botonActivo.getStyleClass().contains("admin-menu-activo")) {
                botonActivo.getStyleClass().add("admin-menu-activo");
            }

            accion.run();
        });

        menu.getChildren().add(boton);
        return boton;
    }

    private void construirContenido() {
        contenido = new BorderPane();
        contenido.getStyleClass().add("admin-contenido");

        Region espaciador = new Region();
        HBox.setHgrow(espaciador, Priority.ALWAYS);

        Button cerrarSesion = new Button("Cerrar sesión");
        cerrarSesion.getStyleClass().add("admin-boton-cerrar");
        cerrarSesion.setOnAction(e -> {
            if (this.accionCerrarSesion != null) {
                this.accionCerrarSesion.run();
            }
        });

        HBox barraSuperior = new HBox(espaciador, cerrarSesion);
        barraSuperior.setAlignment(Pos.CENTER_RIGHT);
        barraSuperior.setPadding(new Insets(14, 35, 0, 35));

        scrollContenido = new ScrollPane();
        scrollContenido.setFitToWidth(true);
        scrollContenido.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollContenido.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        contenido.setTop(barraSuperior);
        contenido.setCenter(scrollContenido);
        setCenter(contenido);
    }

    private void ponerVista(Node vista) {
        scrollContenido.setContent(vista);
        scrollContenido.setVvalue(0);
    }

    private void mostrarInicio() {
        ponerVista(new InicioAdministradorView(restaurante));
    }

    private void mostrarProductos() {
        ponerVista(new ProductosView(restaurante, persistencia));
    }

    private void mostrarCategorias() {
        ponerVista(new CategoriasView(restaurante, persistencia));
    }

    private void mostrarLocalidades() {
        ponerVista(new LocalidadesView(restaurante, persistencia));
    }

    private void mostrarDescuentos() {
        ponerVista(new DescuentosView(restaurante, persistencia));
    }

    private void mostrarMesas() {
        ponerVista(new MesasView(restaurante, persistencia));
    }

    private void mostrarMeseros() {
        ponerVista(new MeserosView(restaurante, persistencia));
    }

    private void mostrarClientes() {
        ponerVista(new ClientesView(restaurante, persistencia));
    }

    private void mostrarPedidos() {
        ponerVista(new PedidosAdminView(restaurante, persistencia));
    }

    private void mostrarReservas() {
        ponerVista(new ReservasView(restaurante, persistencia));
    }

    private void mostrarFacturas() {
        ponerVista(new FacturasView(restaurante));
    }
}