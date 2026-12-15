package com.mycompany.restauranteapp.view.mesero;

import com.mycompany.restauranteapp.model.ArchivoPersistencia;
import com.mycompany.restauranteapp.model.Categoria;
import com.mycompany.restauranteapp.model.EstadoMesa;
import com.mycompany.restauranteapp.model.EstadoPedido;
import com.mycompany.restauranteapp.model.GestionDescuento;
import com.mycompany.restauranteapp.model.Mesa;
import com.mycompany.restauranteapp.model.Pedido;
import com.mycompany.restauranteapp.model.PedidoMesa;
import com.mycompany.restauranteapp.model.Producto;
import com.mycompany.restauranteapp.model.Restaurante;
import java.io.File;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;

/**
 * Tablero de control inicial (Dashboard) para el personal de salón.
 *
 * <p>Intención: Consolidar en tiempo real los indicadores de ocupación de mesas,
 * ofrecer accesos directos para abrir o modificar comandas desde un mapa rápido
 * y listar las cuentas activas agrupadas por mesa para agilizar su cobro.</p>
 */
public class InicioMeseroView extends VBox {

    private final Restaurante restaurante;
    private final Runnable irAMesas;
    private final Consumer<Mesa> irAPedidoMesa;
    private final Consumer<PedidoMesa> irACuentaPedido;

    public InicioMeseroView(
            Restaurante restaurante,
            ArchivoPersistencia persistencia,
            Runnable irAMesas,
            Consumer<Mesa> irAPedidoMesa,
            Consumer<PedidoMesa> irACuentaPedido) {

        this.restaurante = restaurante;
        this.irAMesas = irAMesas;
        this.irAPedidoMesa = irAPedidoMesa;
        this.irACuentaPedido = irACuentaPedido;

        setSpacing(18);
        setPadding(new Insets(18, 26, 26, 26));
        setStyle("-fx-background-color: #FAF6F0;");

        getChildren().addAll(
            crearBannerBienvenida(),
            crearFilaKpis(),
            crearSeccionInferior()
        );
    }

