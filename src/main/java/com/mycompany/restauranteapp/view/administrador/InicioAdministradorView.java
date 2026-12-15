package com.mycompany.restauranteapp.view.administrador;

import com.mycompany.restauranteapp.model.Categoria;
import com.mycompany.restauranteapp.model.EstadoPedido;
import com.mycompany.restauranteapp.model.GestionDescuento;
import com.mycompany.restauranteapp.model.Mesa;
import com.mycompany.restauranteapp.model.Pedido;
import com.mycompany.restauranteapp.model.Restaurante;
import java.io.InputStream;
import java.util.List;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;

/**
 * Dashboard ejecutivo principal del módulo de Administración.
 *
 * <p>Intención: Ofrecer una vista panorámica inmediata del estado operativo y financiero
 * del restaurante mediante un banner de cabecera de alta nitidez, cuatro indicadores KPI
 * consolidados (ventas totales, pedidos activos, ocupación de mesas y base de clientes),
 * un resumen visual de categorías destacadas y una tabla con las últimas órdenes.</p>
 */
public class InicioAdministradorView extends VBox {

    private static final String RUTA_COLLAGE =
            "/com/mycompany/restauranteapp/images/categorias/categorias-coll.jpeg";

    /**
     * Caché estática de la imagen panorámica para evitar decodificarla desde disco
     * cada vez que el administrador navega de regreso al dashboard principal.
     */
    private static Image imagenBannerCache = null;

    private static final String SVG_BARRAS = "M4 20h3V10H4v10zm6 0h3V4h-3v16zm6 0h3v-7h-3v7z";
    private static final String SVG_TENDENCIA = "M16 6l2.29 2.29-4.88 4.88-4-4L2 16.59 3.41 18l6-6 4 4 6.3-6.29L22 12V6h-6z";
    private static final String SVG_CARRITO = "M7 18c-1.1 0-1.99.9-1.99 2S5.9 22 7 22s2-.9 2-2-.9-2-2-2zM1 2v2h2l3.6 7.59-1.35 2.45c-.16.28-.25.61-.25.96 0 1.1.9 2 2 2h12v-2H7.42c-.14 0-.25-.11-.25-.25l.03-.12.9-1.63h7.45c.75 0 1.41-.41 1.75-1.03l3.58-6.49A1.003 1.003 0 0 0 20 4H5.21l-.94-2H1zm16 16c-1.1 0-1.99.9-1.99 2s.89 2 1.99 2 2-.9 2-2-.9-2-2-2z";
    private static final String SVG_MESAS = "M3 11h18v2H3v-2zm2 2h2v7H5v-7zm12 0h2v7h-2v-7zM4 7h4v3H4V7zm12 0h4v3h-4V7z";
    private static final String SVG_CLIENTES = "M16 11c1.66 0 2.99-1.34 2.99-3S17.66 5 16 5c-1.66 0-3 1.34-3 3s1.34 3 3 3zm-8 0c1.66 0 2.99-1.34 2.99-3S9.66 5 8 5C6.34 5 5 6.34 5 8s1.34 3 3 3zm0 2c-2.33 0-7 1.17-7 3.5V19h14v-2.5c0-2.33-4.67-3.5-7-3.5z";

    public InicioAdministradorView(Restaurante restaurante) {
        setSpacing(16);
        setPadding(new Insets(14, 24, 24, 24));
        setMinWidth(0);
        setMaxWidth(Double.MAX_VALUE);
        setStyle("-fx-background-color: #FAF6F0;");

        StackPane bannerHero = crearBannerHero();
        GridPane filaResumen = crearFilaMetricas(restaurante);

        // Distribución inferior: 38% categorías destacadas | 62% tabla de pedidos recientes
        GridPane filaInferior = new GridPane();
        filaInferior.setHgap(16);
        filaInferior.setMinWidth(0);
        filaInferior.setMaxWidth(Double.MAX_VALUE);

        ColumnConstraints colIzq = new ColumnConstraints();
        colIzq.setPercentWidth(38);
        colIzq.setMinWidth(0);
        colIzq.setPrefWidth(0);

        ColumnConstraints colDer = new ColumnConstraints();
        colDer.setPercentWidth(62);
        colDer.setMinWidth(0);
        colDer.setPrefWidth(0);

        filaInferior.getColumnConstraints().addAll(colIzq, colDer);
        filaInferior.add(crearBloqueCategorias(restaurante), 0, 0);
        filaInferior.add(crearBloquePedidos(restaurante), 1, 0);

        getChildren().addAll(bannerHero, filaResumen, filaInferior);
    }

