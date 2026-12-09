
/**
 *
 * @author johan
 */
package com.mycompany.restauranteapp.view.administrador;

import com.mycompany.restauranteapp.model.Categoria;
import com.mycompany.restauranteapp.model.Pedido;
import com.mycompany.restauranteapp.model.Restaurante;
import java.io.InputStream;
import java.util.List;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;

public class InicioAdministradorView extends VBox {

    private static final String RUTA_COLLAGE =
            "/com/mycompany/restauranteapp/images/categorias/categorias-coll.jpeg";

    public InicioAdministradorView(Restaurante restaurante) {
        setSpacing(18);
        setPadding(new Insets(10, 24, 24, 24));
        setMinWidth(0);
        setMaxWidth(Double.MAX_VALUE);
        setStyle("-fx-background-color: #FAF6F0;");

        // =====================================
        // BANNER PANORÁMICO COMPACTO
        // =====================================
        StackPane bannerHero = crearBannerHero();

        // =====================================
        // TARJETAS DE RESUMEN (4 COLUMNAS IGUALES)
        // =====================================
        GridPane filaResumen = new GridPane();
        filaResumen.setHgap(14);
        filaResumen.setMinWidth(0);
        filaResumen.setMaxWidth(Double.MAX_VALUE);

        for (int i = 0; i < 4; i++) {
            ColumnConstraints col = new ColumnConstraints();
            col.setPercentWidth(25);
            col.setMinWidth(0);
            col.setPrefWidth(0);
            filaResumen.getColumnConstraints().add(col);
        }

        int totalCategorias = restaurante.getMenu() != null
                ? restaurante.getMenu().consultarCategorias().size() : 0;
        int totalMesas = restaurante.getMesas() != null
                ? restaurante.getMesas().size() : 0;
        int totalClientes = restaurante.getClientes() != null
                ? restaurante.getClientes().size() : 0;
        int totalPedidos = restaurante.getPedidos() != null
                ? restaurante.getPedidos().size() : 0;

        filaResumen.add(crearTarjetaResumen("Categorías en carta", totalCategorias + " activas", "Secciones del menú", "🗂️"), 0, 0);
        filaResumen.add(crearTarjetaResumen("Pedidos registrados", totalPedidos + " pedidos", "Historial general", "🛒"), 1, 0);
        filaResumen.add(crearTarjetaResumen("Mesas del local", totalMesas + " mesas", "Registradas en sala", "🪑"), 2, 0);
        filaResumen.add(crearTarjetaResumen("Clientes", totalClientes + " registrados", "Cuentas activas", "👥"), 3, 0);

        // =====================================
        // BLOQUES INFERIORES (2 COLUMNAS IGUALES)
        // =====================================
        GridPane filaInferior = new GridPane();
        filaInferior.setHgap(18);
        filaInferior.setMinWidth(0);
        filaInferior.setMaxWidth(Double.MAX_VALUE);

        ColumnConstraints colIzq = new ColumnConstraints();
        colIzq.setPercentWidth(50);
        colIzq.setMinWidth(0);
        colIzq.setPrefWidth(0);

        ColumnConstraints colDer = new ColumnConstraints();
        colDer.setPercentWidth(50);
        colDer.setMinWidth(0);
        colDer.setPrefWidth(0);

        filaInferior.getColumnConstraints().addAll(colIzq, colDer);

        filaInferior.add(crearBloqueCategorias(restaurante), 0, 0);
        filaInferior.add(crearBloquePedidos(restaurante), 1, 0);

        getChildren().addAll(bannerHero, filaResumen, filaInferior);
    }

    // =====================================
    // BANNER CON COLLAGE DEL MENÚ
    // =====================================

