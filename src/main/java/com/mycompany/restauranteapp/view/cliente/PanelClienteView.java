package com.mycompany.restauranteapp.view.cliente;

import com.mycompany.restauranteapp.model.ArchivoPersistencia;
import com.mycompany.restauranteapp.model.Categoria;
import com.mycompany.restauranteapp.model.Cliente;
import com.mycompany.restauranteapp.model.DetallePedido;
import com.mycompany.restauranteapp.model.Direccion;
import com.mycompany.restauranteapp.model.EstadoPedido;
import com.mycompany.restauranteapp.model.Menu;
import com.mycompany.restauranteapp.model.Pedido;
import com.mycompany.restauranteapp.model.PedidoDomicilio;
import com.mycompany.restauranteapp.model.Producto;
import com.mycompany.restauranteapp.model.Restaurante;
import com.mycompany.restauranteapp.view.administrador.SelectorImagen;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Locale;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import javafx.util.StringConverter;

/**
 * Interfaz principal de autogestión para los clientes registrados de Antojados.
 *
 * <p>Intención: Proveer una experiencia visualmente homologada con los módulos de
 * Administración y Mesero para explorar el catálogo por categorías, administrar un
 * carrito temporal en memoria, formalizar pedidos a domicilio con direcciones
 * asociadas a localidades, consultar historial y actualizar datos del perfil.</p>
 */
public class PanelClienteView extends BorderPane {

    private BorderPane areaContenido;

    private Button botonActivo;
    private SVGPath iconoActivo;
    private Label lblSeccionActual;

    private Button botonMenu;
    private SVGPath icoMenu;
    private Button botonCarrito;

    private Cliente cliente;
    private Restaurante restaurante;
    private ArchivoPersistencia persistencia;
    private Runnable accionCerrarSesion;

    private Menu menu;

    /**
     * Colección temporal de ítems seleccionados durante la sesión del cliente.
     * Solo se convierte en un PedidoDomicilio persistido cuando el usuario confirma
     * explícitamente la orden con una dirección válida.
     */
    private ArrayList<DetallePedido> carrito;

    // Rutas vectoriales SVG para mantener nitidez independiente de la resolución de pantalla
    private static final String SVG_INICIO = "M3 9.5L12 3l9 6.5V20a1 1 0 0 1-1 1h-5v-6H9v6H4a1 1 0 0 1-1-1V9.5z";
    private static final String SVG_MENU = "M4 6h16v2H4V6zm0 5h16v2H4v-2zm0 5h16v2H4v-2z";
    private static final String SVG_CARRITO = "M7 18c-1.1 0-1.99.9-1.99 2S5.9 22 7 22s2-.9 2-2-.9-2-2-2zM1 2v2h2l3.6 7.59-1.35 2.45c-.16.28-.25.61-.25.96 0 1.1.9 2 2 2h12v-2H7.42c-.14 0-.25-.11-.25-.25l.03-.12.9-1.63h7.45c.75 0 1.41-.41 1.75-1.03l3.58-6.49A1.003 1.003 0 0 0 20 4H5.21l-.94-2H1zm16 16c-1.1 0-1.99.9-1.99 2s.89 2 1.99 2 2-.9 2-2-.9-2-2-2z";
    private static final String SVG_PEDIDOS = "M14 2H6c-1.1 0-2 .9-2 2v16c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2V8l-6-6zm2 16H8v-2h8v2zm0-4H8v-2h8v2zm-3-5V3.5L18.5 9H13z";
    private static final String SVG_PERFIL = "M12 12c2.7 0 4.8-2.1 4.8-4.8S14.7 2.4 12 2.4 7.2 4.5 7.2 7.2 9.3 12 12 12zm0 2.4c-3.2 0-9.6 1.6-9.6 4.8v2.4h19.2v-2.4c0-3.2-6.4-4.8-9.6-4.8z";
    private static final String SVG_SALIR = "M10 17l5-5-5-5v3H3v4h7v3zm9-14H12v2h7v14h-7v2h7c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2z";
    private static final String SVG_CALENDARIO = "M19 4h-1V2h-2v2H8V2H6v2H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V6c0-1.1-.9-2-2-2zm0 16H5V10h14v10zm0-12H5V6h14v2z";

    public PanelClienteView() {
        this(null, null, null, null, null);
    }

    public PanelClienteView(Runnable accionCerrarSesion) {
        this(null, null, null, null, accionCerrarSesion);
    }

    public PanelClienteView(
            Menu menu,
            Cliente cliente,
            Restaurante restaurante,
            ArchivoPersistencia persistencia,
            Runnable accionCerrarSesion) {

        this.menu = menu;
        this.cliente = cliente;
        this.restaurante = restaurante;
        this.persistencia = persistencia;
        this.accionCerrarSesion = accionCerrarSesion;

        this.carrito = new ArrayList<>();

        construirVista();
    }

    /**
     * Se conservan ambas clases CSS ("cliente-root" y "admin-root") para heredar
     * la estructura del sidebar unificado sin perder los estilos propios de tarjetas del cliente.
     */
    private void construirVista() {
        getStyleClass().addAll("cliente-root", "admin-root");

        areaContenido = new BorderPane();
        areaContenido.getStyleClass().add("cliente-contenido");

        setLeft(crearMenuLateral());
        setCenter(areaContenido);

        mostrarInicio();
    }

