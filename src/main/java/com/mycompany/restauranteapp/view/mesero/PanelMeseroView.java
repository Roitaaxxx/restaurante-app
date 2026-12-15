package com.mycompany.restauranteapp.view.mesero;

import com.mycompany.restauranteapp.model.ArchivoPersistencia;
import com.mycompany.restauranteapp.model.Mesa;
import com.mycompany.restauranteapp.model.PedidoMesa;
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

/**
 * Contenedor principal de navegación para el rol de Mesero ({@code BorderPane}).
 *
 * <p>Intención: Orquestar los 5 submódulos operativos del servicio en salón
 * ({@code InicioMeseroView}, {@code MesasMeseroView}, {@code CrearPedidoView},
 * {@code CuentaView} e {@code HistorialMeseroView}) mediante una barra lateral fija con
 * iconos SVG, encabezado con miga de pan dinámica y persistencia automática al cerrar sesión.</p>
 */
public class PanelMeseroView extends BorderPane {

    private final Restaurante restaurante;
    private final ArchivoPersistencia persistencia;
    private final Runnable accionCerrarSesion;

    private ScrollPane scrollContenido;
    private Button botonActivo;
    private SVGPath iconoActivo;
    private Label lblSeccionActual;

    private Button btnMenuInicio;
    private Button btnMenuMesas;
    private Button btnMenuPedido;
    private Button btnMenuCuentas;
    private Button btnMenuHistorial;

    private SVGPath icoMenuInicio;
    private SVGPath icoMenuMesas;
    private SVGPath icoMenuPedido;
    private SVGPath icoMenuCuentas;
    private SVGPath icoMenuHistorial;

    private static final String SVG_INICIO = "M3 9.5L12 3l9 6.5V20a1 1 0 0 1-1 1h-5v-6H9v6H4a1 1 0 0 1-1-1V9.5z";
    private static final String SVG_MESAS = "M3 11h18v2H3v-2zm2 2h2v7H5v-7zm12 0h2v7h-2v-7zM4 7h4v3H4V7zm12 0h4v3h-4V7z";
    private static final String SVG_PEDIDO = "M19 3H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2zm-2 10h-4v4h-2v-4H7v-2h4V7h2v4h4v2z";
    private static final String SVG_CUENTAS = "M14 2H6c-1.1 0-2 .9-2 2v16c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2V8l-6-6zm2 16H8v-2h8v2zm0-4H8v-2h8v2zm-3-5V3.5L18.5 9H13z";
    private static final String SVG_HISTORIAL = "M13 3a9 9 0 0 0-9 9H1l3.89 3.89.07.14L9 12H6c0-3.87 3.13-7 7-7s7 3.13 7 7-3.13 7-7 7c-1.93 0-3.68-.79-4.94-2.06l-1.42 1.42A8.954 8.954 0 0 0 13 21a9 9 0 0 0 0-18zm-1 5v5l4.28 2.54.72-1.21-3.5-2.08V8H12z";
    private static final String SVG_USUARIO = "M12 12c2.7 0 4.8-2.1 4.8-4.8S14.7 2.4 12 2.4 7.2 4.5 7.2 7.2 9.3 12 12 12zm0 2.4c-3.2 0-9.6 1.6-9.6 4.8v2.4h19.2v-2.4c0-3.2-6.4-4.8-9.6-4.8z";
    private static final String SVG_SALIR = "M10 17l5-5-5-5v3H3v4h7v3zm9-14H12v2h7v14h-7v2h7c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2z";
    private static final String SVG_CALENDARIO = "M19 4h-1V2h-2v2H8V2H6v2H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V6c0-1.1-.9-2-2-2zm0 16H5V10h14v10zm0-12H5V6h14v2z";