    /**
     * Construye el banner panorámico calculando dinámicamente un {@code Rectangle2D} de recorte
     * centrado ({@code viewport}) según el ancho actual de la ventana.
     *
     * <p>Justificación: Simula el comportamiento CSS {@code object-fit: cover}, evitando
     * que la fotografía se deforme o estire al maximizar o redimensionar el {@code Stage}.</p>
     */
    private StackPane crearBannerHero() {
        double altoBanner = 215.0;

        StackPane contenedor = new StackPane();
        contenedor.setPrefHeight(altoBanner);
        contenedor.setMinHeight(altoBanner);
        contenedor.setMaxHeight(altoBanner);
        contenedor.setMinWidth(0);
        contenedor.setMaxWidth(Double.MAX_VALUE);
        contenedor.setStyle("-fx-background-color: #2A1610; -fx-background-radius: 14;");

        Image imgCollage = obtenerImagenBannerAltaResolucion();

        ImageView visor = new ImageView();
        visor.setSmooth(true);
        visor.setPreserveRatio(false);
        visor.fitWidthProperty().bind(contenedor.widthProperty());
        visor.setFitHeight(altoBanner);

        if (imgCollage != null) {
            visor.setImage(imgCollage);
            contenedor.widthProperty().addListener((obs, oldW, newW) -> {
                double w = newW.doubleValue();
                if (w > 0 && imgCollage.getWidth() > 0 && imgCollage.getHeight() > 0) {
                    double ratioContenedor = w / altoBanner;
                    double imgW = imgCollage.getWidth();
                    double imgH = imgCollage.getHeight();
                    double cropH = imgW / ratioContenedor;
                    if (cropH <= imgH) {
                        double offsetY = (imgH - cropH) / 2.0;
                        visor.setViewport(new Rectangle2D(0, offsetY, imgW, cropH));
                    } else {
                        double cropW = imgH * ratioContenedor;
                        double offsetX = (imgW - cropW) / 2.0;
                        visor.setViewport(new Rectangle2D(offsetX, 0, cropW, imgH));
                    }
                }
            });
        }

        Rectangle recorte = new Rectangle();
        recorte.setArcWidth(26);
        recorte.setArcHeight(26);
        recorte.widthProperty().bind(contenedor.widthProperty());
        recorte.heightProperty().bind(contenedor.heightProperty());
        contenedor.setClip(recorte);

        VBox capaTexto = new VBox(4);
        capaTexto.setAlignment(Pos.BOTTOM_LEFT);
        capaTexto.setPadding(new Insets(18, 24, 18, 24));
        capaTexto.setStyle(
            "-fx-background-color: linear-gradient(to top, rgba(20, 10, 6, 0.82) 0%, rgba(20, 10, 6, 0.25) 55%, rgba(20, 10, 6, 0.05) 100%);"
        );

        Label titulo = new Label("Panel de Control — Antojados");
        titulo.setStyle(
            "-fx-font-family: 'Segoe UI', sans-serif; "
            + "-fx-font-size: 24px; "
            + "-fx-font-weight: bold; "
            + "-fx-text-fill: #FFFFFF;"
        );

        Label subtitulo = new Label("Gestión integral del mejor restaurante de comida rápida");
        subtitulo.setStyle(
            "-fx-font-family: 'Segoe UI', sans-serif; "
            + "-fx-font-size: 13px; "
            + "-fx-text-fill: #F5EFE6;"
        );

        capaTexto.getChildren().addAll(titulo, subtitulo);
        contenedor.getChildren().addAll(visor, capaTexto);
        return contenedor;
    }

    private Image obtenerImagenBannerAltaResolucion() {
        if (imagenBannerCache != null) {
            return imagenBannerCache;
        }
        try (InputStream flujo = getClass().getResourceAsStream(RUTA_COLLAGE)) {
            if (flujo != null) {
                imagenBannerCache = new Image(flujo);
            }
        } catch (Exception ignored) {
        }
        return imagenBannerCache;
    }

