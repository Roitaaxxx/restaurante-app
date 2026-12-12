package com.mycompany.restauranteapp.view.administrador;

import com.mycompany.restauranteapp.model.ArchivoPersistencia;
import com.mycompany.restauranteapp.model.Restaurante;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.Locale;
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
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.SVGPath;

public class PanelAdministradorView extends BorderPane {

    private ScrollPane scrollContenido;
    private Button botonActivo;
    private SVGPath iconoActivo;
    private Label lblSeccionActual;
    private Runnable accionCerrarSesion;

    private Restaurante restaurante;
    private ArchivoPersistencia persistencia;

    // Rutas vectoriales SVG para iconos nítidos 
    private static final String SVG_INICIO = "M3 9.5L12 3l9 6.5V20a1 1 0 0 1-1 1h-5v-6H9v6H4a1 1 0 0 1-1-1V9.5z";
    private static final String SVG_PRODUCTOS = "M21 16V8a2 2 0 0 0-1-1.73l-7-4a2 2 0 0 0-2 0l-7 4A2 2 0 0 0 3 8v8a2 2 0 0 0 1 1.73l7 4a2 2 0 0 0 2 0l7-4A2 2 0 0 0 21 16z M3.27 6.96L12 12.01l8.73-5.05 M12 22.08V12";
    private static final String SVG_CATEGORIAS = "M3 3h7v7H3V3zm11 0h7v7h-7V3zM3 14h7v7H3v-7zm11 0h7v7h-7v-7z";
    private static final String SVG_LOCALIDADES = "M12 2C8.13 2 5 5.13 5 9c0 5.25 7 13 7 13s7-7.75 7-13c0-3.87-3.13-7-7-7zm0 9.5a2.5 2.5 0 1 1 0-5 2.5 2.5 0 0 1 0 5z";
    private static final String SVG_DESCUENTOS = "M19 5L5 19M6.5 9a2.5 2.5 0 1 0 0-5 2.5 2.5 0 0 0 0 5zm11 11a2.5 2.5 0 1 0 0-5 2.5 2.5 0 0 0 0 5z";
    private static final String SVG_MESAS = "M3 11h18v2H3v-2zm2 2h2v7H5v-7zm12 0h2v7h-2v-7zM4 7h4v3H4V7zm12 0h4v3h-4V7z";
    private static final String SVG_MESEROS = "M12 12c2.7 0 4.8-2.1 4.8-4.8S14.7 2.4 12 2.4 7.2 4.5 7.2 7.2 9.3 12 12 12zm0 2.4c-3.2 0-9.6 1.6-9.6 4.8v2.4h19.2v-2.4c0-3.2-6.4-4.8-9.6-4.8z";
    private static final String SVG_CLIENTES = "M16 11c1.66 0 2.99-1.34 2.99-3S17.66 5 16 5c-1.66 0-3 1.34-3 3s1.34 3 3 3zm-8 0c1.66 0 2.99-1.34 2.99-3S9.66 5 8 5C6.34 5 5 6.34 5 8s1.34 3 3 3zm0 2c-2.33 0-7 1.17-7 3.5V19h14v-2.5c0-2.33-4.67-3.5-7-3.5zm8 0c-.29 0-.62.02-.97.05 1.16.84 1.97 1.97 1.97 3.45V19h6v-2.5c0-2.33-4.67-3.5-7-3.5z";
    private static final String SVG_PEDIDOS = "M7 18c-1.1 0-1.99.9-1.99 2S5.9 22 7 22s2-.9 2-2-.9-2-2-2zM1 2v2h2l3.6 7.59-1.35 2.45c-.16.28-.25.61-.25.96 0 1.1.9 2 2 2h12v-2H7.42c-.14 0-.25-.11-.25-.25l.03-.12.9-1.63h7.45c.75 0 1.41-.41 1.75-1.03l3.58-6.49A1.003 1.003 0 0 0 20 4H5.21l-.94-2H1zm16 16c-1.1 0-1.99.9-1.99 2s.89 2 1.99 2 2-.9 2-2-.9-2-2-2z";
    private static final String SVG_RESERVAS = "M19 4h-1V2h-2v2H8V2H6v2H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V6c0-1.1-.9-2-2-2zm0 16H5V10h14v10zm0-12H5V6h14v2z";
    private static final String SVG_FACTURAS = "M14 2H6c-1.1 0-2 .9-2 2v16c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2V8l-6-6zm2 16H8v-2h8v2zm0-4H8v-2h8v2zm-3-5V3.5L18.5 9H13z";
    private static final String SVG_SALIR = "M10 17l5-5-5-5v3H3v4h7v3zm9-14H12v2h7v14h-7v2h7c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2z";
    private static final String SVG_CAMPANA = "M12 22c1.1 0 2-.9 2-2h-4a2 2 0 0 0 2 2zm6-6v-5c0-3.07-1.64-5.64-4.5-6.32V4c0-.83-.67-1.5-1.5-1.5s-1.5.67-1.5 1.5v.68C7.63 5.36 6 7.92 6 11v5l-2 2v1h16v-1l-2-2z";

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
        setStyle("-fx-background-color: #FAF6F0;");