    private StackPane crearBannerHero() {
        StackPane contenedor = new StackPane();
        contenedor.setPrefHeight(170);
        contenedor.setMaxHeight(170);
        contenedor.setMinWidth(0);
        contenedor.setMaxWidth(Double.MAX_VALUE);
        contenedor.setStyle(
            "-fx-background-color: #F3ECE1; "
            + "-fx-border-color: #C99B42; "
            + "-fx-border-width: 1.5; "
            + "-fx-border-radius: 14; "
            + "-fx-background-radius: 14;"
        );

        Image imgCollage = cargarImagenCollage();

        ImageView visor = new ImageView();
        visor.setFitHeight(170);
        visor.setPreserveRatio(false);
        visor.setSmooth(true);
        visor.fitWidthProperty().bind(contenedor.widthProperty());

        if (imgCollage != null) {
            visor.setImage(imgCollage);
        }

        Rectangle recorte = new Rectangle();
        recorte.setArcWidth(14);
        recorte.setArcHeight(14);
        recorte.widthProperty().bind(contenedor.widthProperty());
        recorte.heightProperty().bind(contenedor.heightProperty());
        contenedor.setClip(recorte);

        VBox capaTexto = new VBox(4);
        capaTexto.setAlignment(Pos.BOTTOM_LEFT);
        capaTexto.setPadding(new Insets(18, 24, 18, 24));
        capaTexto.setStyle(
            "-fx-background-color: linear-gradient(to right, rgba(35, 14, 10, 0.82) 35%, rgba(35, 14, 10, 0.14) 85%);"
        );

        Label etiquetaDorada = new Label("PANEL ADMINISTRATIVO");
        etiquetaDorada.setStyle(
            "-fx-text-fill: #F2BC45; "
            + "-fx-font-size: 10px; "
            + "-fx-font-weight: bold;"
        );

        Label titulo = new Label("Panel de Control — Antojados");
        titulo.setStyle(
            "-fx-font-family: 'Spicy Sauce', 'Segoe UI', sans-serif; "
            + "-fx-font-size: 24px; "
            + "-fx-font-weight: bold; "
            + "-fx-text-fill: #FFFFFF;"
        );

        Label subtitulo = new Label("Gestión integral de carta, mesas, pedidos y clientes");
        subtitulo.setStyle("-fx-font-size: 12px; -fx-text-fill: #FAF6F0;");

        capaTexto.getChildren().addAll(etiquetaDorada, titulo, subtitulo);

        contenedor.getChildren().addAll(visor, capaTexto);
        return contenedor;
    }

    private Image cargarImagenCollage() {
        Image imagen = SelectorImagen.cargarImagenCompatible(RUTA_COLLAGE);
        if (imagen != null) {
            return imagen;
        }

        InputStream flujo = getClass().getResourceAsStream(RUTA_COLLAGE);
        if (flujo != null) {
            return new Image(flujo);
        }

        return null;
    }

    // =====================================
    // TARJETA DE MÉTRICA
    // =====================================

    private VBox crearTarjetaResumen(String titulo, String valor, String detalle, String icono) {
        VBox tarjeta = new VBox(5);
        tarjeta.getStyleClass().add("admin-tarjeta");
        tarjeta.setPadding(new Insets(14, 16, 14, 16));
        tarjeta.setMinWidth(0);
        tarjeta.setMaxWidth(Double.MAX_VALUE);

        HBox cabecera = new HBox(7);
        cabecera.setAlignment(Pos.CENTER_LEFT);

        Label lblIcono = new Label(icono);
        lblIcono.setStyle("-fx-font-size: 13px;");

        Label lblTitulo = new Label(titulo);
        lblTitulo.setStyle("-fx-font-size: 12px; -fx-text-fill: #6E5849; -fx-font-weight: bold;");

        cabecera.getChildren().addAll(lblIcono, lblTitulo);

        Label lblValor = new Label(valor);
        lblValor.setStyle("-fx-font-size: 19px; -fx-font-weight: bold; -fx-text-fill: #651A19;");

        Label lblDetalle = new Label(detalle);
        lblDetalle.setStyle("-fx-font-size: 11px; -fx-text-fill: #8C7765;");

        tarjeta.getChildren().addAll(cabecera, lblValor, lblDetalle);
        return tarjeta;
    }

    // =====================================
    // BLOQUE DE CATEGORÍAS
    // =====================================

