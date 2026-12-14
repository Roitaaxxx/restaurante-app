package com.mycompany.restauranteapp.view.cliente;

import com.mycompany.restauranteapp.model.Menu;
import com.mycompany.restauranteapp.model.Categoria;
import com.mycompany.restauranteapp.model.Producto;
import com.mycompany.restauranteapp.model.DetallePedido;
import com.mycompany.restauranteapp.model.Cliente;
import com.mycompany.restauranteapp.model.Restaurante;
import com.mycompany.restauranteapp.model.ArchivoPersistencia;
import com.mycompany.restauranteapp.model.Direccion;
import com.mycompany.restauranteapp.model.Pedido;
import com.mycompany.restauranteapp.model.PedidoDomicilio;
import com.mycompany.restauranteapp.model.EstadoPedido;
import com.mycompany.restauranteapp.view.administrador.SelectorImagen;

import javafx.scene.control.ComboBox;
import javafx.util.StringConverter;
import javafx.scene.control.ButtonType;
import java.util.ArrayList;
import javafx.scene.control.TextField;
import javafx.geometry.Insets;
import javafx.geometry.Pos;

import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;


public class PanelClienteView extends BorderPane {

    private BorderPane areaContenido;

    private Button botonActivo;
    private Button botonMenu;
    private Button botonCarrito;
    private Cliente cliente;
    private Restaurante restaurante;
    private ArchivoPersistencia persistencia;
    private Runnable accionCerrarSesion;

    private Menu menu;
    private ArrayList<DetallePedido> carrito;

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

    private void construirVista() {

        getStyleClass().add("cliente-root");

        areaContenido = new BorderPane();

        setLeft(crearMenuLateral());
        setCenter(areaContenido);

        mostrarInicio();
    }

    // MENU LATERAL
    private VBox crearMenuLateral() {

        VBox menuLateral = new VBox(12);

        menuLateral.getStyleClass().add("cliente-sidebar");
        menuLateral.setPrefWidth(245);
        menuLateral.setMinWidth(245);
        menuLateral.setPadding(new Insets(28, 18, 25, 18));

        Label logo = new Label("ANTOJADOS");
        logo.getStyleClass().add("cliente-logo");

        Label eslogan = new Label("ALGO MÁS QUE UN ANTOJO");
        eslogan.getStyleClass().add("cliente-eslogan");

        VBox encabezado = new VBox(5, logo, eslogan);
        encabezado.setPadding(new Insets(0, 0, 25, 5));

        Label tituloMenu = new Label("MENÚ PRINCIPAL");
        tituloMenu.getStyleClass().add("cliente-titulo-menu");

        Button botonInicio = crearBotonMenu("⌂   Inicio");

        botonMenu = crearBotonMenu("▦   Menú");

        botonCarrito = crearBotonMenu("🛒   Mi carrito");

        Button botonPedidos = crearBotonMenu("▤   Mis pedidos");

        Button botonPerfil = crearBotonMenu("♙   Mi perfil");

        botonInicio.setOnAction(e ->
            mostrarSeccion(botonInicio, "Inicio")
        );

        botonMenu.setOnAction(e ->
            mostrarSeccion(botonMenu, "Menú")
        );

        botonCarrito.setOnAction(e ->
            mostrarSeccion(botonCarrito, "Mi carrito")
        );

        botonPedidos.setOnAction(e ->
            mostrarSeccion(botonPedidos, "Mis pedidos")
        );

        botonPerfil.setOnAction(e ->
            mostrarSeccion(botonPerfil, "Mi perfil")
        );

        Region espacio = new Region();
        VBox.setVgrow(espacio, Priority.ALWAYS);

        Button botonCerrar = new Button("↪   Cerrar sesión");
        botonCerrar.getStyleClass().add("cliente-boton-cerrar");
        botonCerrar.setMaxWidth(Double.MAX_VALUE);

        botonCerrar.setOnAction(e -> {
            if (accionCerrarSesion != null) {
                accionCerrarSesion.run();
            }
        });

        menuLateral.getChildren().addAll(
            encabezado,
            tituloMenu,
            botonInicio,
            botonMenu,
            botonCarrito,
            botonPedidos,
            botonPerfil,
            espacio,
            botonCerrar
        );

        seleccionarBoton(botonInicio);

        return menuLateral;
    }