    public PanelMeseroView(Restaurante restaurante, ArchivoPersistencia persistencia, Runnable accionCerrarSesion) {
        this.persistencia = (persistencia != null)
                ? persistencia
                : new ArchivoPersistencia(ArchivoPersistencia.RUTA_POR_DEFECTO);

        if (restaurante != null) {
            this.restaurante = restaurante;
        } else if (this.persistencia.existeArchivo()) {
            this.restaurante = this.persistencia.cargarDatos();
        } else {
            this.restaurante = new Restaurante("Antojados", "/com/mycompany/restauranteapp/images/logo-antojados.png");
        }

        this.accionCerrarSesion = accionCerrarSesion;
        getStyleClass().add("admin-root");

        construirMenuLateral();
        construirContenido();
        mostrarInicio();
    }

    public PanelMeseroView(Restaurante restaurante, ArchivoPersistencia persistencia) {
        this(restaurante, persistencia, null);
    }

    public PanelMeseroView() {
        this(null, null, null);
    }

    private void construirMenuLateral() {
        VBox menu = new VBox(4);
        menu.setPadding(new Insets(18, 14, 16, 14));
        menu.setPrefWidth(225);
        menu.setMinWidth(225);
        menu.setMaxWidth(225);
        menu.getStyleClass().add("admin-sidebar");

        VBox marca = crearEncabezadoMarca();
        marca.setPadding(new Insets(4, 0, 14, 0));

        Region separadorTop = new Region();
        separadorTop.setPrefHeight(1);
        separadorTop.setStyle("-fx-background-color: #E6DDD0;");
        VBox.setMargin(separadorTop, new Insets(0, 4, 10, 4));

        menu.getChildren().addAll(marca, separadorTop);

        icoMenuInicio = crearIconoSvg(SVG_INICIO, 15, "#FFFFFF");
        btnMenuInicio = crearBotonMenu(menu, "Inicio", icoMenuInicio, true, this::mostrarInicio);

        icoMenuMesas = crearIconoSvg(SVG_MESAS, 15, "#5A4B3F");
        btnMenuMesas = crearBotonMenu(menu, "Mis mesas", icoMenuMesas, false, this::mostrarMesas);

        icoMenuPedido = crearIconoSvg(SVG_PEDIDO, 15, "#5A4B3F");
        btnMenuPedido = crearBotonMenu(menu, "Pedido por mesa", icoMenuPedido, false, () -> abrirPedidoParaMesa(null));

        icoMenuCuentas = crearIconoSvg(SVG_CUENTAS, 15, "#5A4B3F");
        btnMenuCuentas = crearBotonMenu(menu, "Cuentas y factura", icoMenuCuentas, false, () -> abrirCuentaParaPedido(null));

        icoMenuHistorial = crearIconoSvg(SVG_HISTORIAL, 15, "#5A4B3F");
        btnMenuHistorial = crearBotonMenu(menu, "Historial", icoMenuHistorial, false, this::mostrarHistorial);

        Region espaciador = new Region();
        VBox.setVgrow(espaciador, Priority.ALWAYS);

        Region separadorBottom = new Region();
        separadorBottom.setPrefHeight(1);
        separadorBottom.setStyle("-fx-background-color: #E6DDD0;");
        VBox.setMargin(separadorBottom, new Insets(8, 2, 10, 2));

        HBox perfilMesero = new HBox(10);
        perfilMesero.setAlignment(Pos.CENTER_LEFT);
        perfilMesero.setPadding(new Insets(2, 6, 8, 6));

        StackPane avatarSidebar = crearAvatarCircular(28);
        Label lblMesero = new Label("Mesero(a)");
        lblMesero.getStyleClass().add("cliente-nombre-usuario");
        perfilMesero.getChildren().addAll(avatarSidebar, lblMesero);

        SVGPath iconoSalir = crearIconoSvg(SVG_SALIR, 14, "#2B1E19");
        Button cerrarSesion = new Button("Cerrar sesión", iconoSalir);
        cerrarSesion.setGraphicTextGap(8);
        cerrarSesion.setMaxWidth(Double.MAX_VALUE);
        cerrarSesion.getStyleClass().add("admin-boton-cerrar");
        cerrarSesion.setOnAction(e -> {
            if (this.persistencia != null && this.restaurante != null) {
                this.persistencia.guardarDatos(this.restaurante);
            }
            if (this.accionCerrarSesion != null) {
                this.accionCerrarSesion.run();
            }
        });

        menu.getChildren().addAll(espaciador, separadorBottom, perfilMesero, cerrarSesion);
        setLeft(menu);
    }