    /**
     * Construye el banner operativo superior con recorte redondeado dinámico (Rectangle clip),
     * respaldo automático de mosaico fotográfico de productos y botones de acción inmediata.
     */
    private StackPane crearBannerBienvenida() {
        StackPane banner = new StackPane();
        banner.setPrefHeight(150);
        banner.setMaxHeight(150);
        banner.setStyle(
            "-fx-background-color: linear-gradient(to right, #3C1612, #651A19); "
            + "-fx-background-radius: 14; "
            + "-fx-effect: dropshadow(gaussian, rgba(35, 20, 10, 0.12), 10, 0, 0, 3);"
        );

        // El clip garantiza que las imágenes internas respeten las esquinas redondeadas al redimensionar
        Rectangle clip = new Rectangle();
        clip.widthProperty().bind(banner.widthProperty());
        clip.heightProperty().bind(banner.heightProperty());
        clip.setArcWidth(28);
        clip.setArcHeight(28);
        banner.setClip(clip);

        boolean tieneImagenFondo = false;
        String[] posiblesRutas = {
            "/com/mycompany/restauranteapp/images/banner-admin.png",
            "/com/mycompany/restauranteapp/images/banner-admin.jpg",
            "/com/mycompany/restauranteapp/images/banner-cliente.png",
            "/com/mycompany/restauranteapp/images/banner-cliente.jpg"
        };

        for (String ruta : posiblesRutas) {
            InputStream flujo = getClass().getResourceAsStream(ruta);
            if (flujo != null) {
                ImageView img = new ImageView(new Image(flujo));
                img.setFitHeight(150);
                img.setPreserveRatio(false);
                img.fitWidthProperty().bind(banner.widthProperty());
                banner.getChildren().add(img);
                tieneImagenFondo = true;
                break;
            }
        }

        // Si no existe una imagen panorámica estática, compone un collage con fotos reales del menú
        if (!tieneImagenFondo) {
            HBox mosaico = crearMosaicoFotosProductos();
            if (mosaico != null) {
                banner.getChildren().add(mosaico);
            }
        }

        Region velo = new Region();
        velo.setStyle(
            "-fx-background-color: linear-gradient(to right, rgba(32, 13, 10, 0.88) 0%, rgba(58, 20, 16, 0.72) 55%, rgba(32, 13, 10, 0.55) 100%);"
        );

        HBox contenidoBanner = new HBox(16);
        contenidoBanner.setAlignment(Pos.CENTER_LEFT);
        contenidoBanner.setPadding(new Insets(18, 24, 18, 24));

        VBox textos = new VBox(5);
        textos.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(textos, Priority.ALWAYS);

        Label etiqueta = new Label("TURNO DE SALÓN ACTIVO");
        etiqueta.setStyle("-fx-background-color: rgba(201, 155, 66, 0.25); -fx-text-fill: #F3D28B; -fx-font-size: 10px; -fx-font-weight: bold; -fx-padding: 3 9; -fx-background-radius: 5;");

        Label titulo = new Label("Servicio de Salón — Antojados");
        titulo.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #FFFFFF;");

        Label subtitulo = new Label("Administra las mesas disponibles, registra pedidos en tiempo real y cierra cuentas en PDF");
        subtitulo.setStyle("-fx-font-size: 12.5px; -fx-text-fill: #EADBC8;");

        textos.getChildren().addAll(etiqueta, titulo, subtitulo);

        HBox botonesRapidos = new HBox(10);
        botonesRapidos.setAlignment(Pos.CENTER_RIGHT);

        Button btnNuevoPedido = new Button("+ Tomar Pedido");
        btnNuevoPedido.setStyle(
            "-fx-background-color: #B92620; "
            + "-fx-text-fill: #FFFFFF; "
            + "-fx-font-size: 12.5px; "
            + "-fx-font-weight: bold; "
            + "-fx-padding: 10 16; "
            + "-fx-background-radius: 8; "
            + "-fx-cursor: hand;"
        );
        btnNuevoPedido.setOnAction(e -> {
            if (irAPedidoMesa != null) irAPedidoMesa.accept(null);
        });

        Button btnVerMesas = new Button("Ver Mesas");
        btnVerMesas.setStyle(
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
        btnVerMesas.setOnAction(e -> {
            if (irAMesas != null) irAMesas.run();
        });

        botonesRapidos.getChildren().addAll(btnNuevoPedido, btnVerMesas);
        contenidoBanner.getChildren().addAll(textos, botonesRapidos);

        banner.getChildren().addAll(velo, contenidoBanner);
        return banner;
    }

    /**
     * Recorre la jerarquía Menu -> Categoria -> Producto (respetando la composición
     * del modelo) para recolectar hasta 4 fotografías reales de platos disponibles.
     */
    private HBox crearMosaicoFotosProductos() {
        if (restaurante == null || restaurante.getMenu() == null) return null;

        List<Image> fotos = new ArrayList<>();
        for (Categoria cat : restaurante.getMenu().consultarCategorias()) {
            List<Producto> disponibles = cat.consultarProductosDisponibles();
            if (disponibles == null) continue;
            for (Producto p : disponibles) {
                if (p.getRutaImagen() != null && !p.getRutaImagen().isEmpty()) {
                    File f = new File(p.getRutaImagen());
                    if (f.exists()) {
                        fotos.add(new Image(f.toURI().toString(), 260, 150, false, true));
                        if (fotos.size() == 4) break;
                    }
                }
            }
            if (fotos.size() == 4) break;
        }

        if (fotos.isEmpty()) return null;

        HBox fila = new HBox(0);
        fila.setAlignment(Pos.CENTER);
        for (Image img : fotos) {
            ImageView iv = new ImageView(img);
            iv.setFitHeight(150);
            iv.setPreserveRatio(false);
            iv.fitWidthProperty().bind(widthProperty().divide(fotos.size()));
            fila.getChildren().add(iv);
        }
        return fila;
    }

    /**
     * Filtra y indexa los pedidos de salón abiertos por código de mesa mediante LinkedHashMap.
     * Justificación: Garantiza la regla de negocio de una única cuenta activa por mesa,
     * evitando que un mesero duplique órdenes o facture parcialmente una misma mesa.
     */
    private Map<Integer, PedidoMesa> obtenerCuentasPorMesa() {
        Map<Integer, PedidoMesa> porMesa = new LinkedHashMap<>();
        if (restaurante != null && restaurante.getPedidos() != null) {
            for (Pedido p : restaurante.getPedidos()) {
                if (p instanceof PedidoMesa && p.getEstado() != EstadoPedido.CERRADO) {
                    PedidoMesa pm = (PedidoMesa) p;
                    int cod = (pm.getMesa() != null) ? pm.getMesa().getCodigo() : pm.getCodigo();
                    porMesa.put(cod, pm);
                }
            }
        }
        return porMesa;
    }

    /**
     * Calcula los indicadores clave del turno (mesas libres, ocupadas, por facturar
     * y cuentas activas) directamente desde el estado actual de las entidades del modelo.
     */
    private HBox crearFilaKpis() {
        int totalMesas = (restaurante != null && restaurante.getMesas() != null) ? restaurante.getMesas().size() : 0;
        long libres = 0;
        long ocupadas = 0;
        long facturando = 0;

        if (restaurante != null && restaurante.getMesas() != null) {
            for (Mesa m : restaurante.getMesas()) {
                if (m.getEstado() == EstadoMesa.Libre) libres++;
                else if (m.getEstado() == EstadoMesa.Ocupada) ocupadas++;
                else facturando++;
            }
        }

        int cuentasActivas = obtenerCuentasPorMesa().size();

        HBox fila = new HBox(14);
        fila.getChildren().addAll(
            crearTarjetaKpi("Mesas Libres", libres + " / " + totalMesas, "Listas para atender", "#1E7E3E"),
            crearTarjetaKpi("Mesas Ocupadas", String.valueOf(ocupadas), "Consumiendo en salón", "#B92620"),
            crearTarjetaKpi("Por Facturar", String.valueOf(facturando), "Pendientes de cobro", "#9A6F18"),
            crearTarjetaKpi("Mesas con Cuenta", cuentasActivas + " Activas", "En curso ahora", "#2B1E16")
        );
        return fila;
    }

    private VBox crearTarjetaKpi(String etiqueta, String valor, String pie, String colorValor) {
        VBox card = new VBox(5);
        card.getStyleClass().add("admin-tarjeta");
        card.setPadding(new Insets(14, 16, 14, 16));
        HBox.setHgrow(card, Priority.ALWAYS);

        Label lblTop = new Label(etiqueta);
        lblTop.setStyle("-fx-font-size: 11.5px; -fx-font-weight: bold; -fx-text-fill: #6E5849;");

        Label lblVal = new Label(valor);
        lblVal.setStyle("-fx-font-size: 21px; -fx-font-weight: bold; -fx-text-fill: " + colorValor + ";");

        Label lblFoot = new Label(pie);
        lblFoot.setStyle("-fx-font-size: 11px; -fx-text-fill: #7B6756;");

        card.getChildren().addAll(lblTop, lblVal, lblFoot);
        return card;
    }

    /**
     * Divide el área operativa en dos paneles complementarios:
     * 1) Mapa visual de mesas codificado por color de estado con acceso directo a comanda.
     * 2) Tabla de cuentas abiertas con cálculo polimórfico del total y botón de cobro inmediato.
     */
    private HBox crearSeccionInferior() {
        HBox fila = new HBox(16);

        VBox panelMesas = new VBox(12);
        panelMesas.getStyleClass().add("admin-tarjeta");
        panelMesas.setPadding(new Insets(16));
        panelMesas.setPrefWidth(360);
        panelMesas.setMinWidth(320);

        HBox headerMesas = new HBox();
        headerMesas.setAlignment(Pos.CENTER_LEFT);
        Label titMesas = new Label("Mapa Rápido de Mesas");
        titMesas.getStyleClass().add("admin-subtitulo");
        Region esp = new Region();
        HBox.setHgrow(esp, Priority.ALWAYS);
        Button btnVerTodas = new Button("Gestionar mesas →");
        btnVerTodas.getStyleClass().add("admin-boton-secundario");
        btnVerTodas.setOnAction(e -> { if (irAMesas != null) irAMesas.run(); });
        headerMesas.getChildren().addAll(titMesas, esp, btnVerTodas);

        FlowPane gridMesas = new FlowPane(10, 10);
        if (restaurante != null && restaurante.getMesas() != null) {
            for (Mesa m : restaurante.getMesas()) {
                VBox chip = new VBox(3);
                chip.setPrefSize(96, 68);
                chip.setAlignment(Pos.CENTER);

                String borde = (m.getEstado() == EstadoMesa.Libre) ? "#1E7E3E"
                        : (m.getEstado() == EstadoMesa.Ocupada ? "#B92620" : "#C99B42");
                chip.setStyle("-fx-background-color: #FAF6F0; -fx-border-color: " + borde + "; -fx-border-width: 2; -fx-border-radius: 10; -fx-background-radius: 10; -fx-cursor: hand;");

                Label num = new Label("Mesa #" + m.getCodigo());
                num.setStyle("-fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: #2B1E16;");

                Label est = new Label(m.getEstado().toString());
                est.setStyle("-fx-font-size: 10.5px; -fx-font-weight: bold; -fx-text-fill: " + borde + ";");

                chip.getChildren().addAll(num, est);
                chip.setOnMouseClicked(e -> {
                    if (irAPedidoMesa != null) irAPedidoMesa.accept(m);
                });
                gridMesas.getChildren().add(chip);
            }
        }

        Label notaClick = new Label("Haz clic en cualquier mesa para abrir o editar su pedido.");
        notaClick.setStyle("-fx-font-size: 11px; -fx-text-fill: #7B6756;");

        panelMesas.getChildren().addAll(headerMesas, gridMesas, notaClick);

        VBox panelCuentas = new VBox(12);
        panelCuentas.getStyleClass().add("admin-tarjeta");
        panelCuentas.setPadding(new Insets(16));
        HBox.setHgrow(panelCuentas, Priority.ALWAYS);

        Label titCuentas = new Label("Cuentas Activas en Salón (1 por Mesa)");
        titCuentas.getStyleClass().add("admin-subtitulo");

        TableView<PedidoMesa> tabla = new TableView<>();
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabla.setPrefHeight(220);
        tabla.setPlaceholder(new Label("No hay cuentas abiertas en este momento."));

        // Se valida nulidad en getMesa() para prevenir NullPointerException en renderizado JavaFX
        TableColumn<PedidoMesa, String> colMesa = new TableColumn<>("Mesa");
        colMesa.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getMesa() != null ? "Mesa #" + c.getValue().getMesa().getCodigo() : "Mesa"
        ));