    private Button crearBotonMenu(String texto) {

        Button boton = new Button(texto);

        boton.getStyleClass().add("cliente-menu-boton");
        boton.setMaxWidth(Double.MAX_VALUE);
        boton.setAlignment(Pos.CENTER_LEFT);

        return boton;
    }

    // NAVEGACION
    private void mostrarSeccion(Button boton, String seccion) {

        seleccionarBoton(boton);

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

        areaContenido.setTop(crearEncabezado());

        areaContenido.setCenter(
            new DireccionesView(
                cliente,
                restaurante,
                persistencia
            )
        );
    }
    
    private void seleccionarBoton(Button boton) {

        if (botonActivo != null) {
            botonActivo.getStyleClass().remove("cliente-menu-activo");
        }

        botonActivo = boton;

        if (!botonActivo.getStyleClass().contains("cliente-menu-activo")) {
            botonActivo.getStyleClass().add("cliente-menu-activo");
        }
    }

    // PANTALLA DE INICIO
    
    private void mostrarInicio() {

        VBox contenido = new VBox(22);
        contenido.getStyleClass().add("cliente-contenido");
        contenido.setPadding(new Insets(30));

        // ENCABEZADO DE LA SECCIÓN
        Label titulo = new Label("Inicio");
        titulo.getStyleClass().add("cliente-titulo-principal");

        Label descripcion = new Label(
            "¡Hola! Bienvenido a ANTOJADOS. Descubre nuestros productos y disfruta de algo delicioso."
        );
        descripcion.getStyleClass().add("cliente-descripcion");
        descripcion.setWrapText(true);

        // BANNER PRINCIPAL
        VBox banner = new VBox(12);
        banner.getStyleClass().add("cliente-banner");
        banner.setPadding(new Insets(28));

        Label tituloBanner = new Label(
            "¡Un antojo siempre es buena idea!"
        );
        tituloBanner.getStyleClass().add("cliente-titulo-banner");
        tituloBanner.setWrapText(true);

        Label textoBanner = new Label(
            "Explora nuestro menú y encuentra tu próximo favorito."
        );
        textoBanner.getStyleClass().add("cliente-texto-banner");
        textoBanner.setWrapText(true);

        Button botonExplorar = new Button("EXPLORAR MENÚ  →");
        botonExplorar.getStyleClass().add("cliente-boton-principal");

        botonExplorar.setOnAction(e ->
            mostrarSeccion(botonMenu, "Menú")
        );

        banner.getChildren().addAll(
            tituloBanner,
            textoBanner,
            botonExplorar
        );

        // CATEGORÍAS
        Label tituloCategorias = new Label("Explora nuestro menú");
        tituloCategorias.getStyleClass().add("cliente-subtitulo");

        FlowPane categorias = new FlowPane(15, 15);
        categorias.setPrefWrapLength(700);

        if (menu != null && !menu.consultarCategorias().isEmpty()) {

            for (Categoria cat : menu.consultarCategorias()) {

                categorias.getChildren().add(
                    crearTarjetaCategoriaReal(cat)
                );
            }

        } else {

            categorias.getChildren().addAll(
                crearTarjetaCategoria("🍔", "Hamburguesas"),
                crearTarjetaCategoria("🍕", "Pizzas"),
                crearTarjetaCategoria("🍟", "Acompañamientos"),
                crearTarjetaCategoria("🥤", "Bebidas")
            );
        }

        // ORGANIZAR CONTENIDO
        contenido.getChildren().addAll(
            titulo,
            descripcion,
            banner,
            tituloCategorias,
            categorias
        );

        ScrollPane desplazamiento = new ScrollPane(contenido);
        desplazamiento.setFitToWidth(true);
        desplazamiento.setHbarPolicy(
            ScrollPane.ScrollBarPolicy.NEVER
        );

        areaContenido.setTop(crearEncabezado());
        areaContenido.setCenter(desplazamiento);
    }

   private VBox crearTarjetaCategoriaReal(Categoria categoria) {

    VBox tarjeta = new VBox(12);

    tarjeta.getStyleClass().addAll(
        "cliente-tarjeta",
        "cliente-tarjeta-categoria"
    );

    tarjeta.setAlignment(Pos.CENTER);
    tarjeta.setPadding(new Insets(15));
    tarjeta.setPrefSize(205, 190);
    tarjeta.setMinSize(205, 190);
    tarjeta.setMaxSize(205, 190);

    // CONTENEDOR DE LA IMAGEN
    StackPane contenedorImagen = new StackPane();

    contenedorImagen.setPrefSize(175, 120);
    contenedorImagen.setMinSize(175, 120);
    contenedorImagen.setMaxSize(175, 120);

    Image img = SelectorImagen.cargarImagenCompatible(
        categoria.getRutaImagen()
    );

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

        Label emoji = new Label(
            obtenerEmojiTexto(categoria.getNombre())
        );

        emoji.getStyleClass().add("cliente-emoji");

        contenedorImagen.getChildren().add(emoji);
    }

