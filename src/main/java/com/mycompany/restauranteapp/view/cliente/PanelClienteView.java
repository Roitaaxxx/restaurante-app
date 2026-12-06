
package com.mycompany.restauranteapp.view.cliente;

import com.mycompany.restauranteapp.model.Menu;
import com.mycompany.restauranteapp.model.Categoria;
import com.mycompany.restauranteapp.model.Producto;

import java.util.ArrayList;

import javafx.geometry.Insets;
import javafx.geometry.Pos;

import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;

import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class PanelClienteView extends BorderPane {

    private BorderPane areaContenido;

    private Button botonActivo;
    private Button botonMenu;
    private Button botonCarrito;

    private Runnable accionCerrarSesion;

    private Menu menu;
    private ArrayList<Producto> carrito;

    public PanelClienteView() {
        this(null, null);
    }

    public PanelClienteView(Runnable accionCerrarSesion) {
        this(null, accionCerrarSesion);
    }

    public PanelClienteView(Menu menu, Runnable accionCerrarSesion) {
        this.menu = menu;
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
                mostrarPagina(
                    "Mis pedidos",
                    "Aquí podrás consultar tus pedidos y sus estados."
                );
                break;

            case "Mi perfil":
                mostrarPagina(
                    "Mi perfil",
                    "Aquí podrás consultar y actualizar tu información."
                );
                break;
        }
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

        Label bienvenida = new Label("¡HOLA! BIENVENIDO A ANTOJADOS");
        bienvenida.getStyleClass().add("cliente-bienvenida");

        Label titulo = new Label("¿Qué se te antoja hoy?");
        titulo.getStyleClass().add("cliente-titulo-principal");

        Label descripcion = new Label(
            "Descubre nuestros productos y disfruta de algo delicioso."
        );
        descripcion.getStyleClass().add("cliente-descripcion");

        VBox banner = new VBox(10);
        banner.getStyleClass().add("cliente-banner");
        banner.setPadding(new Insets(25));

        Label tituloBanner = new Label(
            "¡Un antojo siempre es buena idea!"
        );
        tituloBanner.getStyleClass().add("cliente-titulo-banner");

        Label textoBanner = new Label(
            "Explora nuestro menú y encuentra tu próximo favorito."
        );
        textoBanner.getStyleClass().add("cliente-texto-banner");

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

        Label tituloCategorias = new Label("EXPLORA NUESTRO MENÚ");
        tituloCategorias.getStyleClass().add("cliente-subtitulo");

        HBox categorias = new HBox(15);

        categorias.getChildren().addAll(
            crearTarjetaCategoria("🍔", "Hamburguesas"),
            crearTarjetaCategoria("🍕", "Pizzas"),
            crearTarjetaCategoria("🍟", "Acompañamientos"),
            crearTarjetaCategoria("🥤", "Bebidas")
        );

        contenido.getChildren().addAll(
            bienvenida,
            titulo,
            descripcion,
            banner,
            tituloCategorias,
            categorias
        );

        areaContenido.setTop(crearEncabezado());
        areaContenido.setCenter(contenido);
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

            for (Producto producto : categoria.consultarProductos()) {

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

        for (Producto producto : categoria.consultarProductos()) {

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

        Label imagen = new Label(obtenerEmoji(producto));
        imagen.getStyleClass().add("cliente-imagen-producto");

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

            carrito.add(producto);

            actualizarContadorCarrito();

            mostrarMensaje(
                "Producto agregado",
                producto.getNombre() + " se agregó a tu carrito."
            );
        });

        tarjeta.getChildren().addAll(
            imagen,
            nombre,
            descripcion,
            precio,
            disponibilidad,
            agregar
        );

        return tarjeta;
    }

    private String obtenerEmoji(Producto producto) {

        String nombre = producto.getNombre().toLowerCase();

        if (nombre.contains("hamburguesa")) return "🍔";
        if (nombre.contains("pizza")) return "🍕";
        if (nombre.contains("papa")) return "🍟";
        if (nombre.contains("nugget")) return "🍗";
        if (nombre.contains("gaseosa")) return "🥤";
        if (nombre.contains("limonada")) return "🍋";

        return "🍽️";
    }

    // CARRITO
    private void mostrarCarrito() {

        VBox contenido = new VBox(18);
        contenido.getStyleClass().add("cliente-contenido");
        contenido.setPadding(new Insets(30));

        Label titulo = new Label("Mi carrito");
        titulo.getStyleClass().add("cliente-titulo-principal");

        if (carrito.isEmpty()) {

            Label mensaje = new Label(
                "Tu carrito está vacío. ¡Agrega algo delicioso!"
            );

            mensaje.getStyleClass().add("cliente-descripcion");

            contenido.getChildren().addAll(titulo, mensaje);

        } else {

            double total = 0;

            for (Producto producto : carrito) {

                HBox fila = new HBox(15);
                fila.setAlignment(Pos.CENTER_LEFT);

                Label nombre = new Label(producto.getNombre());

                Label precio = new Label(
                    "$" + String.format("%,.0f", producto.getPrecio())
                );

                Region espacio = new Region();
                HBox.setHgrow(espacio, Priority.ALWAYS);

                Button eliminar = new Button("Eliminar");

                eliminar.setOnAction(e -> {
                    carrito.remove(producto);
                    actualizarContadorCarrito();
                    mostrarCarrito();
                });

                fila.getChildren().addAll(
                    nombre,
                    espacio,
                    precio,
                    eliminar
                );

                contenido.getChildren().add(fila);

                total += producto.getPrecio();
            }

            Label totalLabel = new Label(
                "Total: $" + String.format("%,.0f", total)
            );

            totalLabel.getStyleClass().add("cliente-precio-producto");

            contenido.getChildren().add(totalLabel);
        }

        areaContenido.setTop(crearEncabezado());
        areaContenido.setCenter(contenido);
    }

    private void actualizarContadorCarrito() {

        botonCarrito.setText(
            "🛒   Mi carrito (" + carrito.size() + ")"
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