        TableColumn<PedidoMesa, String> colItems = new TableColumn<>("Productos");
        colItems.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDetalles().size() + " ítems"));

        TableColumn<PedidoMesa, String> colTotal = new TableColumn<>("Total Actual");
        colTotal.setCellValueFactory(c -> {
            GestionDescuento gd = (restaurante != null) ? restaurante.getGestionDescuentos() : null;
            return new SimpleStringProperty(String.format("$%,.0f", c.getValue().calcularTotal(gd)));
        });

        TableColumn<PedidoMesa, Void> colAccion = new TableColumn<>("Acción");
        colAccion.setCellFactory(tc -> new TableCell<PedidoMesa, Void>() {
            private final Button btnCobrar = new Button("Cobrar");
            {
                btnCobrar.getStyleClass().add("admin-boton-principal");
                btnCobrar.setStyle("-fx-padding: 4 12; -fx-font-size: 11.5px;");
                btnCobrar.setOnAction(e -> {
                    PedidoMesa pm = getTableView().getItems().get(getIndex());
                    if (irACuentaPedido != null) irACuentaPedido.accept(pm);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btnCobrar);
            }
        });

        tabla.getColumns().addAll(colMesa, colItems, colTotal, colAccion);

        ObservableList<PedidoMesa> activos = FXCollections.observableArrayList(obtenerCuentasPorMesa().values());
        tabla.setItems(activos);

        panelCuentas.getChildren().addAll(titCuentas, tabla);

        fila.getChildren().addAll(panelMesas, panelCuentas);
        return fila;
    }
}