    private VBox crearBloqueCategorias(Restaurante restaurante) {
        VBox tarjeta = new VBox(12);
        tarjeta.getStyleClass().add("admin-tarjeta");
        tarjeta.setPadding(new Insets(16));
        tarjeta.setMinWidth(0);
        tarjeta.setMaxWidth(Double.MAX_VALUE);

        Label lblTitulo = new Label("Categorías Destacadas");
        lblTitulo.getStyleClass().add("admin-subtitulo");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setMinWidth(0);

        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPercentWidth(50);
        col1.setMinWidth(0);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setPercentWidth(50);
        col2.setMinWidth(0);
        grid.getColumnConstraints().addAll(col1, col2);

        List<Categoria> categorias = restaurante.getMenu() != null
                ? restaurante.getMenu().consultarCategorias() : List.of();

        if (categorias.isEmpty()) {
            Label vacio = new Label("Aún no hay categorías creadas en la carta.");
            vacio.getStyleClass().add("admin-descripcion");
            grid.add(vacio, 0, 0, 2, 1);
        } else {
            int limite = Math.min(4, categorias.size());
            for (int i = 0; i < limite; i++) {
                Categoria cat = categorias.get(i);
                int cantidadPlatos = cat.consultarProductos() != null ? cat.consultarProductos().size() : 0;

                VBox item = new VBox(4);
                item.setPadding(new Insets(10, 12, 10, 12));
                item.setMinWidth(0);
                item.setMaxWidth(Double.MAX_VALUE);
                item.setStyle(
                    "-fx-background-color: #FAF6F0; "
                    + "-fx-border-color: #E6DDD0; "
                    + "-fx-border-radius: 10; "
                    + "-fx-background-radius: 10;"
                );

                Label nombre = new Label(cat.getNombre());
                nombre.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #1F1A17;");

                Label cant = new Label(cantidadPlatos + " platos");
                cant.setStyle("-fx-font-size: 11px; -fx-text-fill: #6E5849;");

                item.getChildren().addAll(nombre, cant);
                grid.add(item, i % 2, i / 2);
            }
        }

        tarjeta.getChildren().addAll(lblTitulo, grid);
        return tarjeta;
    }

    // =====================================
    // BLOQUE DE PEDIDOS RECIENTES
    // =====================================

    private VBox crearBloquePedidos(Restaurante restaurante) {
        VBox tarjeta = new VBox(12);
        tarjeta.getStyleClass().add("admin-tarjeta");
        tarjeta.setPadding(new Insets(16));
        tarjeta.setMinWidth(0);
        tarjeta.setMaxWidth(Double.MAX_VALUE);

        Label lblTitulo = new Label("Pedidos Recientes");
        lblTitulo.getStyleClass().add("admin-subtitulo");

        VBox lista = new VBox(8);
        lista.setMinWidth(0);
        List<Pedido> pedidos = restaurante.getPedidos() != null
                ? restaurante.getPedidos() : List.of();

        if (pedidos.isEmpty()) {
            Label vacio = new Label("No hay pedidos registrados todavía.");
            vacio.getStyleClass().add("admin-descripcion");
            lista.getChildren().add(vacio);
        } else {
            int limite = Math.min(4, pedidos.size());
            for (int i = pedidos.size() - 1; i >= pedidos.size() - limite; i--) {
                Pedido p = pedidos.get(i);
                HBox fila = new HBox(10);
                fila.setAlignment(Pos.CENTER_LEFT);
                fila.setPadding(new Insets(8, 10, 8, 10));
                fila.setStyle("-fx-border-color: transparent transparent #F2ECE1 transparent;");

                Label lblCodigo = new Label("#" + p.getCodigo());
                lblCodigo.setStyle("-fx-font-weight: bold; -fx-text-fill: #1F1A17;");

                Label lblFecha = new Label(p.getFecha() != null ? p.getFecha().toString() : "Pedido");
                lblFecha.setStyle("-fx-text-fill: #6E5849;");

                Region esp = new Region();
                HBox.setHgrow(esp, Priority.ALWAYS);

                Label lblEstado = new Label(p.getEstado() != null ? p.getEstado().toString() : "Activo");
                lblEstado.setStyle(
                    "-fx-background-color: #FBECE8; "
                    + "-fx-text-fill: #B92620; "
                    + "-fx-font-size: 11px; "
                    + "-fx-font-weight: bold; "
                    + "-fx-padding: 3 8; "
                    + "-fx-background-radius: 6;"
                );

                fila.getChildren().addAll(lblCodigo, lblFecha, esp, lblEstado);
                lista.getChildren().add(fila);
            }
        }

        tarjeta.getChildren().addAll(lblTitulo, lista);
        return tarjeta;
    }
}