    // NOMBRE DE LA CATEGORÍA
    Label texto = new Label(categoria.getNombre());

    texto.getStyleClass().add("cliente-nombre-categoria");
    texto.setWrapText(true);
    texto.setAlignment(Pos.CENTER);

    tarjeta.getChildren().addAll(
        contenedorImagen,
        texto
    );

    // ABRIR EL MENÚ AL SELECCIONAR LA TARJETA
    tarjeta.setOnMouseClicked(e ->
        mostrarSeccion(botonMenu, "Menú")
    );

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

    // PANTALLA DEL MENU
    private void mostrarMenu() {

        VBox contenido = new VBox(20);
        contenido.getStyleClass().add("cliente-contenido");
        contenido.setPadding(new Insets(30));

        Label titulo = new Label("Nuestro menú");
        titulo.getStyleClass().add("cliente-titulo-principal");

        Label descripcion = new Label(
            "Encuentra tu próximo antojo favorito."
        );
        descripcion.getStyleClass().add("cliente-descripcion");

        FlowPane categorias = new FlowPane(10, 10);

        FlowPane productos = new FlowPane(18, 18);

        Label tituloProductos = new Label("Todos nuestros productos");
        tituloProductos.getStyleClass().add("cliente-subtitulo");

        if (menu == null || menu.consultarCategorias().isEmpty()) {

            Label mensaje = new Label(
                "Por el momento no hay categorías disponibles."
            );

            contenido.getChildren().addAll(
                titulo,
                descripcion,
                mensaje
            );

        } else {

            Button todos = crearBotonCategoria("Todos");

            todos.setOnAction(e -> {
                tituloProductos.setText("Todos nuestros productos");
                mostrarTodosLosProductos(productos);
            });

            categorias.getChildren().add(todos);

            for (Categoria categoria : menu.consultarCategorias()) {

                Button botonCategoria =
                    crearBotonCategoria(categoria.getNombre());

                botonCategoria.setOnAction(e -> {

                    tituloProductos.setText(categoria.getNombre());

                    mostrarProductosCategoria(
                        categoria,
                        productos
                    );
                });

                categorias.getChildren().add(botonCategoria);
            }

            mostrarTodosLosProductos(productos);

            ScrollPane desplazamiento = new ScrollPane(productos);
            desplazamiento.setFitToWidth(true);
            desplazamiento.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER
            );

            VBox.setVgrow(desplazamiento, Priority.ALWAYS);

            contenido.getChildren().addAll(
                titulo,
                descripcion,
                categorias,
                tituloProductos,
                desplazamiento
            );
        }

        areaContenido.setTop(crearEncabezado());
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