    /**
     * Construye el menú lateral izquierdo con identidad de marca, navegación activa,
     * perfil del cliente autenticado y guardado preventivo al cerrar sesión.
     */
    private VBox crearMenuLateral() {
        VBox menuLateral = new VBox(4);
        menuLateral.setPadding(new Insets(18, 14, 16, 14));
        menuLateral.setPrefWidth(225);
        menuLateral.setMinWidth(225);
        menuLateral.setMaxWidth(225);
        menuLateral.getStyleClass().add("admin-sidebar");

        VBox marca = crearEncabezadoMarca();
        marca.setPadding(new Insets(4, 0, 14, 0));

        Region separadorTop = new Region();
        separadorTop.setPrefHeight(1);
        separadorTop.setStyle("-fx-background-color: #E6DDD0;");
        VBox.setMargin(separadorTop, new Insets(0, 4, 10, 4));

        menuLateral.getChildren().addAll(marca, separadorTop);

        SVGPath icoInicio = crearIconoSvg(SVG_INICIO, 15, "#FFFFFF");
        Button botonInicio = crearBotonMenu("Inicio", icoInicio, true);

        icoMenu = crearIconoSvg(SVG_MENU, 15, "#5A4B3F");
        botonMenu = crearBotonMenu("Menú", icoMenu, false);

        SVGPath icoCarrito = crearIconoSvg(SVG_CARRITO, 15, "#5A4B3F");
        botonCarrito = crearBotonMenu("Mi carrito", icoCarrito, false);

        SVGPath icoPedidos = crearIconoSvg(SVG_PEDIDOS, 15, "#5A4B3F");
        Button botonPedidos = crearBotonMenu("Mis pedidos", icoPedidos, false);

        SVGPath icoPerfil = crearIconoSvg(SVG_PERFIL, 15, "#5A4B3F");
        Button botonPerfil = crearBotonMenu("Mi perfil", icoPerfil, false);

        botonInicio.setOnAction(e -> mostrarSeccion(botonInicio, icoInicio, "Inicio"));
        botonMenu.setOnAction(e -> mostrarSeccion(botonMenu, icoMenu, "Menú"));
        botonCarrito.setOnAction(e -> mostrarSeccion(botonCarrito, icoCarrito, "Mi carrito"));
        botonPedidos.setOnAction(e -> mostrarSeccion(botonPedidos, icoPedidos, "Mis pedidos"));
        botonPerfil.setOnAction(e -> mostrarSeccion(botonPerfil, icoPerfil, "Mi perfil"));

        Region espacio = new Region();
        VBox.setVgrow(espacio, Priority.ALWAYS);

        Region separadorBottom = new Region();
        separadorBottom.setPrefHeight(1);
        separadorBottom.setStyle("-fx-background-color: #E6DDD0;");
        VBox.setMargin(separadorBottom, new Insets(8, 2, 10, 2));

        HBox perfilSidebar = new HBox(10);
        perfilSidebar.setAlignment(Pos.CENTER_LEFT);
        perfilSidebar.setPadding(new Insets(2, 6, 8, 6));

        StackPane avatarSidebar = crearAvatarCircular(28);
        String nombreCliente = (cliente != null && cliente.getNombre() != null && !cliente.getNombre().isEmpty())
                ? cliente.getNombre()
                : "Cliente";
        Label lblUsuario = new Label(nombreCliente);
        lblUsuario.getStyleClass().add("cliente-nombre-usuario");
        perfilSidebar.getChildren().addAll(avatarSidebar, lblUsuario);

        SVGPath iconoSalir = crearIconoSvg(SVG_SALIR, 14, "#2B1E19");
        Button botonCerrar = new Button("Cerrar sesión", iconoSalir);
        botonCerrar.setGraphicTextGap(8);
        botonCerrar.getStyleClass().add("admin-boton-cerrar");
        botonCerrar.setMaxWidth(Double.MAX_VALUE);

        // Garantiza la persistencia en disco antes de regresar a la portada
        botonCerrar.setOnAction(e -> {
            if (persistencia != null && restaurante != null) {
                persistencia.guardarDatos(restaurante);
            }
            if (accionCerrarSesion != null) {
                accionCerrarSesion.run();
            }
        });

        menuLateral.getChildren().addAll(
            botonInicio,
            botonMenu,
            botonCarrito,
            botonPedidos,
            botonPerfil,
            espacio,
            separadorBottom,
            perfilSidebar,
            botonCerrar
        );

        return menuLateral;
    }

    private VBox crearEncabezadoMarca() {
        VBox caja = new VBox(3);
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
        logo.getStyleClass().add("admin-logo");
        logo.setStyle("-fx-font-family: 'Ragick', 'Segoe UI'; -fx-font-size: 27px; -fx-font-weight: bold; -fx-text-fill: #651A19;");

        Label eslogan = new Label("ALGO MÁS QUE UN ANTOJO");
        eslogan.getStyleClass().add("admin-eslogan");
        eslogan.setStyle("-fx-font-family: 'Segoe UI', 'System'; -fx-font-size: 9px; -fx-font-weight: bold; -fx-text-fill: #6E5849;");

        caja.getChildren().addAll(logo, eslogan);
        return caja;
    }

    private Button crearBotonMenu(String texto, SVGPath icono, boolean inicialActivo) {
        Button boton = new Button(texto, icono);
        boton.setGraphicTextGap(11);
        boton.setMaxWidth(Double.MAX_VALUE);
        boton.setAlignment(Pos.CENTER_LEFT);

        aplicarEstiloBotonMenu(boton, icono, inicialActivo);

        if (inicialActivo) {
            botonActivo = boton;
            iconoActivo = icono;
        }

        return boton;
    }