    /**
     * Agrega en tiempo real los indicadores de negocio recorriendo las colecciones maestras
     * de {@code Restaurante} (ventas brutas con descuentos aplicados, comandas abiertas,
     * porcentaje de ocupación en salón y total de cuentas de cliente).
     */
    private GridPane crearFilaMetricas(Restaurante restaurante) {
        GridPane fila = new GridPane();
        fila.setHgap(14);
        fila.setMinWidth(0);
        fila.setMaxWidth(Double.MAX_VALUE);

        for (int i = 0; i < 4; i++) {
            ColumnConstraints col = new ColumnConstraints();
            col.setPercentWidth(25);
            col.setMinWidth(0);
            col.setPrefWidth(0);
            fila.getColumnConstraints().add(col);
        }

        GestionDescuento gd = restaurante.getGestionDescuentos() != null
                ? restaurante.getGestionDescuentos() : new GestionDescuento();

        List<Pedido> pedidos = restaurante.getPedidos() != null ? restaurante.getPedidos() : List.of();
        double ventasTotales = 0;
        int pedidosActivos = 0;
        for (Pedido p : pedidos) {
            ventasTotales += p.calcularTotal(gd);
            if (p.getEstado() == EstadoPedido.ABIERTO) {
                pedidosActivos++;
            }
        }

        List<Mesa> mesas = restaurante.getMesas() != null ? restaurante.getMesas() : List.of();
        int mesasOcupadas = 0;
        for (Mesa m : mesas) {
            if (!m.estaDisponible()) {
                mesasOcupadas++;
            }
        }
        int totalMesas = mesas.size();
        double proporcionMesas = totalMesas > 0 ? (double) mesasOcupadas / totalMesas : 0.0;

        int totalClientes = restaurante.getClientes() != null ? restaurante.getClientes().size() : 0;

        Label badgeVentas = new Label("Activas en caja");
        badgeVentas.setStyle(
            "-fx-background-color: #E3F3E8; "
            + "-fx-text-fill: #1E7E3E; "
            + "-fx-font-size: 10.5px; "
            + "-fx-font-weight: bold; "
            + "-fx-padding: 2 7; "
            + "-fx-background-radius: 5;"
        );
        VBox tVentas = crearTarjetaMetrica(
                "Ventas del Día",
                String.format("$%,.0f COP", ventasTotales),
                SVG_BARRAS,
                true,
                badgeVentas
        );

        Label detPedidos = new Label(pedidos.size() + " en historial");
        detPedidos.setStyle("-fx-font-size: 11px; -fx-text-fill: #7C6A5B;");
        VBox tPedidos = crearTarjetaMetrica(
                "Pedidos Activos",
                pedidosActivos + " Pedidos",
                SVG_CARRITO,
                false,
                detPedidos
        );

        ProgressBar barraMesas = new ProgressBar(proporcionMesas);
        barraMesas.setMaxWidth(Double.MAX_VALUE);
        barraMesas.setPrefHeight(6);
        barraMesas.setStyle("-fx-accent: #C99B42; -fx-control-inner-background: #EFE7DA;");
        VBox tMesas = crearTarjetaMetrica(
                "Mesas Ocupadas",
                mesasOcupadas + " / " + totalMesas + " Mesas",
                SVG_MESAS,
                false,
                barraMesas
        );

        Label detClientes = new Label("Cuentas activas en sistema");
        detClientes.setStyle("-fx-font-size: 11px; -fx-text-fill: #7C6A5B;");
        VBox tClientes = crearTarjetaMetrica(
                "Clientes Registrados",
                totalClientes + " Clientes",
                SVG_CLIENTES,
                false,
                detClientes
        );

        fila.add(tVentas, 0, 0);
        fila.add(tPedidos, 1, 0);
        fila.add(tMesas, 2, 0);
        fila.add(tClientes, 3, 0);

        return fila;
    }

    private VBox crearTarjetaMetrica(String titulo, String valorPrincipal, String svgIcono, boolean mostrarTendencia, javafx.scene.Node pieTarjeta) {
        VBox tarjeta = new VBox(6);
        tarjeta.setMinWidth(0);
        tarjeta.setMaxWidth(Double.MAX_VALUE);
        tarjeta.setPadding(new Insets(12, 16, 14, 16));
        tarjeta.setStyle(
            "-fx-background-color: #FFFFFF; "
            + "-fx-border-color: #B92620 #E6DDD0 #E6DDD0 #E6DDD0; "
            + "-fx-border-width: 3.5 1 1 1; "
            + "-fx-border-radius: 10; "
            + "-fx-background-radius: 10; "
            + "-fx-effect: dropshadow(gaussian, rgba(35, 20, 10, 0.04), 8, 0, 0, 2);"
        );

        HBox cabecera = new HBox(7);
        cabecera.setAlignment(Pos.CENTER_LEFT);

        SVGPath ico = crearIconoSvg(svgIcono, 13, "#6E5849");
        Label lblTitulo = new Label(titulo);
        lblTitulo.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 12px; -fx-text-fill: #6E5849;");

        cabecera.getChildren().addAll(ico, lblTitulo);

        if (mostrarTendencia) {
            Region esp = new Region();
            HBox.setHgrow(esp, Priority.ALWAYS);
            SVGPath icoTend = crearIconoSvg(SVG_TENDENCIA, 14, "#6E5849");
            cabecera.getChildren().addAll(esp, icoTend);
        }

        Label lblValor = new Label(valorPrincipal);
        lblValor.setStyle(
            "-fx-font-family: 'Segoe UI', sans-serif; "
            + "-fx-font-size: 19px; "
            + "-fx-font-weight: bold; "
            + "-fx-text-fill: #2B1E16;"
        );

        tarjeta.getChildren().addAll(cabecera, lblValor, pieTarjeta);
        return tarjeta;
    }