                contenedor.getChildren().add(
                    crearTarjetaProducto(producto)
                );
            }
        }
    }

    private void mostrarProductosCategoria(
        Categoria categoria,
        FlowPane contenedor
    ) {

        contenedor.getChildren().clear();

        for (Producto producto : categoria.consultarProductosDisponibles()) {

            contenedor.getChildren().add(
                crearTarjetaProducto(producto)
            );
        }
    }

    // TARJETA DE PRODUCTO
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

        Label precio = new Label(
            "$" + String.format("%,.0f", producto.getPrecio())
        );
        precio.getStyleClass().add("cliente-precio-producto");

        Label disponibilidad = new Label(
            producto.isDisponible() ? "DISPONIBLE" : "AGOTADO"
        );

        if (producto.isDisponible()) {
            disponibilidad.getStyleClass().add(
                "cliente-disponible"
            );
        } else {
            disponibilidad.getStyleClass().add(
                "cliente-agotado"
            );
        }

        Button agregar = new Button("AGREGAR AL CARRITO");

        agregar.getStyleClass().add("cliente-boton-agregar");
        agregar.setMaxWidth(Double.MAX_VALUE);

        agregar.setDisable(!producto.isDisponible());

        agregar.setOnAction(e -> {

            agregarProductoAlCarrito(producto);

            actualizarContadorCarrito();

            mostrarMensaje(
                "Producto agregado",
                producto.getNombre() + " se agregó a tu carrito."
            );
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
    
    private void agregarProductoAlCarrito(Producto producto) {

        for (DetallePedido detalle : carrito) {

            if (detalle.getProducto().getId() == producto.getId()) {

                detalle.setCantidad(detalle.getCantidad() + 1);
                return;
            }
        }

        DetallePedido nuevoDetalle = new DetallePedido(
            producto,
            1,
            producto.getPrecio()
        );

        carrito.add(nuevoDetalle);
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

    // CARRITO
    
    private void mostrarCarrito() {

        VBox contenido = new VBox(20);
        contenido.getStyleClass().add("cliente-contenido");
        contenido.setPadding(new Insets(30));

        Label titulo = new Label("Mi carrito");
        titulo.getStyleClass().add("cliente-titulo-principal");

        Label descripcion = new Label(
            "Revisa tus productos antes de confirmar tu pedido."
        );
        descripcion.getStyleClass().add("cliente-descripcion");

        contenido.getChildren().addAll(titulo, descripcion);

        if (carrito.isEmpty()) {

            Label mensaje = new Label(
                "Tu carrito está vacío. ¡Agrega algo delicioso!"
            );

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

                Label nombre = new Label(
                    detalle.getProducto().getNombre()
                );
                nombre.getStyleClass().add("cliente-carrito-nombre");

                Label precio = new Label(
                    "$" + String.format(
                        "%,.0f",
                        detalle.calcularSubtotal()
                    )
                );
                precio.getStyleClass().add("cliente-carrito-precio");

                informacion.getChildren().addAll(nombre, precio);

                Region espacio = new Region();
                HBox.setHgrow(espacio, Priority.ALWAYS);

                Button disminuir = new Button("-");
                disminuir.getStyleClass().add("cliente-carrito-control");

                Label cantidad = new Label(
                    String.valueOf(detalle.getCantidad())
                );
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

                HBox cantidadControles = new HBox(
                    7,
                    disminuir,
                    cantidad,
                    aumentar
                );
                cantidadControles.setAlignment(Pos.CENTER);

                Button eliminar = new Button("ELIMINAR");
                eliminar.getStyleClass().add("cliente-carrito-eliminar");

                eliminar.setOnAction(e -> {

                    carrito.remove(detalle);

                    actualizarContadorCarrito();
                    mostrarCarrito();
                });

                controles.setAlignment(Pos.CENTER);
                controles.getChildren().addAll(
                    cantidadControles,
                    eliminar
                );

                fila.getChildren().addAll(
                    informacion,
                    espacio,
                    controles
                );

                listaProductos.getChildren().add(fila);

                total += detalle.calcularSubtotal();
            }

            VBox resumen = new VBox(15);
            resumen.getStyleClass().add("cliente-carrito-resumen");

            Label tituloResumen = new Label("Resumen del pedido");
            tituloResumen.getStyleClass().add("cliente-subtitulo");

            Label subtotal = new Label(
                "Subtotal: $" + String.format("%,.0f", total)
            );
            subtotal.getStyleClass().add("cliente-carrito-total");

            Label textoDireccion = new Label(
                "Dirección de entrega"
            );
            textoDireccion.getStyleClass().add("cliente-carrito-etiqueta");

            ComboBox<Direccion> comboDirecciones = new ComboBox<>();

            comboDirecciones.getItems().addAll(cliente.getDireccion());
            comboDirecciones.setPromptText("Selecciona una dirección");
            comboDirecciones.setMaxWidth(Double.MAX_VALUE);
            comboDirecciones.getStyleClass().add("cliente-carrito-direccion");

            comboDirecciones.setConverter(new StringConverter<Direccion>() {

                @Override
                public String toString(Direccion direccion) {

                    if (direccion == null) {
                        return "";
                    }

                    return direccion.getDescripcion() + " - "
                        + direccion.getLocalidad().getNombre();
                }

                @Override
                public Direccion fromString(String texto) {
                    return null;
                }
            });

            Button botonConfirmar = new Button("CONFIRMAR PEDIDO");
            botonConfirmar.getStyleClass().add("cliente-boton-principal");
            botonConfirmar.setMaxWidth(Double.MAX_VALUE);

            botonConfirmar.setOnAction(e -> {
                confirmarPedido(comboDirecciones.getValue());
            });

            resumen.getChildren().addAll(
                tituloResumen,
                subtotal,
                textoDireccion,
                comboDirecciones,
                botonConfirmar
            );

            contenido.getChildren().addAll(
                listaProductos,
                resumen
            );
        }

        ScrollPane desplazamiento = new ScrollPane(contenido);
        desplazamiento.setFitToWidth(true);
        desplazamiento.setHbarPolicy(
            ScrollPane.ScrollBarPolicy.NEVER
        );

        areaContenido.setTop(crearEncabezado());
        areaContenido.setCenter(desplazamiento);
    }


    // MIS PEDIDOS
    private void mostrarMisPedidos() {

        VBox contenido = new VBox(20);
        contenido.getStyleClass().add("cliente-contenido");
        contenido.setPadding(new Insets(30));

        Label titulo = new Label("Mis pedidos");
        titulo.getStyleClass().add("cliente-titulo-principal");

        Label descripcion = new Label(
            "Aquí puedes consultar tus pedidos y su información."
        );
        descripcion.getStyleClass().add("cliente-descripcion");

        VBox listaPedidos = new VBox(18);

        int cantidadPedidos = 0;

        for (Pedido pedido : restaurante.getPedidos()) {

            if (pedido instanceof PedidoDomicilio) {

                PedidoDomicilio pedidoDomicilio =
                    (PedidoDomicilio) pedido;

                if (pedidoDomicilio.getCliente().getId() == cliente.getId()) {

                    listaPedidos.getChildren().add(
                        crearTarjetaPedido(pedidoDomicilio)
                    );

                    cantidadPedidos++;
                }
            }
        }

        if (cantidadPedidos == 0) {

            Label mensaje = new Label(
                "Todavía no tienes pedidos registrados."
            );

            mensaje.getStyleClass().add("cliente-descripcion");

            contenido.getChildren().addAll(
                titulo,
                descripcion,
                mensaje
            );

        } else {

            Label cantidad = new Label(
                "Pedidos registrados: " + cantidadPedidos
            );

            contenido.getChildren().addAll(
                titulo,
                descripcion,
                cantidad,
                listaPedidos
            );
        }

        ScrollPane desplazamiento = new ScrollPane(contenido);
        desplazamiento.setFitToWidth(true);
        desplazamiento.setHbarPolicy(
            ScrollPane.ScrollBarPolicy.NEVER
        );

        areaContenido.setTop(crearEncabezado());
        areaContenido.setCenter(desplazamiento);
    }
    
    // PERFIL DEL CLIENTE
    
private void mostrarPerfil() {

    VBox contenido = new VBox(22);
    contenido.getStyleClass().add("cliente-contenido");
    contenido.setPadding(new Insets(30));

    // ENCABEZADO
    Label titulo = new Label("Mi perfil");
    titulo.getStyleClass().add("cliente-titulo-principal");

    Label descripcion = new Label(
        "Administra tu información personal y tus direcciones de entrega."
    );
    descripcion.getStyleClass().add("cliente-descripcion");
    descripcion.setWrapText(true);

    // TARJETA DE INFORMACIÓN PERSONAL
    VBox tarjetaPerfil = new VBox(16);
    tarjetaPerfil.getStyleClass().add("cliente-perfil-tarjeta");
    tarjetaPerfil.setPadding(new Insets(24));
    tarjetaPerfil.setMaxWidth(650);

    Label tituloDatos = new Label("Información personal");
    tituloDatos.getStyleClass().add("cliente-subtitulo");

    Label textoDatos = new Label(
        "Mantén tus datos actualizados para facilitar tus pedidos."
    );
    textoDatos.getStyleClass().add("cliente-perfil-texto");
    textoDatos.setWrapText(true);

    // NOMBRE
    Label textoNombre = new Label("Nombre completo");
    textoNombre.getStyleClass().add("cliente-perfil-etiqueta");

    TextField campoNombre = new TextField(cliente.getNombre());
    campoNombre.setPromptText("Escribe tu nombre completo");
    campoNombre.getStyleClass().add("cliente-perfil-campo");
    campoNombre.setMaxWidth(Double.MAX_VALUE);

    // TELÉFONO
    Label textoTelefono = new Label("Teléfono");
    textoTelefono.getStyleClass().add("cliente-perfil-etiqueta");

    TextField campoTelefono = new TextField(cliente.getTelefono());
    campoTelefono.setPromptText("Escribe tu número de teléfono");
    campoTelefono.getStyleClass().add("cliente-perfil-campo");
    campoTelefono.setMaxWidth(Double.MAX_VALUE);

    // BOTÓN GUARDAR
    Button botonGuardar = new Button("GUARDAR CAMBIOS");
    botonGuardar.getStyleClass().add("cliente-boton-principal");
    botonGuardar.setMaxWidth(220);

    botonGuardar.setOnAction(e -> {

        String nombre = campoNombre.getText().trim();
        String telefono = campoTelefono.getText().trim();

        if (nombre.isEmpty() || telefono.isEmpty()) {

            mostrarMensaje(
                "Datos incompletos",
                "Debes ingresar tu nombre y teléfono."
            );

            return;
        }

        cliente.actualizarDatos(nombre, telefono);

        persistencia.guardarDatos(restaurante);

        mostrarMensaje(
            "Perfil actualizado",
            "Tus datos se guardaron correctamente."
        );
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

    // TARJETA DE DIRECCIONES
    VBox tarjetaDirecciones = new VBox(13);
    tarjetaDirecciones.getStyleClass().add("cliente-perfil-tarjeta");
    tarjetaDirecciones.setPadding(new Insets(24));
    tarjetaDirecciones.setMaxWidth(650);

    Label tituloDirecciones = new Label("Mis direcciones");
    tituloDirecciones.getStyleClass().add("cliente-subtitulo");

    Label textoDirecciones = new Label(
        "Consulta, agrega o modifica las direcciones donde recibes tus pedidos."
    );
    textoDirecciones.getStyleClass().add("cliente-perfil-texto");
    textoDirecciones.setWrapText(true);

    Button botonDirecciones = new Button(
        "ADMINISTRAR MIS DIRECCIONES"
    );

    botonDirecciones.getStyleClass().add(
        "cliente-perfil-boton-secundario"
    );

    botonDirecciones.setMaxWidth(280);

    botonDirecciones.setOnAction(e -> mostrarDirecciones());

    tarjetaDirecciones.getChildren().addAll(
        tituloDirecciones,
        textoDirecciones,
        botonDirecciones
    );

    // ORGANIZAR PANTALLA
    contenido.getChildren().addAll(
        titulo,
        descripcion,
        tarjetaPerfil,
        tarjetaDirecciones
    );

    ScrollPane desplazamiento = new ScrollPane(contenido);
    desplazamiento.setFitToWidth(true);
    desplazamiento.setHbarPolicy(
        ScrollPane.ScrollBarPolicy.NEVER
    );

    areaContenido.setTop(crearEncabezado());
    areaContenido.setCenter(desplazamiento);
}



    private VBox crearTarjetaPedido(PedidoDomicilio pedido){
    VBox tarjeta = new VBox(12);
    tarjeta.getStyleClass().add("cliente-tarjeta-pedido");
    tarjeta.setPadding(new Insets(20));

    // INFORMACIÓN GENERAL
    Label codigo = new Label("PEDIDO #" + pedido.getCodigo());
    codigo.getStyleClass().add("cliente-subtitulo");

    Label fecha = new Label(
        "Fecha: " + pedido.getFecha()
    );

    Label estado = new Label(
        "Estado: " + pedido.getEstado()
    );

    Label facturacion = new Label(
        pedido.isFacturado()
        ? "Facturación: Facturado"
        : "Facturación: Pendiente"
    );

    // DIRECCIÓN DE ENTREGA
    String nombreLocalidad = "No especificada";

    if (pedido.getDireccion() != null
            && pedido.getDireccion().getLocalidad() != null) {
        nombreLocalidad = pedido.getDireccion().getLocalidad().getNombre();
    }

    String descripcionDireccion = "No especificada";

    if (pedido.getDireccion() != null) {
        descripcionDireccion = pedido.getDireccion().getDescripcion();
    }

    Label direccion = new Label(
        "Dirección: " + descripcionDireccion
        + " - " + nombreLocalidad
    );

    // PRODUCTOS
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

    // DESGLOSE DE VALORES
    double subtotal = pedido.calcularSubtotal();

    double descuento = pedido.calcularDescuento(
        restaurante.getGestionDescuentos()
    );

    double baseImponible = subtotal - descuento;

    double iva = baseImponible * pedido.getIMPUESTO_IVA();

    double domicilio = pedido.calcularCostoDomicilio();

    double total = pedido.calcularTotal(
        restaurante.getGestionDescuentos()
    );

    Label tituloResumen = new Label("Resumen del pedido:");
    tituloResumen.getStyleClass().add("cliente-subtitulo");

    Label valorSubtotal = new Label(
        "Subtotal: $" + String.format("%,.0f", subtotal)
    );

    Label valorDescuento = new Label(
        "Descuento: -$" + String.format("%,.0f", descuento)
    );

    Label valorIVA = new Label(
        "IVA (19%): $" + String.format("%,.0f", iva)
    );

    Label valorDomicilio = new Label(
        "Domicilio: $" + String.format("%,.0f", domicilio)
    );

    Label totalPedido = new Label(
        "TOTAL: $" + String.format("%,.0f", total)
    );
    totalPedido.getStyleClass().add("cliente-precio-producto");

    // ORGANIZAR TARJETA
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

        // Verificar que los productos sigan disponibles
        for (DetallePedido detalle : carrito) {

            if (!detalle.getProducto().isDisponible()) {
                mostrarMensaje(
                    "Producto no disponible",
                    detalle.getProducto().getNombre() + " ya no está disponible."
                );
                return;
            }
        }

        // Confirmar la operación
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);

        confirmacion.setTitle("Confirmar pedido");
        confirmacion.setHeaderText("¿Deseas confirmar tu pedido?");
        confirmacion.setContentText("Se enviará a la dirección seleccionada.");

        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        // Buscar el siguiente código disponible
        int codigo = 1;

        for (Pedido pedidoExistente : restaurante.getPedidos()) {

            if (pedidoExistente.getCodigo() >= codigo) {
                codigo = pedidoExistente.getCodigo() + 1;
            }
        }

        // Crear el pedido a domicilio
        PedidoDomicilio nuevoPedido = new PedidoDomicilio(
            codigo,
            EstadoPedido.ABIERTO,
            cliente,
            direccionSeleccionada
        );

        // Agregar los productos del carrito
        nuevoPedido.getDetalles().addAll(carrito);

        // Calcular el total
        double total = nuevoPedido.calcularTotal(
            restaurante.getGestionDescuentos()
        );

        // Registrar y guardar el pedido
        restaurante.agregarPedido(nuevoPedido);

        persistencia.guardarDatos(restaurante);

        // Vaciar el carrito
        carrito.clear();
        actualizarContadorCarrito();

        mostrarMensaje(
            "Pedido confirmado",
            "Tu pedido #" + codigo
            + " fue registrado correctamente.\n"
            + "Total: $" + String.format("%,.0f", total)
        );

        mostrarCarrito();
    }

    private void actualizarContadorCarrito() {

        int cantidadTotal = 0;

        for (DetallePedido detalle : carrito) {
            cantidadTotal += detalle.getCantidad();
        }

        botonCarrito.setText(
            "🛒   Mi carrito (" + cantidadTotal + ")"
        );
    }

    // ENCABEZADO
    private HBox crearEncabezado() {

        HBox encabezado = new HBox();

        encabezado.getStyleClass().add("cliente-encabezado");
        encabezado.setAlignment(Pos.CENTER_RIGHT);
        encabezado.setPadding(new Insets(18, 30, 18, 30));

        Label nombre = new Label("MI CUENTA");
        nombre.getStyleClass().add("cliente-nombre-usuario");

        encabezado.getChildren().add(nombre);

        return encabezado;
    }

    // PAGINAS TEMPORALES
    private void mostrarPagina(String titulo, String descripcion) {

        VBox contenido = new VBox(15);

        contenido.getStyleClass().add("cliente-contenido");
        contenido.setPadding(new Insets(35));

        Label encabezado = new Label(titulo);
        encabezado.getStyleClass().add("cliente-titulo-principal");

        Label texto = new Label(descripcion);
        texto.getStyleClass().add("cliente-descripcion");
        texto.setWrapText(true);

        contenido.getChildren().addAll(encabezado, texto);

        areaContenido.setTop(crearEncabezado());
        areaContenido.setCenter(contenido);
    }

    private void mostrarMensaje(String titulo, String mensaje) {

        Alert alerta = new Alert(Alert.AlertType.INFORMATION);

        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);

        alerta.showAndWait();
    }
}