    private VBox crearEncabezadoMarca() {
        VBox caja = new VBox(3);
        caja.setAlignment(Pos.CENTER);

        InputStream flujoLogo = getClass().getResourceAsStream("/com/mycompany/restauranteapp/images/logo-antojados.png");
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

    private Button crearBotonMenu(VBox menu, String texto, SVGPath icono, boolean inicialActivo, Runnable accion) {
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
            seleccionarBotonLateral(boton, icono, texto);
            accion.run();
        });

        menu.getChildren().add(boton);
        return boton;
    }

    private void seleccionarBotonLateral(Button boton, SVGPath icono, String tituloSeccion) {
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
        contenedor.setStyle("-fx-background-color: #D9CBB8; -fx-background-radius: 50; -fx-border-color: #C99B42; -fx-border-width: 1.2; -fx-border-radius: 50;");
        SVGPath silueta = crearIconoSvg(SVG_USUARIO, diametro * 0.58, "#5A3A28");
        contenedor.getChildren().add(silueta);
        contenedor.setClip(new Circle(diametro / 2.0, diametro / 2.0, diametro / 2.0));
        return contenedor;
    }

    private void construirContenido() {
        BorderPane contenido = new BorderPane();
        contenido.getStyleClass().add("admin-contenido");

        Label lblRaiz = new Label("Panel de Mesero");
        lblRaiz.getStyleClass().add("admin-descripcion");

        Label lblFlecha = new Label("  ›  ");
        lblFlecha.setStyle("-fx-font-size: 14px; -fx-text-fill: #C99B42; -fx-font-weight: bold;");

        lblSeccionActual = new Label("Inicio");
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

        HBox barraSuperior = new HBox(miga, espaciador, derechaHeader);
        barraSuperior.setAlignment(Pos.CENTER_LEFT);
        barraSuperior.setPadding(new Insets(12, 26, 10, 26));
        barraSuperior.getStyleClass().add("admin-encabezado");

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

    /**
     * Carga el tablero resumen inicial del mesero ({@code InicioMeseroView}).
     */
    public void mostrarInicio() {
        seleccionarBotonLateral(btnMenuInicio, icoMenuInicio, "Inicio");
        ponerVista(new InicioMeseroView(
                restaurante,
                persistencia,
                this::mostrarMesas,
                this::abrirPedidoParaMesa,
                this::abrirCuentaParaPedido
        ));
    }

    /**
     * Carga la vista interactiva de tarjetas de mesas del salón ({@code MesasMeseroView}).
     */
    public void mostrarMesas() {
        seleccionarBotonLateral(btnMenuMesas, icoMenuMesas, "Mis mesas");
        ponerVista(new MesasMeseroView(
                restaurante,
                persistencia,
                this::abrirPedidoParaMesa,
                this::abrirCuentaParaPedido
        ));
    }

    /**
     * Abre el formulario de toma/edición de pedido con una {@code Mesa} preseleccionada opcional.
     */
    public void abrirPedidoParaMesa(Mesa mesaPreseleccionada) {
        seleccionarBotonLateral(btnMenuPedido, icoMenuPedido, "Pedido por mesa");
        ponerVista(new CrearPedidoView(restaurante, persistencia, mesaPreseleccionada));
    }

    /**
     * Abre la vista de liquidación y facturación PDF con un {@code PedidoMesa} preseleccionado opcional.
     */
    public void abrirCuentaParaPedido(PedidoMesa pedidoPreseleccionado) {
        seleccionarBotonLateral(btnMenuCuentas, icoMenuCuentas, "Cuentas y factura");
        ponerVista(new CuentaView(restaurante, persistencia, pedidoPreseleccionado));
    }

    /**
     * Carga la tabla de historial de pedidos atendidos en salón ({@code HistorialMeseroView}).
     */
    public void mostrarHistorial() {
        seleccionarBotonLateral(btnMenuHistorial, icoMenuHistorial, "Historial");
        ponerVista(new HistorialMeseroView(restaurante, persistencia));
    }
}