    private VBox crearBloqueCategorias(Restaurante restaurante) {
        VBox tarjeta = new VBox(12);
        tarjeta.setMinWidth(0);
        tarjeta.setMaxWidth(Double.MAX_VALUE);
        tarjeta.setPadding(new Insets(16, 18, 18, 18));
        tarjeta.setStyle(
            "-fx-background-color: #FFFFFF; "
            + "-fx-border-color: #E6DDD0; "
            + "-fx-border-width: 1; "
            + "-fx-border-radius: 12; "
            + "-fx-background-radius: 12; "
            + "-fx-effect: dropshadow(gaussian, rgba(35, 20, 10, 0.04), 8, 0, 0, 2);"
        );

        Label lblTitulo = new Label("Categorías Destacadas");
        lblTitulo.setStyle(
            "-fx-font-family: 'Segoe UI', sans-serif; "
            + "-fx-font-size: 15px; "
            + "-fx-font-weight: bold; "
            + "-fx-text-fill: #2B1E16;"
        );

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setMinWidth(0);

        ColumnConstraints c1 = new ColumnConstraints();
        c1.setPercentWidth(50);
        c1.setMinWidth(0);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setPercentWidth(50);
        c2.setMinWidth(0);
        grid.getColumnConstraints().addAll(c1, c2);

        List<Categoria> categorias = restaurante.getMenu() != null
                ? restaurante.getMenu().consultarCategorias() : List.of();

        if (categorias.isEmpty()) {
            Label vacio = new Label("Aún no hay categorías creadas en la carta.");
            vacio.setStyle("-fx-font-size: 12.5px; -fx-text-fill: #7C6A5B;");
            grid.add(vacio, 0, 0, 2, 1);
        } else {
            int limite = Math.min(4, categorias.size());
            for (int i = 0; i < limite; i++) {
                Categoria cat = categorias.get(i);
                int cant = cat.consultarProductos() != null ? cat.consultarProductos().size() : 0;

                HBox item = new HBox(10);
                item.setAlignment(Pos.CENTER_LEFT);
                item.setPadding(new Insets(8));
                item.setMinWidth(0);
                item.setMaxWidth(Double.MAX_VALUE);
                item.setStyle(
                    "-fx-background-color: #FAF6F0; "
                    + "-fx-border-color: #EAE2D6; "
                    + "-fx-border-radius: 10; "
                    + "-fx-background-radius: 10;"
                );

                StackPane miniatura = new StackPane();
                miniatura.setPrefSize(44, 44);
                miniatura.setMinSize(44, 44);
                miniatura.setMaxSize(44, 44);
                miniatura.setStyle("-fx-background-color: #E8DEC8; -fx-background-radius: 8;");

                Image imgCat = cargarMiniaturaCategoria(cat.getRutaImagen());
                if (imgCat != null) {
                    ImageView iv = new ImageView(imgCat);
                    iv.setFitWidth(44);
                    iv.setFitHeight(44);
                    iv.setPreserveRatio(false);
                    Rectangle clip = new Rectangle(44, 44);
                    clip.setArcWidth(14);
                    clip.setArcHeight(14);
                    iv.setClip(clip);
                    miniatura.getChildren().add(iv);
                } else {
                    Label inicial = new Label(cat.getNombre() != null && !cat.getNombre().isEmpty()
                            ? cat.getNombre().substring(0, 1).toUpperCase() : "A");
                    inicial.setStyle("-fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: #8C130D;");
                    miniatura.getChildren().add(inicial);
                }

                VBox info = new VBox(2);
                info.setMinWidth(0);
                Label lblNombre = new Label(cat.getNombre());
                lblNombre.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-weight: bold; -fx-font-size: 12.5px; -fx-text-fill: #2B1E16;");
                Label lblItems = new Label(cant + " items");
                lblItems.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 11px; -fx-text-fill: #7C6A5B;");
                info.getChildren().addAll(lblNombre, lblItems);

                item.getChildren().addAll(miniatura, info);
                grid.add(item, i % 2, i / 2);
            }
        }

        tarjeta.getChildren().addAll(lblTitulo, grid);
        return tarjeta;
    }

