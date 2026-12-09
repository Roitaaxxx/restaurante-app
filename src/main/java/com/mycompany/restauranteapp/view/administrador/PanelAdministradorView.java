package com.mycompany.restauranteapp.view.administrador;

import com.mycompany.restauranteapp.model.ArchivoPersistencia;
import com.mycompany.restauranteapp.model.Restaurante;
import java.io.InputStream;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class PanelAdministradorView extends BorderPane {

    private ScrollPane scrollContenido;
    private Button botonActivo;
    private Runnable accionCerrarSesion;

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

    // =====================================
    // MENÚ LATERAL
    // =====================================

    private void construirMenuLateral() {
        VBox menu = new VBox(4);
        menu.setPadding(new Insets(18, 14, 16, 14));
        menu.setPrefWidth(235);
        menu.getStyleClass().add("admin-sidebar");

        VBox marca = crearEncabezadoMarca();
        marca.setPadding(new Insets(0, 0, 12, 4));

        Label tituloMenu = new Label("ADMINISTRACIÓN");
        tituloMenu.getStyleClass().add("admin-titulo-menu");

        menu.getChildren().addAll(marca, tituloMenu);

        Button btnInicio = agregarBoton(menu, "🏠  Inicio", this::mostrarInicio);
        agregarBoton(menu, "📦  Productos", this::mostrarProductos);
        agregarBoton(menu, "🗂️  Categorías", this::mostrarCategorias);
        agregarBoton(menu, "📍  Localidades", this::mostrarLocalidades);
        agregarBoton(menu, "🏷️  Descuentos", this::mostrarDescuentos);
        agregarBoton(menu, "🪑  Mesas", this::mostrarMesas);
        agregarBoton(menu, "👨‍🍳  Meseros", this::mostrarMeseros);
        agregarBoton(menu, "👥  Clientes", this::mostrarClientes);
        agregarBoton(menu, "🛒  Pedidos", this::mostrarPedidos);
        agregarBoton(menu, "📅  Reservas", this::mostrarReservas);
        agregarBoton(menu, "📄  Facturas", this::mostrarFacturas);

        Region espaciador = new Region();
        VBox.setVgrow(espaciador, Priority.ALWAYS);

        Button cerrarSesion = new Button("↪  Cerrar sesión");
        cerrarSesion.getStyleClass().add("admin-boton-cerrar");
        cerrarSesion.setMaxWidth(Double.MAX_VALUE);
        cerrarSesion.setOnAction(e -> {
            if (this.accionCerrarSesion != null) {
                this.accionCerrarSesion.run();
            }
        });

        menu.getChildren().addAll(espaciador, cerrarSesion);

        botonActivo = btnInicio;
        botonActivo.getStyleClass().add("admin-menu-activo");

        setLeft(menu);
    }

    private VBox crearEncabezadoMarca() {
        VBox caja = new VBox(2);
        caja.setAlignment(Pos.CENTER);

        InputStream flujoLogo = getClass().getResourceAsStream(
                "/com/mycompany/restauranteapp/images/logo-antojados.png"
        );
        if (flujoLogo != null) {
            ImageView imgLogo = new ImageView(new Image(flujoLogo));
            imgLogo.setFitWidth(72);
            imgLogo.setFitHeight(54);
            imgLogo.setPreserveRatio(true);
            caja.getChildren().add(imgLogo);
        }

        Label logo = new Label("ANTOJADOS");
        logo.getStyleClass().add("admin-logo");

        Label eslogan = new Label("ALGO MÁS QUE UN ANTOJO");
        eslogan.getStyleClass().add("admin-eslogan");

        caja.getChildren().addAll(logo, eslogan);
        return caja;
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

    // =====================================
    // ÁREA DE CONTENIDO
    // =====================================

    private void construirContenido() {
        BorderPane contenido = new BorderPane();
        contenido.getStyleClass().add("admin-contenido");

        Label miga = new Label("Panel de Administración  >  Inicio");
        miga.getStyleClass().add("admin-descripcion");

        HBox barraSuperior = new HBox(miga);
        barraSuperior.setAlignment(Pos.CENTER_LEFT);
        barraSuperior.setPadding(new Insets(14, 28, 6, 28));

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

    // =====================================
    // NAVEGACIÓN ENTRE VISTAS
    // =====================================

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