        construirMenuLateral();
        construirContenido();

        mostrarInicio();
    }

    // =====================================
    // MENÚ LATERAL
    // =====================================

    private void construirMenuLateral() {
        VBox menu = new VBox(3);
        menu.setPadding(new Insets(18, 14, 16, 14));
        menu.setPrefWidth(225);
        menu.setMinWidth(225);
        menu.setMaxWidth(225);
        menu.setStyle(
            "-fx-background-color: #F4EFE6; "
            + "-fx-border-color: transparent #E5DDD0 transparent transparent; "
            + "-fx-border-width: 1;"
        );

        VBox marca = crearEncabezadoMarca();
        marca.setPadding(new Insets(4, 0, 14, 0));

        Region separadorTop = new Region();
        separadorTop.setPrefHeight(1);
        separadorTop.setStyle("-fx-background-color: #E5DDD0;");
        VBox.setMargin(separadorTop, new Insets(0, 4, 10, 4));

        menu.getChildren().addAll(marca, separadorTop);

        Button btnInicio = agregarBoton(menu, "Inicio", SVG_INICIO, true, this::mostrarInicio);
        agregarBoton(menu, "Productos", SVG_PRODUCTOS, false, this::mostrarProductos);
        agregarBoton(menu, "Categorías", SVG_CATEGORIAS, false, this::mostrarCategorias);
        agregarBoton(menu, "Localidades", SVG_LOCALIDADES, false, this::mostrarLocalidades);
        agregarBoton(menu, "Descuentos", SVG_DESCUENTOS, false, this::mostrarDescuentos);
        agregarBoton(menu, "Mesas", SVG_MESAS, false, this::mostrarMesas);
        agregarBoton(menu, "Meseros", SVG_MESEROS, false, this::mostrarMeseros);
        agregarBoton(menu, "Clientes", SVG_CLIENTES, false, this::mostrarClientes);
        agregarBoton(menu, "Pedidos", SVG_PEDIDOS, false, this::mostrarPedidos);
        agregarBoton(menu, "Reservas", SVG_RESERVAS, false, this::mostrarReservas);
        agregarBoton(menu, "Facturas", SVG_FACTURAS, false, this::mostrarFacturas);

        Region espaciador = new Region();
        VBox.setVgrow(espaciador, Priority.ALWAYS);

        Region separadorBottom = new Region();
        separadorBottom.setPrefHeight(1);
        separadorBottom.setStyle("-fx-background-color: #E5DDD0;");
        VBox.setMargin(separadorBottom, new Insets(8, 2, 10, 2));

        // Perfil Admin
        HBox perfilAdmin = new HBox(10);
        perfilAdmin.setAlignment(Pos.CENTER_LEFT);
        perfilAdmin.setPadding(new Insets(2, 6, 8, 6));

        StackPane avatarSidebar = crearAvatarCircular(28);
        Label lblAdmin = new Label("Administrador(a)");
        lblAdmin.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #2B211A;");
        perfilAdmin.getChildren().addAll(avatarSidebar, lblAdmin);

        // Botón Cerrar sesión
        SVGPath iconoSalir = crearIconoSvg(SVG_SALIR, 14, "#4A3C31");
        Button cerrarSesion = new Button("Cerrar sesión", iconoSalir);
        cerrarSesion.setGraphicTextGap(8);
        cerrarSesion.setMaxWidth(Double.MAX_VALUE);
        cerrarSesion.setStyle(
            "-fx-background-color: #FFFFFF; "
            + "-fx-border-color: #DCD3C6; "
            + "-fx-border-radius: 8; "
            + "-fx-background-radius: 8; "
            + "-fx-padding: 8 12; "
            + "-fx-font-family: 'Segoe UI', sans-serif; "
            + "-fx-font-size: 12.5px; "
            + "-fx-font-weight: bold; "
            + "-fx-text-fill: #2B211A; "
            + "-fx-cursor: hand;"
        );
        cerrarSesion.setOnAction(e -> {
            if (this.accionCerrarSesion != null) {
                this.accionCerrarSesion.run();
            }
        });

        menu.getChildren().addAll(espaciador, separadorBottom, perfilAdmin, cerrarSesion);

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
            imgLogo.setFitWidth(94);
            imgLogo.setFitHeight(68);
            imgLogo.setPreserveRatio(true);
            caja.getChildren().add(imgLogo);
        }

        Label logo = new Label("ANTOJADOS");
        logo.setStyle(
            "-fx-font-family: 'Georgia', 'Times New Roman', serif; "
            + "-fx-font-size: 21px; "
            + "-fx-font-weight: bold; "
            + "-fx-text-fill: #2B1E16;"
        );

        Label eslogan = new Label("ALGO MÁS QUE UN ANTOJO");
        eslogan.setStyle(
            "-fx-font-family: 'Segoe UI', sans-serif; "
            + "-fx-font-size: 8.5px; "
            + "-fx-font-weight: bold; "
            + "-fx-text-fill: #7C6A5B;"
        );

        caja.getChildren().addAll(logo, eslogan);
        return caja;
    }

    private Button agregarBoton(VBox menu, String texto, String svgData, boolean inicialActivo, Runnable accion) {
        SVGPath icono = crearIconoSvg(svgData, 15, inicialActivo ? "#FFFFFF" : "#5A4B3F");

        Button boton = new Button(texto, icono);
        boton.setGraphicTextGap(11);
        boton.setAlignment(Pos.CENTER_LEFT);
        boton.setMaxWidth(Double.MAX_VALUE);

        aplicarEstiloBotonMenu(boton, icono, inicialActivo);

        if (inicialActivo) {
            botonActivo = boton;
            iconoActivo = icono;
        }

        boton.setOnAction(e -> {
            if (botonActivo != null && iconoActivo != null) {
                aplicarEstiloBotonMenu(botonActivo, iconoActivo, false);
            }
            botonActivo = boton;
            iconoActivo = icono;
            aplicarEstiloBotonMenu(boton, icono, true);

            if (lblSeccionActual != null) {
                lblSeccionActual.setText(texto);
            }
            accion.run();
        });

        menu.getChildren().add(boton);
        return boton;
    }

    private void aplicarEstiloBotonMenu(Button boton, SVGPath icono, boolean activo) {
        if (activo) {
            icono.setFill(Color.web("#FFFFFF"));
            boton.setStyle(
                "-fx-background-color: #B92620; "
                + "-fx-text-fill: #FFFFFF; "
                + "-fx-font-family: 'Segoe UI', sans-serif; "
                + "-fx-font-size: 13px; "
                + "-fx-font-weight: bold; "
                + "-fx-background-radius: 8; "
                + "-fx-padding: 8 12; "
                + "-fx-cursor: hand;"
            );
        } else {
            icono.setFill(Color.web("#5A4B3F"));
            boton.setStyle(
                "-fx-background-color: transparent; "
                + "-fx-text-fill: #2F251E; "
                + "-fx-font-family: 'Segoe UI', sans-serif; "
                + "-fx-font-size: 13px; "
                + "-fx-font-weight: normal; "
                + "-fx-background-radius: 8; "
                + "-fx-padding: 8 12; "
                + "-fx-cursor: hand;"
            );
        }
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

    private StackPane crearAvatarCircular(double diametro) {
        StackPane contenedor = new StackPane();
        contenedor.setPrefSize(diametro, diametro);
        contenedor.setMaxSize(diametro, diametro);
        contenedor.setStyle(
            "-fx-background-color: #D9CBB8; "
            + "-fx-background-radius: 50; "
            + "-fx-border-color: #C99B42; "
            + "-fx-border-width: 1.2; "
            + "-fx-border-radius: 50;"
        );

        SVGPath silueta = crearIconoSvg(SVG_MESEROS, diametro * 0.58, "#5A3A28");
        contenedor.getChildren().add(silueta);

        Circle clip = new Circle(diametro / 2.0, diametro / 2.0, diametro / 2.0);
        contenedor.setClip(clip);
        return contenedor;
    }

    // =====================================
    // ÁREA DE CONTENIDO Y BARRA SUPERIOR
    // =====================================

    private void construirContenido() {
        BorderPane contenido = new BorderPane();
        contenido.setStyle("-fx-background-color: #FAF6F0;");

        // Breadcrumb izquierdo
        Label lblRaiz = new Label("Panel de Administración");
        lblRaiz.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 13px; -fx-text-fill: #6E5849;");

        Label lblFlecha = new Label("  ›  ");
        lblFlecha.setStyle("-fx-font-size: 14px; -fx-text-fill: #C99B42; -fx-font-weight: bold;");

        lblSeccionActual = new Label("Inicio");
        lblSeccionActual.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #2B211A;");

        HBox miga = new HBox(lblRaiz, lblFlecha, lblSeccionActual);
        miga.setAlignment(Pos.CENTER_LEFT);

        Region espaciador = new Region();
        HBox.setHgrow(espaciador, Priority.ALWAYS);

        // Fecha actual formateada (ej: 11 de Diciembre, 2026)
        SVGPath icoCalendario = crearIconoSvg(SVG_RESERVAS, 14, "#6E5849");
        Label lblFecha = new Label(obtenerFechaFormateada());
        lblFecha.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 12.5px; -fx-text-fill: #4A3C31;");

        HBox cajaFecha = new HBox(7, icoCalendario, lblFecha);
        cajaFecha.setAlignment(Pos.CENTER);

        SVGPath icoCampana = crearIconoSvg(SVG_CAMPANA, 15, "#4A3C31");
        StackPane btnCampana = new StackPane(icoCampana);
        btnCampana.setPadding(new Insets(4, 6, 4, 6));

        StackPane avatarTop = crearAvatarCircular(28);

        HBox derechaHeader = new HBox(14, cajaFecha, btnCampana, avatarTop);
        derechaHeader.setAlignment(Pos.CENTER_RIGHT);

        HBox barraSuperior = new HBox(miga, espaciador, derechaHeader);
        barraSuperior.setAlignment(Pos.CENTER_LEFT);
        barraSuperior.setPadding(new Insets(12, 26, 10, 26));
        barraSuperior.setStyle(
            "-fx-background-color: #FAF6F0; "
            + "-fx-border-color: transparent transparent #EAE2D6 transparent; "
            + "-fx-border-width: 1;"
        );

        scrollContenido = new ScrollPane();
        scrollContenido.setFitToWidth(true);
        scrollContenido.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollContenido.setStyle("-fx-background: #FAF6F0; -fx-background-color: #FAF6F0;");

        contenido.setTop(barraSuperior);
        contenido.setCenter(scrollContenido);
        setCenter(contenido);
    }

    private String obtenerFechaFormateada() {
        LocalDate hoy = LocalDate.now();
        String mes = hoy.getMonth().getDisplayName(TextStyle.FULL, new Locale("es", "CO"));
        mes = mes.substring(0, 1).toUpperCase() + mes.substring(1);
        return hoy.getDayOfMonth() + " de " + mes + ", " + hoy.getYear();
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