    /**
     * Presenta las últimas 5 órdenes registradas en el restaurante con insignias de estado
     * cromáticas que distinguen pedidos activos ({@code ABIERTO}) de cerrados ({@code CERRADO}).
     */
    private VBox crearBloquePedidos(Restaurante restaurante) {
        VBox tarjeta = new VBox(12);
        tarjeta.setMinWidth(0);
        tarjeta.setMaxWidth(Double.MAX_VALUE);
        tarjeta.setPadding(new Insets(16, 18, 18, 18));
        tarjeta.setStyle(
            "-fx-background-color: #FFFFFF; "
            + "-fx-border-color: #E6DDD0; "
            + "-fx-border-width: 1; "
            + "-fx-border-radius: 12; "
            + "-fx-background-radius: 12; "
            + "-fx-effect: dropshadow(gaussian, rgba(35, 20, 10, 0.04), 8, 0, 0, 2);"
        );

        Label lblTitulo = new Label("Pedidos Recientes");
        lblTitulo.setStyle(
            "-fx-font-family: 'Segoe UI', sans-serif; "
            + "-fx-font-size: 15px; "
            + "-fx-font-weight: bold; "
            + "-fx-text-fill: #2B1E16;"
        );

        List<Pedido> pedidos = restaurante.getPedidos() != null ? restaurante.getPedidos() : List.of();

        if (pedidos.isEmpty()) {
            Label vacio = new Label("No hay pedidos registrados todavía.");
            vacio.setStyle("-fx-font-size: 12.5px; -fx-text-fill: #7C6A5B;");
            tarjeta.getChildren().addAll(lblTitulo, vacio);
            return tarjeta;
        }

        GestionDescuento gd = restaurante.getGestionDescuentos() != null
                ? restaurante.getGestionDescuentos() : new GestionDescuento();

        TableView<Pedido> tabla = new TableView<>();
        tabla.setPrefHeight(175);
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        int desde = Math.max(0, pedidos.size() - 5);
        tabla.setItems(FXCollections.observableArrayList(pedidos.subList(desde, pedidos.size())));

        TableColumn<Pedido, String> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getCodigo())));
        colId.setMaxWidth(75);

        TableColumn<Pedido, String> colFecha = new TableColumn<>("Fecha");
        colFecha.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getFecha() != null ? c.getValue().getFecha().toString() : "Hoy"
        ));

        TableColumn<Pedido, String> colModalidad = new TableColumn<>("Mesa / Entrega");
        colModalidad.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getClass().getSimpleName().replace("Pedido", "")
        ));

        TableColumn<Pedido, String> colTotal = new TableColumn<>("Total");
        colTotal.setCellValueFactory(c -> new SimpleStringProperty(
                String.format("$%,.0f", c.getValue().calcularTotal(gd))
        ));

        TableColumn<Pedido, String> colEstado = new TableColumn<>("Estado");
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getEstado() == EstadoPedido.ABIERTO ? "En Preparación" : "Entregado"
        ));
        colEstado.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    Label pill = new Label(item);
                    boolean abierto = item.equals("En Preparación");
                    pill.setStyle(
                        (abierto
                            ? "-fx-background-color: #FBEAE8; -fx-text-fill: #B92620;"
                            : "-fx-background-color: #E3F3E8; -fx-text-fill: #1E7E3E;")
                        + " -fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 3 9; -fx-background-radius: 6;"
                    );
                    setGraphic(pill);
                }
            }
        });

        tabla.getColumns().addAll(colId, colFecha, colModalidad, colTotal, colEstado);
        tarjeta.getChildren().addAll(lblTitulo, tabla);
        return tarjeta;
    }

    private Image cargarMiniaturaCategoria(String ruta) {
        if (ruta == null || ruta.isBlank()) {
            return null;
        }
        Image compatible = SelectorImagen.cargarImagenCompatible(ruta);
        if (compatible != null) {
            return compatible;
        }
        try (InputStream flujo = getClass().getResourceAsStream(ruta)) {
            if (flujo != null) {
                return new Image(flujo);
            }
        } catch (Exception ignored) {
        }
        return null;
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
}