    private void aplicarEstiloBotonMenu(Button boton, SVGPath icono, boolean activo) {
        boton.getStyleClass().removeAll("admin-menu-boton", "admin-menu-activo");
        if (activo) {
            icono.setFill(Color.web("#FFFFFF"));
            boton.getStyleClass().add("admin-menu-activo");
        } else {
            icono.setFill(Color.web("#5A4B3F"));
            boton.getStyleClass().add("admin-menu-boton");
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

        SVGPath silueta = crearIconoSvg(SVG_PERFIL, diametro * 0.58, "#5A3A28");
        contenedor.getChildren().add(silueta);

        Circle clip = new Circle(diametro / 2.0, diametro / 2.0, diametro / 2.0);
        contenedor.setClip(clip);
        return contenedor;
    }

    private void mostrarSeccion(Button boton, SVGPath icono, String seccion) {
        seleccionarBoton(boton, icono, seccion);

        switch (seccion) {
            case "Inicio":
                mostrarInicio();
                break;
            case "Menú":
                mostrarMenu();
                break;
            case "Mi carrito":
                mostrarCarrito();
                break;
            case "Mis pedidos":
                mostrarMisPedidos();
                break;
            case "Mi perfil":
                mostrarPerfil();
                break;
        }
    }

    private void mostrarDirecciones() {
        areaContenido.setTop(crearEncabezado("Mis direcciones"));
        areaContenido.setCenter(new DireccionesView(cliente, restaurante, persistencia));
    }

    private void seleccionarBoton(Button boton, SVGPath icono, String tituloSeccion) {
        if (botonActivo != null && iconoActivo != null) {
            aplicarEstiloBotonMenu(botonActivo, iconoActivo, false);
        }
        botonActivo = boton;
        iconoActivo = icono;
        aplicarEstiloBotonMenu(boton, icono, true);

        if (lblSeccionActual != null) {
            lblSeccionActual.setText(tituloSeccion);
        }
    }

    /**
     * Renderiza la vista inicial del cliente con saludo personalizado, banner promocional
     * con mosaico fotográfico de productos reales y accesos directos por categoría.
     */
    private void mostrarInicio() {
        VBox contenido = new VBox(22);
        contenido.getStyleClass().add("cliente-contenido");
        contenido.setPadding(new Insets(24, 30, 30, 30));

        Label titulo = new Label("Inicio");
        titulo.getStyleClass().add("cliente-titulo-principal");

        String saludo = (cliente != null && cliente.getNombre() != null && !cliente.getNombre().isEmpty())
                ? "¡Hola, " + cliente.getNombre() + "! Bienvenido a ANTOJADOS. Descubre nuestros productos y disfruta de algo delicioso."
                : "¡Hola! Bienvenido a ANTOJADOS. Descubre nuestros productos y disfruta de algo delicioso.";

        Label descripcion = new Label(saludo);
        descripcion.getStyleClass().add("cliente-descripcion");
        descripcion.setWrapText(true);

        StackPane banner = new StackPane();
        banner.setPrefHeight(165);
        banner.setMaxHeight(165);
        banner.setStyle(
            "-fx-background-color: linear-gradient(to right, #3C1612, #651A19); "
            + "-fx-background-radius: 14; "
            + "-fx-effect: dropshadow(gaussian, rgba(35, 20, 10, 0.14), 10, 0, 0, 3);"
        );

        Rectangle clipBanner = new Rectangle();
        clipBanner.widthProperty().bind(banner.widthProperty());
        clipBanner.heightProperty().bind(banner.heightProperty());
        clipBanner.setArcWidth(28);
        clipBanner.setArcHeight(28);
        banner.setClip(clipBanner);

        if (menu != null && menu.consultarCategorias() != null) {
            HBox mosaico = new HBox(0);
            mosaico.setAlignment(Pos.CENTER);
            int agregadas = 0;

            for (Categoria cat : menu.consultarCategorias()) {
                if (cat.consultarProductosDisponibles() == null) continue;
                for (Producto prod : cat.consultarProductosDisponibles()) {
                    Image imgProd = SelectorImagen.cargarImagenCompatible(prod.getRutaImagen());
                    if (imgProd != null) {
                        ImageView iv = new ImageView(imgProd);
                        iv.setFitHeight(165);
                        iv.setPreserveRatio(false);
                        iv.fitWidthProperty().bind(banner.widthProperty().divide(4));
                        mosaico.getChildren().add(iv);
                        agregadas++;
                        if (agregadas == 4) break;
                    }
                }
                if (agregadas == 4) break;
            }
            if (agregadas > 0) {
                banner.getChildren().add(mosaico);
            }
        }

        // Velo degradado que garantiza contraste alto para las tipografías claras
        Region velo = new Region();
        velo.setStyle(
            "-fx-background-color: linear-gradient(to right, rgba(30, 12, 9, 0.90) 0%, rgba(58, 20, 16, 0.76) 55%, rgba(30, 12, 9, 0.58) 100%);"
        );

        HBox contenidoBanner = new HBox(16);
        contenidoBanner.setAlignment(Pos.CENTER_LEFT);
        contenidoBanner.setPadding(new Insets(20, 26, 20, 26));

        VBox textosBanner = new VBox(6);
        textosBanner.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(textosBanner, Priority.ALWAYS);

        Label chipAntojo = new Label("SABOR ARTESANAL A DOMICILIO");
        chipAntojo.setStyle(
            "-fx-background-color: rgba(201, 155, 66, 0.25); "
            + "-fx-text-fill: #F3D28B; "
            + "-fx-font-size: 10px; "
            + "-fx-font-weight: bold; "
            + "-fx-padding: 3 9; "
            + "-fx-background-radius: 5;"
        );

        Label tituloBanner = new Label("¡Un antojo siempre es buena idea!");
        tituloBanner.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #FFFFFF;");
        tituloBanner.setWrapText(true);

        Label textoBanner = new Label("Explora nuestro menú, arma tu pedido en segundos y recíbelo caliente en tu puerta.");
        textoBanner.setStyle("-fx-font-size: 13px; -fx-text-fill: #EADBC8;");
        textoBanner.setWrapText(true);

        textosBanner.getChildren().addAll(chipAntojo, tituloBanner, textoBanner);

        HBox accionesBanner = new HBox(10);
        accionesBanner.setAlignment(Pos.CENTER_RIGHT);

        Button botonExplorar = new Button("EXPLORAR MENÚ  →");
        botonExplorar.setStyle(
            "-fx-background-color: #B92620; "
            + "-fx-text-fill: #FFFFFF; "
            + "-fx-font-size: 12.5px; "
            + "-fx-font-weight: bold; "
            + "-fx-padding: 10 18; "
            + "-fx-background-radius: 8; "
            + "-fx-cursor: hand;"
        );
        botonExplorar.setOnAction(e -> mostrarSeccion(botonMenu, icoMenu, "Menú"));

        Button botonIrCarrito = new Button("Ver Carrito");
        botonIrCarrito.setStyle(
            "-fx-background-color: rgba(255, 255, 255, 0.16); "
            + "-fx-text-fill: #FFFFFF; "
            + "-fx-border-color: rgba(255, 255, 255, 0.45); "
            + "-fx-border-radius: 8; "
            + "-fx-background-radius: 8; "
            + "-fx-font-size: 12.5px; "
            + "-fx-font-weight: bold; "
            + "-fx-padding: 9 15; "
            + "-fx-cursor: hand;"
        );
        botonIrCarrito.setOnAction(e -> mostrarCarrito());

        accionesBanner.getChildren().addAll(botonExplorar, botonIrCarrito);
        contenidoBanner.getChildren().addAll(textosBanner, accionesBanner);

        banner.getChildren().addAll(velo, contenidoBanner);

        Label tituloCategorias = new Label("Explora nuestro menú");
        tituloCategorias.getStyleClass().add("cliente-subtitulo");

        FlowPane categorias = new FlowPane(15, 15);
        categorias.setPrefWrapLength(700);

        if (menu != null && !menu.consultarCategorias().isEmpty()) {
            for (Categoria cat : menu.consultarCategorias()) {
                categorias.getChildren().add(crearTarjetaCategoriaReal(cat));
            }
        } else {
            categorias.getChildren().addAll(
                crearTarjetaCategoria("🍔", "Hamburguesas"),
                crearTarjetaCategoria("🍕", "Pizzas"),
                crearTarjetaCategoria("🍟", "Acompañamientos"),
                crearTarjetaCategoria("🥤", "Bebidas")
            );
        }

        contenido.getChildren().addAll(
            titulo,
            descripcion,
            banner,
            tituloCategorias,
            categorias
        );

        ScrollPane desplazamiento = new ScrollPane(contenido);
        desplazamiento.setFitToWidth(true);
        desplazamiento.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        desplazamiento.setStyle("-fx-background: #FAF6F0; -fx-background-color: #FAF6F0;");

        areaContenido.setTop(crearEncabezado("Inicio"));
        areaContenido.setCenter(desplazamiento);
    }

    private VBox crearTarjetaCategoriaReal(Categoria categoria) {
        VBox tarjeta = new VBox(12);
        tarjeta.getStyleClass().addAll("cliente-tarjeta", "cliente-tarjeta-categoria");
        tarjeta.setAlignment(Pos.CENTER);
        tarjeta.setPadding(new Insets(15));
        tarjeta.setPrefSize(205, 190);
        tarjeta.setMinSize(205, 190);
        tarjeta.setMaxSize(205, 190);

        StackPane contenedorImagen = new StackPane();
        contenedorImagen.setPrefSize(175, 120);
        contenedorImagen.setMinSize(175, 120);
        contenedorImagen.setMaxSize(175, 120);

        Image img = SelectorImagen.cargarImagenCompatible(categoria.getRutaImagen());

        if (img != null) {
            ImageView visor = new ImageView(img);
            visor.setFitWidth(175);
            visor.setFitHeight(120);
            visor.setPreserveRatio(true);
            visor.setSmooth(true);

            Rectangle recorte = new Rectangle(175, 120);
            recorte.setArcWidth(16);
            recorte.setArcHeight(16);
            visor.setClip(recorte);

            contenedorImagen.getChildren().add(visor);
        } else {
            Label emoji = new Label(obtenerEmojiTexto(categoria.getNombre()));
            emoji.getStyleClass().add("cliente-emoji");
            contenedorImagen.getChildren().add(emoji);
        }

        Label texto = new Label(categoria.getNombre());
        texto.getStyleClass().add("cliente-nombre-categoria");
        texto.setWrapText(true);
        texto.setAlignment(Pos.CENTER);

        tarjeta.getChildren().addAll(contenedorImagen, texto);
        tarjeta.setOnMouseClicked(e -> mostrarSeccion(botonMenu, icoMenu, "Menú"));

        return tarjeta;
    }

    private VBox crearTarjetaCategoria(String emoji, String nombre) {
        VBox tarjeta = new VBox(10);
        tarjeta.getStyleClass().add("cliente-tarjeta");
        tarjeta.setAlignment(Pos.CENTER);
        tarjeta.setPadding(new Insets(20));
        tarjeta.setPrefWidth(180);

        Label imagen = new Label(emoji);
        imagen.getStyleClass().add("cliente-emoji");

        Label texto = new Label(nombre);
        texto.getStyleClass().add("cliente-nombre-categoria");

        tarjeta.getChildren().addAll(imagen, texto);
        return tarjeta;
    }

    /**
     * Despliega el catálogo interactivo con botones dinámicos de filtrado por categoría
     * y tarjetas de producto conectadas al carrito de compras.
     */
    private void mostrarMenu() {
        VBox contenido = new VBox(20);
        contenido.getStyleClass().add("cliente-contenido");
        contenido.setPadding(new Insets(24, 30, 30, 30));

        Label titulo = new Label("Nuestro menú");
        titulo.getStyleClass().add("cliente-titulo-principal");

        Label descripcion = new Label("Encuentra tu próximo antojo favorito.");
        descripcion.getStyleClass().add("cliente-descripcion");

        FlowPane categorias = new FlowPane(10, 10);
        FlowPane productos = new FlowPane(18, 18);

        Label tituloProductos = new Label("Todos nuestros productos");
        tituloProductos.getStyleClass().add("cliente-subtitulo");

        if (menu == null || menu.consultarCategorias().isEmpty()) {
            Label mensaje = new Label("Por el momento no hay categorías disponibles.");
            contenido.getChildren().addAll(titulo, descripcion, mensaje);
        } else {
            Button todos = crearBotonCategoria("Todos");
            todos.setOnAction(e -> {
                tituloProductos.setText("Todos nuestros productos");
                mostrarTodosLosProductos(productos);
            });
            categorias.getChildren().add(todos);

            for (Categoria categoria : menu.consultarCategorias()) {
                Button botonCategoria = crearBotonCategoria(categoria.getNombre());
                botonCategoria.setOnAction(e -> {
                    tituloProductos.setText(categoria.getNombre());
                    mostrarProductosCategoria(categoria, productos);
                });
                categorias.getChildren().add(botonCategoria);
            }

            mostrarTodosLosProductos(productos);

            ScrollPane desplazamiento = new ScrollPane(productos);
            desplazamiento.setFitToWidth(true);
            desplazamiento.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
            desplazamiento.setStyle("-fx-background: #FAF6F0; -fx-background-color: #FAF6F0;");
            VBox.setVgrow(desplazamiento, Priority.ALWAYS);

            contenido.getChildren().addAll(
                titulo,
                descripcion,
                categorias,
                tituloProductos,
                desplazamiento
            );
        }

        areaContenido.setTop(crearEncabezado("Menú"));
        areaContenido.setCenter(contenido);
    }

    private Button crearBotonCategoria(String nombre) {
        Button boton = new Button(nombre);
        boton.getStyleClass().add("cliente-boton-categoria");
        return boton;
    }

    private void mostrarTodosLosProductos(FlowPane contenedor) {
        contenedor.getChildren().clear();
        for (Categoria categoria : menu.consultarCategorias()) {
            for (Producto producto : categoria.consultarProductosDisponibles()) {
                contenedor.getChildren().add(crearTarjetaProducto(producto));
            }
        }
    }

    private void mostrarProductosCategoria(Categoria categoria, FlowPane contenedor) {
        contenedor.getChildren().clear();
        for (Producto producto : categoria.consultarProductosDisponibles()) {
            contenedor.getChildren().add(crearTarjetaProducto(producto));
        }
    }

    private VBox crearTarjetaProducto(Producto producto) {
        VBox tarjeta = new VBox(10);
        tarjeta.getStyleClass().add("cliente-tarjeta-producto");
        tarjeta.setPadding(new Insets(15));
        tarjeta.setPrefWidth(245);

        StackPane contenedorFoto = new StackPane();
        contenedorFoto.setPrefHeight(135);
        contenedorFoto.setAlignment(Pos.CENTER);

        Image imgProducto = SelectorImagen.cargarImagenCompatible(producto.getRutaImagen());
        if (imgProducto != null) {
            ImageView visor = new ImageView(imgProducto);
            visor.setFitWidth(215);
            visor.setFitHeight(135);
            visor.setPreserveRatio(false);

            Rectangle recorte = new Rectangle(215, 135);
            recorte.setArcWidth(14);
            recorte.setArcHeight(14);
            visor.setClip(recorte);

            contenedorFoto.getChildren().add(visor);
        } else {
            Label imagen = new Label(obtenerEmoji(producto));
            imagen.getStyleClass().add("cliente-imagen-producto");
            contenedorFoto.getChildren().add(imagen);
        }

        Label nombre = new Label(producto.getNombre());
        nombre.getStyleClass().add("cliente-nombre-producto");

        Label descripcion = new Label(producto.getDescripcion());
        descripcion.getStyleClass().add("cliente-descripcion-producto");
        descripcion.setWrapText(true);

        Label precio = new Label("$" + String.format("%,.0f", producto.getPrecio()));
        precio.getStyleClass().add("cliente-precio-producto");

        Label disponibilidad = new Label(producto.isDisponible() ? "DISPONIBLE" : "AGOTADO");
        if (producto.isDisponible()) {
            disponibilidad.getStyleClass().add("cliente-disponible");
        } else {
            disponibilidad.getStyleClass().add("cliente-agotado");
        }

        Button agregar = new Button("AGREGAR AL CARRITO");
        agregar.getStyleClass().add("cliente-boton-agregar");
        agregar.setMaxWidth(Double.MAX_VALUE);
        agregar.setDisable(!producto.isDisponible());

        agregar.setOnAction(e -> {
            agregarProductoAlCarrito(producto);
            actualizarContadorCarrito();
            mostrarMensaje("Producto agregado", producto.getNombre() + " se agregó a tu carrito.");
        });

        tarjeta.getChildren().addAll(
            contenedorFoto,
            nombre,
            descripcion,
            precio,
            disponibilidad,
            agregar
        );

        return tarjeta;
    }

    /**
     * Agrega un producto al carrito agrupando cantidades si el identificador ya existe,
     * evitando líneas duplicadas para el mismo artículo.
     */
    private void agregarProductoAlCarrito(Producto producto) {
        for (DetallePedido detalle : carrito) {
            if (detalle.getProducto().getId() == producto.getId()) {
                detalle.setCantidad(detalle.getCantidad() + 1);
                return;
            }
        }
        carrito.add(new DetallePedido(producto, 1, producto.getPrecio()));
    }

    private String obtenerEmoji(Producto producto) {
        return obtenerEmojiTexto(producto.getNombre());
    }

    private String obtenerEmojiTexto(String texto) {
        String nombre = texto == null ? "" : texto.toLowerCase();
        if (nombre.contains("hamburguesa")) return "🍔";
        if (nombre.contains("pizza")) return "🍕";
        if (nombre.contains("perro")) return "🌭";
        if (nombre.contains("papa") || nombre.contains("entrada")) return "🍟";
        if (nombre.contains("nugget") || nombre.contains("pollo")) return "🍗";
        if (nombre.contains("gaseosa") || nombre.contains("bebida")) return "🥤";
        if (nombre.contains("limonada")) return "🍋";
        if (nombre.contains("malteada")) return "🍨";
        return "🍽️";
    }

    /**
     * Renderiza el carrito activo con controles de incremento/decremento de unidades
     * y selector de direcciones asociadas al cliente para calcular el domicilio.
     */
    private void mostrarCarrito() {
        VBox contenido = new VBox(20);
        contenido.getStyleClass().add("cliente-contenido");
        contenido.setPadding(new Insets(24, 30, 30, 30));

        Label titulo = new Label("Mi carrito");
        titulo.getStyleClass().add("cliente-titulo-principal");

        Label descripcion = new Label("Revisa tus productos antes de confirmar tu pedido.");
        descripcion.getStyleClass().add("cliente-descripcion");

        contenido.getChildren().addAll(titulo, descripcion);

        if (carrito.isEmpty()) {
            Label mensaje = new Label("Tu carrito está vacío. ¡Agrega algo delicioso!");
            mensaje.getStyleClass().add("cliente-carrito-vacio");
            contenido.getChildren().add(mensaje);
        } else {
            VBox listaProductos = new VBox(12);
            listaProductos.getStyleClass().add("cliente-carrito-lista");

            double total = 0;

            for (DetallePedido detalle : carrito) {
                HBox fila = new HBox(15);
                fila.getStyleClass().add("cliente-carrito-producto");
                fila.setAlignment(Pos.CENTER_LEFT);

                VBox informacion = new VBox(7);
                Label nombre = new Label(detalle.getProducto().getNombre());
                nombre.getStyleClass().add("cliente-carrito-nombre");

                Label precio = new Label("$" + String.format("%,.0f", detalle.calcularSubtotal()));
                precio.getStyleClass().add("cliente-carrito-precio");

                informacion.getChildren().addAll(nombre, precio);

                Region espacio = new Region();
                HBox.setHgrow(espacio, Priority.ALWAYS);

                Button disminuir = new Button("-");
                disminuir.getStyleClass().add("cliente-carrito-control");

                Label cantidad = new Label(String.valueOf(detalle.getCantidad()));
                cantidad.getStyleClass().add("cliente-carrito-cantidad");

                Button aumentar = new Button("+");
                aumentar.getStyleClass().add("cliente-carrito-control");

                disminuir.setOnAction(e -> {
                    if (detalle.getCantidad() > 1) {
                        detalle.setCantidad(detalle.getCantidad() - 1);
                    } else {
                        carrito.remove(detalle);
                    }
                    actualizarContadorCarrito();
                    mostrarCarrito();
                });

                aumentar.setOnAction(e -> {
                    detalle.setCantidad(detalle.getCantidad() + 1);
                    actualizarContadorCarrito();
                    mostrarCarrito();
                });

                VBox controles = new VBox(7);
                HBox cantidadControles = new HBox(7, disminuir, cantidad, aumentar);
                cantidadControles.setAlignment(Pos.CENTER);

                Button eliminar = new Button("ELIMINAR");
                eliminar.getStyleClass().add("cliente-carrito-eliminar");
                eliminar.setOnAction(e -> {
                    carrito.remove(detalle);
                    actualizarContadorCarrito();
                    mostrarCarrito();
                });

                controles.setAlignment(Pos.CENTER);
                controles.getChildren().addAll(cantidadControles, eliminar);

                fila.getChildren().addAll(informacion, espacio, controles);
                listaProductos.getChildren().add(fila);
                total += detalle.calcularSubtotal();
            }

            VBox resumen = new VBox(15);
            resumen.getStyleClass().add("cliente-carrito-resumen");

            Label tituloResumen = new Label("Resumen del pedido");
            tituloResumen.getStyleClass().add("cliente-subtitulo");

            Label subtotal = new Label("Subtotal: $" + String.format("%,.0f", total));
            subtotal.getStyleClass().add("cliente-carrito-total");

            Label textoDireccion = new Label("Dirección de entrega");
            textoDireccion.getStyleClass().add("cliente-carrito-etiqueta");

            ComboBox<Direccion> comboDirecciones = new ComboBox<>();
            comboDirecciones.getItems().addAll(cliente.getDireccion());
            comboDirecciones.setPromptText("Selecciona una dirección");
            comboDirecciones.setMaxWidth(Double.MAX_VALUE);
            comboDirecciones.getStyleClass().add("cliente-carrito-direccion");

            comboDirecciones.setConverter(new StringConverter<Direccion>() {
                @Override
                public String toString(Direccion direccion) {
                    if (direccion == null) return "";
                    return direccion.getDescripcion() + " - " + direccion.getLocalidad().getNombre();
                }

                @Override
                public Direccion fromString(String texto) {
                    return null;
                }
            });

            Button botonConfirmar = new Button("CONFIRMAR PEDIDO");
            botonConfirmar.getStyleClass().add("cliente-boton-principal");
            botonConfirmar.setMaxWidth(Double.MAX_VALUE);
            botonConfirmar.setOnAction(e -> confirmarPedido(comboDirecciones.getValue()));

            resumen.getChildren().addAll(
                tituloResumen,
                subtotal,
                textoDireccion,
                comboDirecciones,
                botonConfirmar
            );

            contenido.getChildren().addAll(listaProductos, resumen);
        }

        ScrollPane desplazamiento = new ScrollPane(contenido);
        desplazamiento.setFitToWidth(true);
        desplazamiento.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        desplazamiento.setStyle("-fx-background: #FAF6F0; -fx-background-color: #FAF6F0;");

        areaContenido.setTop(crearEncabezado("Mi carrito"));
        areaContenido.setCenter(desplazamiento);
    }

    /**
     * Filtra los pedidos registrados en Restaurante aplicando instanceof PedidoDomicilio
     * para mostrar únicamente las órdenes pertenecientes al cliente autenticado.
     */
    private void mostrarMisPedidos() {
        VBox contenido = new VBox(20);
        contenido.getStyleClass().add("cliente-contenido");
        contenido.setPadding(new Insets(24, 30, 30, 30));

        Label titulo = new Label("Mis pedidos");
        titulo.getStyleClass().add("cliente-titulo-principal");

        Label descripcion = new Label("Aquí puedes consultar tus pedidos y su información.");
        descripcion.getStyleClass().add("cliente-descripcion");

        VBox listaPedidos = new VBox(18);
        int cantidadPedidos = 0;

        for (Pedido pedido : restaurante.getPedidos()) {
            if (pedido instanceof PedidoDomicilio) {
                PedidoDomicilio pedidoDomicilio = (PedidoDomicilio) pedido;
                if (pedidoDomicilio.getCliente().getId() == cliente.getId()) {
                    listaPedidos.getChildren().add(crearTarjetaPedido(pedidoDomicilio));
                    cantidadPedidos++;
                }
            }
        }

        if (cantidadPedidos == 0) {
            Label mensaje = new Label("Todavía no tienes pedidos registrados.");
            mensaje.getStyleClass().add("cliente-descripcion");
            contenido.getChildren().addAll(titulo, descripcion, mensaje);
        } else {
            Label cantidad = new Label("Pedidos registrados: " + cantidadPedidos);
            contenido.getChildren().addAll(titulo, descripcion, cantidad, listaPedidos);
        }

        ScrollPane desplazamiento = new ScrollPane(contenido);
        desplazamiento.setFitToWidth(true);
        desplazamiento.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        desplazamiento.setStyle("-fx-background: #FAF6F0; -fx-background-color: #FAF6F0;");

        areaContenido.setTop(crearEncabezado("Mis pedidos"));
        areaContenido.setCenter(desplazamiento);
    }

    private void mostrarPerfil() {
        VBox contenido = new VBox(22);
        contenido.getStyleClass().add("cliente-contenido");
        contenido.setPadding(new Insets(24, 30, 30, 30));

        Label titulo = new Label("Mi perfil");
        titulo.getStyleClass().add("cliente-titulo-principal");

        Label descripcion = new Label("Administra tu información personal y tus direcciones de entrega.");
        descripcion.getStyleClass().add("cliente-descripcion");
        descripcion.setWrapText(true);

        VBox tarjetaPerfil = new VBox(16);
        tarjetaPerfil.getStyleClass().add("cliente-perfil-tarjeta");
        tarjetaPerfil.setPadding(new Insets(24));
        tarjetaPerfil.setMaxWidth(650);

        Label tituloDatos = new Label("Información personal");
        tituloDatos.getStyleClass().add("cliente-subtitulo");

        Label textoDatos = new Label("Mantén tus datos actualizados para facilitar tus pedidos.");
        textoDatos.getStyleClass().add("cliente-perfil-texto");
        textoDatos.setWrapText(true);

        Label textoNombre = new Label("Nombre completo");
        textoNombre.getStyleClass().add("cliente-perfil-etiqueta");

        TextField campoNombre = new TextField(cliente.getNombre());
        campoNombre.setPromptText("Escribe tu nombre completo");
        campoNombre.getStyleClass().add("cliente-perfil-campo");
        campoNombre.setMaxWidth(Double.MAX_VALUE);

        Label textoTelefono = new Label("Teléfono");
        textoTelefono.getStyleClass().add("cliente-perfil-etiqueta");

        TextField campoTelefono = new TextField(cliente.getTelefono());
        campoTelefono.setPromptText("Escribe tu número de teléfono");
        campoTelefono.getStyleClass().add("cliente-perfil-campo");
        campoTelefono.setMaxWidth(Double.MAX_VALUE);

        Button botonGuardar = new Button("GUARDAR CAMBIOS");
        botonGuardar.getStyleClass().add("cliente-boton-principal");
        botonGuardar.setMaxWidth(220);

        botonGuardar.setOnAction(e -> {
            String nombre = campoNombre.getText().trim();
            String telefono = campoTelefono.getText().trim();

            if (nombre.isEmpty() || telefono.isEmpty()) {
                mostrarMensaje("Datos incompletos", "Debes ingresar tu nombre y teléfono.");
                return;
            }

            cliente.actualizarDatos(nombre, telefono);
            persistencia.guardarDatos(restaurante);
            mostrarMensaje("Perfil actualizado", "Tus datos se guardaron correctamente.");
        });

        tarjetaPerfil.getChildren().addAll(
            tituloDatos,
            textoDatos,
            textoNombre,
            campoNombre,
            textoTelefono,
            campoTelefono,
            botonGuardar
        );

        VBox tarjetaDirecciones = new VBox(13);
        tarjetaDirecciones.getStyleClass().add("cliente-perfil-tarjeta");
        tarjetaDirecciones.setPadding(new Insets(24));
        tarjetaDirecciones.setMaxWidth(650);

        Label tituloDirecciones = new Label("Mis direcciones");
        tituloDirecciones.getStyleClass().add("cliente-subtitulo");

        Label textoDirecciones = new Label("Consulta, agrega o modifica las direcciones donde recibes tus pedidos.");
        textoDirecciones.getStyleClass().add("cliente-perfil-texto");
        textoDirecciones.setWrapText(true);

        Button botonDirecciones = new Button("ADMINISTRAR MIS DIRECCIONES");
        botonDirecciones.getStyleClass().add("cliente-perfil-boton-secundario");
        botonDirecciones.setMaxWidth(280);
        botonDirecciones.setOnAction(e -> mostrarDirecciones());

        tarjetaDirecciones.getChildren().addAll(
            tituloDirecciones,
            textoDirecciones,
            botonDirecciones
        );

        contenido.getChildren().addAll(
            titulo,
            descripcion,
            tarjetaPerfil,
            tarjetaDirecciones
        );

        ScrollPane desplazamiento = new ScrollPane(contenido);
        desplazamiento.setFitToWidth(true);
        desplazamiento.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        desplazamiento.setStyle("-fx-background: #FAF6F0; -fx-background-color: #FAF6F0;");

        areaContenido.setTop(crearEncabezado("Mi perfil"));
        areaContenido.setCenter(desplazamiento);
    }

    /**
     * Construye el desglose financiero de un PedidoDomicilio delegando el cálculo
     * polimórfico de descuentos, IVA (19%), recargo por localidad y total a la entidad del modelo.
     */
    private VBox crearTarjetaPedido(PedidoDomicilio pedido) {
        VBox tarjeta = new VBox(12);
        tarjeta.getStyleClass().add("cliente-tarjeta-pedido");
        tarjeta.setPadding(new Insets(20));

        Label codigo = new Label("PEDIDO #" + pedido.getCodigo());
        codigo.getStyleClass().add("cliente-subtitulo");

        Label fecha = new Label("Fecha: " + pedido.getFecha());
        Label estado = new Label("Estado: " + pedido.getEstado());
        Label facturacion = new Label(pedido.isFacturado() ? "Facturación: Facturado" : "Facturación: Pendiente");

        String nombreLocalidad = (pedido.getDireccion() != null && pedido.getDireccion().getLocalidad() != null)
                ? pedido.getDireccion().getLocalidad().getNombre()
                : "No especificada";

        String descripcionDireccion = (pedido.getDireccion() != null)
                ? pedido.getDireccion().getDescripcion()
                : "No especificada";

        Label direccion = new Label("Dirección: " + descripcionDireccion + " - " + nombreLocalidad);

        Label tituloProductos = new Label("Productos:");
        VBox listaProductos = new VBox(7);

        for (DetallePedido detalle : pedido.getDetalles()) {
            Label producto = new Label(
                detalle.getCantidad()
                + " x "
                + detalle.getProducto().getNombre()
                + " - $"
                + String.format("%,.0f", detalle.calcularSubtotal())
            );
            listaProductos.getChildren().add(producto);
        }

        double subtotal = pedido.calcularSubtotal();
        double descuento = pedido.calcularDescuento(restaurante.getGestionDescuentos());
        double baseImponible = subtotal - descuento;
        double iva = baseImponible * pedido.getIMPUESTO_IVA();
        double domicilio = pedido.calcularCostoDomicilio();
        double total = pedido.calcularTotal(restaurante.getGestionDescuentos());

        Label tituloResumen = new Label("Resumen del pedido:");
        tituloResumen.getStyleClass().add("cliente-subtitulo");

        Label valorSubtotal = new Label("Subtotal: $" + String.format("%,.0f", subtotal));
        Label valorDescuento = new Label("Descuento: -$" + String.format("%,.0f", descuento));
        Label valorIVA = new Label("IVA (19%): $" + String.format("%,.0f", iva));
        Label valorDomicilio = new Label("Domicilio: $" + String.format("%,.0f", domicilio));

        Label totalPedido = new Label("TOTAL: $" + String.format("%,.0f", total));
        totalPedido.getStyleClass().add("cliente-precio-producto");

        tarjeta.getChildren().addAll(
            codigo,
            fecha,
            estado,
            facturacion,
            direccion,
            tituloProductos,
            listaProductos,
            tituloResumen,
            valorSubtotal,
            valorDescuento,
            valorIVA,
            valorDomicilio,
            totalPedido
        );

        return tarjeta;
    }

    /**
     * Valida las reglas de negocio antes de registrar un PedidoDomicilio:
     * existencia de ítems, selección de dirección con localidad válida y disponibilidad
     * vigente de cada producto, generando un consecutivo único y persistiendo en disco.
     */
    private void confirmarPedido(Direccion direccionSeleccionada) {
        if (carrito.isEmpty()) {
            mostrarMensaje("Carrito vacío", "Agrega productos antes de confirmar.");
            return;
        }

        if (direccionSeleccionada == null) {
            mostrarMensaje("Dirección requerida", "Selecciona una dirección de entrega.");
            return;
        }

        if (direccionSeleccionada.getLocalidad() == null) {
            mostrarMensaje("Dirección inválida", "La dirección no tiene una localidad asignada.");
            return;
        }

        for (DetallePedido detalle : carrito) {
            if (!detalle.getProducto().isDisponible()) {
                mostrarMensaje("Producto no disponible", detalle.getProducto().getNombre() + " ya no está disponible.");
                return;
            }
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar pedido");
        confirmacion.setHeaderText("¿Deseas confirmar tu pedido?");
        confirmacion.setContentText("Se enviará a la dirección seleccionada.");

        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        // Calcula el siguiente código secuencial evitando colisiones con pedidos en salón o domicilio
        int codigo = 1;
        for (Pedido pedidoExistente : restaurante.getPedidos()) {
            if (pedidoExistente.getCodigo() >= codigo) {
                codigo = pedidoExistente.getCodigo() + 1;
            }
        }

        PedidoDomicilio nuevoPedido = new PedidoDomicilio(
            codigo,
            EstadoPedido.ABIERTO,
            cliente,
            direccionSeleccionada
        );

        nuevoPedido.getDetalles().addAll(carrito);

        double total = nuevoPedido.calcularTotal(restaurante.getGestionDescuentos());

        restaurante.agregarPedido(nuevoPedido);
        persistencia.guardarDatos(restaurante);

        carrito.clear();
        actualizarContadorCarrito();

        mostrarMensaje(
            "Pedido confirmado",
            "Tu pedido #" + codigo + " fue registrado correctamente.\nTotal: $" + String.format("%,.0f", total)
        );

        mostrarCarrito();
    }

    private void actualizarContadorCarrito() {
        int cantidadTotal = 0;
        for (DetallePedido detalle : carrito) {
            cantidadTotal += detalle.getCantidad();
        }
        botonCarrito.setText("Mi carrito (" + cantidadTotal + ")");
    }

    private HBox crearEncabezado(String seccion) {
        Label lblRaiz = new Label("Panel de Cliente");
        lblRaiz.getStyleClass().add("admin-descripcion");

        Label lblFlecha = new Label("  ›  ");
        lblFlecha.setStyle("-fx-font-size: 14px; -fx-text-fill: #C99B42; -fx-font-weight: bold;");

        lblSeccionActual = new Label(seccion);
        lblSeccionActual.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #2B211A;");

        HBox miga = new HBox(lblRaiz, lblFlecha, lblSeccionActual);
        miga.setAlignment(Pos.CENTER_LEFT);

        Region espaciador = new Region();
        HBox.setHgrow(espaciador, Priority.ALWAYS);

        SVGPath icoCalendario = crearIconoSvg(SVG_CALENDARIO, 14, "#6E5849");
        Label lblFecha = new Label(obtenerFechaFormateada());
        lblFecha.setStyle("-fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: #4A3C31;");

        HBox cajaFecha = new HBox(7, icoCalendario, lblFecha);
        cajaFecha.setAlignment(Pos.CENTER);

        HBox derechaHeader = new HBox(14, cajaFecha, crearAvatarCircular(28));
        derechaHeader.setAlignment(Pos.CENTER_RIGHT);

        HBox encabezado = new HBox(miga, espaciador, derechaHeader);
        encabezado.getStyleClass().add("admin-encabezado");
        encabezado.setAlignment(Pos.CENTER_LEFT);
        encabezado.setPadding(new Insets(12, 26, 10, 26));

        return encabezado;
    }

    private String obtenerFechaFormateada() {
        LocalDate hoy = LocalDate.now();
        String mes = hoy.getMonth().getDisplayName(TextStyle.FULL, new Locale("es", "CO"));
        mes = mes.substring(0, 1).toUpperCase() + mes.substring(1);
        return hoy.getDayOfMonth() + " de " + mes + ", " + hoy.getYear();
    }

    private void mostrarMensaje(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}