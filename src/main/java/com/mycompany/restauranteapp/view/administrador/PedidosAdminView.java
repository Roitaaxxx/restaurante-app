package com.mycompany.restauranteapp.view.administrador;

import com.mycompany.restauranteapp.model.ArchivoPersistencia;
import com.mycompany.restauranteapp.model.DetallePedido;
import com.mycompany.restauranteapp.model.EstadoPedido;
import com.mycompany.restauranteapp.model.GestionDescuento;
import com.mycompany.restauranteapp.model.Pedido;
import com.mycompany.restauranteapp.model.Restaurante;
import java.util.List;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;

/**
 * Vista administrativa para supervisar comandas, filtrar pedidos por estado y cerrar cuentas.
 *
 * <p>Intención: Consolidar el flujo de órdenes ({@code PedidoMesa}, {@code PedidoDomicilio},
 * {@code PedidoRecoger}) en una vista maestro-detalle que permite filtrar por estado
 * ({@code ABIERTO}/{@code CERRADO}), inspeccionar el desglose de productos con descuentos
 * aplicados mediante {@code GestionDescuento} y ejecutar el cierre de pedidos en curso.</p>
 */
public class PedidosAdminView extends VBox {

    private final Restaurante restaurante;
    private final ArchivoPersistencia persistencia;
    private final GestionDescuento gestionDescuento;
    private final ObservableList<Pedido> datosTabla;

    private Label lblAbiertosVal;
    private Label lblCerradosVal;
    private Label lblRecaudoVal;

    private TableView<Pedido> tablaPedidos;
    private ComboBox<String> comboFiltroEstado;
    private Label lblCodigoDetalle;
    private TextArea areaDetalle;
    private Button btnCerrarPedido;

    private Pedido pedidoSeleccionado = null;

    private static final String SVG_ELIMINAR = "M6 19c0 1.1.9 2 2 2h8c1.1 0 2-.9 2-2V7H6v12zM19 4h-3.5l-1-1h-5l-1 1H5v2h14V4z";

    public PedidosAdminView(Restaurante restaurante, ArchivoPersistencia persistencia) {
        this.restaurante = restaurante;
        this.persistencia = persistencia;

        if (restaurante.getGestionDescuentos() == null) {
            restaurante.setGestionDescuentos(new GestionDescuento());
        }
        this.gestionDescuento = restaurante.getGestionDescuentos();
        this.datosTabla = FXCollections.observableArrayList(restaurante.getPedidos());

        setSpacing(16);
        setPadding(new Insets(14, 24, 24, 24));
        setMinWidth(0);
        setMaxWidth(Double.MAX_VALUE);
        setStyle("-fx-background-color: #FAF6F0;");

        construirCabeceraYMetricas();

        // Cuerpo en 2 columnas: Tabla de Pedidos (64%) y Comanda/Ticket (36%)
        GridPane cuerpo = new GridPane();
        cuerpo.setHgap(16);
        cuerpo.setMinWidth(0);
        cuerpo.setMaxWidth(Double.MAX_VALUE);
        VBox.setVgrow(cuerpo, Priority.ALWAYS);

        ColumnConstraints colIzq = new ColumnConstraints();
        colIzq.setPercentWidth(64);
        colIzq.setMinWidth(0);

        ColumnConstraints colDer = new ColumnConstraints();
        colDer.setPercentWidth(36);
        colDer.setMinWidth(0);

        cuerpo.getColumnConstraints().addAll(colIzq, colDer);
        cuerpo.add(construirPanelTabla(), 0, 0);
        cuerpo.add(construirPanelComanda(), 1, 0);

        getChildren().add(cuerpo);
        actualizarMetricas();
    }

    private void construirCabeceraYMetricas() {
        VBox textos = new VBox(4);
        Label titulo = new Label("Gestión de Pedidos");
        titulo.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #2B1E16;");

        Label descripcion = new Label("Supervisa comandas en curso, cierra cuentas y revisa el detalle de consumo");
        descripcion.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 12.5px; -fx-text-fill: #6E5849;");
        textos.getChildren().addAll(titulo, descripcion);

        Region espaciador = new Region();
        HBox.setHgrow(espaciador, Priority.ALWAYS);

        HBox kpis = new HBox(12);
        kpis.setAlignment(Pos.CENTER_RIGHT);

        lblAbiertosVal = new Label("0 Abiertos");
        lblAbiertosVal.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #B92620;");
        kpis.getChildren().add(crearTarjetaKpi("En Preparación", lblAbiertosVal));

        lblCerradosVal = new Label("0 Cerrados");
        lblCerradosVal.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #1E7E3E;");
        kpis.getChildren().add(crearTarjetaKpi("Completados", lblCerradosVal));

        lblRecaudoVal = new Label("$0");
        kpis.getChildren().add(crearTarjetaKpi("Total Facturado", lblRecaudoVal));

        HBox filaArriba = new HBox(textos, espaciador, kpis);
        filaArriba.setAlignment(Pos.CENTER_LEFT);
        getChildren().add(filaArriba);
    }

    private VBox crearTarjetaKpi(String etiqueta, Label valor) {
        VBox tarjeta = new VBox(3);
        tarjeta.setPrefWidth(135);
        tarjeta.setPadding(new Insets(8, 12, 10, 12));
        tarjeta.setStyle(
            "-fx-background-color: #FFFFFF; "
            + "-fx-border-color: #B92620 #E6DDD0 #E6DDD0 #E6DDD0; "
            + "-fx-border-width: 3 1 1 1; "
            + "-fx-border-radius: 8; "
            + "-fx-background-radius: 8; "
            + "-fx-effect: dropshadow(gaussian, rgba(35, 20, 10, 0.03), 6, 0, 0, 1);"
        );

        Label lblEtiqueta = new Label(etiqueta);
        lblEtiqueta.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 11px; -fx-text-fill: #6E5849;");

        if (!valor.getStyle().contains("-fx-font-size")) {
            valor.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2B1E16;");
        }

        tarjeta.getChildren().addAll(lblEtiqueta, valor);
        return tarjeta;
    }

    private VBox construirPanelTabla() {
        VBox tarjeta = new VBox(12);
        tarjeta.setPadding(new Insets(16, 18, 18, 18));
        tarjeta.setStyle(
            "-fx-background-color: #FFFFFF; "
            + "-fx-border-color: #E6DDD0; "
            + "-fx-border-width: 1; "
            + "-fx-border-radius: 10; "
            + "-fx-background-radius: 10; "
            + "-fx-effect: dropshadow(gaussian, rgba(35, 20, 10, 0.04), 8, 0, 0, 2);"
        );

        VBox titulos = new VBox(2);
        Label tituloTabla = new Label("Pedidos registrados");
        tituloTabla.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #2B1E16;");
        Label subtituloTabla = new Label("Haz clic en un pedido para ver su comanda");
        subtituloTabla.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 12px; -fx-text-fill: #7C6A5B;");
        titulos.getChildren().addAll(tituloTabla, subtituloTabla);

        comboFiltroEstado = new ComboBox<>();
        comboFiltroEstado.getItems().addAll("Todos", "ABIERTO", "CERRADO");
        comboFiltroEstado.setValue("Todos");
        comboFiltroEstado.setPrefWidth(130);
        comboFiltroEstado.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 12.5px; -fx-background-radius: 6; -fx-border-color: #DCD3C6; -fx-border-radius: 6; -fx-background-color: #FAF6F0;");
        comboFiltroEstado.setOnAction(e -> filtrarPorEstado());

        Region esp = new Region();
        HBox.setHgrow(esp, Priority.ALWAYS);

        HBox barraSuperior = new HBox(10, titulos, esp, comboFiltroEstado);
        barraSuperior.setAlignment(Pos.CENTER_LEFT);

        tablaPedidos = new TableView<>(datosTabla);
        VBox.setVgrow(tablaPedidos, Priority.ALWAYS);
        tablaPedidos.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Pedido, String> colCodigo = new TableColumn<>("ID");
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty("#" + c.getValue().getCodigo()));
        colCodigo.setMaxWidth(65);
        colCodigo.setStyle("-fx-font-weight: bold;");

        TableColumn<Pedido, String> colTipo = new TableColumn<>("Modalidad");
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getClass().getSimpleName().replace("Pedido", "")
        ));

        TableColumn<Pedido, String> colItems = new TableColumn<>("Items");
        colItems.setCellValueFactory(c -> new SimpleStringProperty(
                (c.getValue().getDetalles() != null ? c.getValue().getDetalles().size() : 0) + " prod."
        ));

        TableColumn<Pedido, String> colTotal = new TableColumn<>("Total");
        colTotal.setCellValueFactory(c -> new SimpleStringProperty(
                String.format("$%,.0f", c.getValue().calcularTotal(gestionDescuento))
        ));
        colTotal.setStyle("-fx-font-weight: bold;");

        TableColumn<Pedido, EstadoPedido> colEstado = new TableColumn<>("Estado");
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colEstado.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(EstadoPedido item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    boolean abierto = item == EstadoPedido.ABIERTO;
                    Label pill = new Label(abierto ? "En Preparación" : "Cerrado");
                    pill.setStyle(
                        (abierto
                            ? "-fx-background-color: #FBEAE8; -fx-text-fill: #B92620;"
                            : "-fx-background-color: #E2F3E8; -fx-text-fill: #1E7E3E;")
                        + " -fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 3 9; -fx-background-radius: 6;"
                    );
                    setGraphic(pill);
                }
            }
        });

        TableColumn<Pedido, Pedido> colAcciones = new TableColumn<>("");
        colAcciones.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue()));
        colAcciones.setMaxWidth(45);
        colAcciones.setMinWidth(45);
        colAcciones.setCellFactory(col -> new TableCell<>() {
            private final Button btnDel = new Button("", crearIconoSvg(SVG_ELIMINAR, 13, "#B92620"));
            {
                btnDel.setStyle("-fx-background-color: transparent; -fx-padding: 4; -fx-cursor: hand;");
                btnDel.setOnAction(e -> { if (getItem() != null) confirmarEliminar(getItem()); });
            }
            @Override
            protected void updateItem(Pedido item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty || item == null ? null : btnDel);
            }
        });

        tablaPedidos.getColumns().addAll(colCodigo, colTipo, colItems, colTotal, colEstado, colAcciones);
        tablaPedidos.getSelectionModel().selectedItemProperty().addListener((obs, ant, sel) -> {
            pedidoSeleccionado = sel;
            mostrarDetallePedido(sel);
        });

        tarjeta.getChildren().addAll(barraSuperior, tablaPedidos);
        return tarjeta;
    }

    private VBox construirPanelComanda() {
        VBox tarjeta = new VBox(12);
        tarjeta.setPadding(new Insets(16, 18, 18, 18));
        tarjeta.setStyle(
            "-fx-background-color: #FFFFFF; "
            + "-fx-border-color: #B92620 #E6DDD0 #E6DDD0 #E6DDD0; "
            + "-fx-border-width: 3 1 1 1; "
            + "-fx-border-radius: 10; "
            + "-fx-background-radius: 10; "
            + "-fx-effect: dropshadow(gaussian, rgba(35, 20, 10, 0.04), 8, 0, 0, 2);"
        );

        lblCodigoDetalle = new Label("Comanda del pedido");
        lblCodigoDetalle.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 14.5px; -fx-font-weight: bold; -fx-text-fill: #2B1E16;");

        areaDetalle = new TextArea();
        areaDetalle.setEditable(false);
        areaDetalle.setWrapText(true);
        VBox.setVgrow(areaDetalle, Priority.ALWAYS);
        areaDetalle.setPromptText("Selecciona un pedido de la tabla izquierda para visualizar sus productos, cantidades y desglose de totales.");
        areaDetalle.setStyle("-fx-control-inner-background: #FAF6F0; -fx-font-family: 'Consolas', 'Segoe UI', monospace; -fx-font-size: 12px; -fx-text-fill: #2B1E16; -fx-border-color: #E6DDD0; -fx-border-radius: 6;");

        btnCerrarPedido = new Button("Cerrar y facturar pedido");
        btnCerrarPedido.setMaxWidth(Double.MAX_VALUE);
        btnCerrarPedido.setDisable(true);
        btnCerrarPedido.setStyle("-fx-background-color: #B92620; -fx-text-fill: #FFFFFF; -fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 13px; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 10; -fx-cursor: hand;");
        btnCerrarPedido.setOnAction(e -> cerrarPedidoSeleccionado());

        tarjeta.getChildren().addAll(lblCodigoDetalle, areaDetalle, btnCerrarPedido);
        return tarjeta;
    }

    /**
     * Formatea la comanda en texto monoespaciado mostrando modalidad, estado,
     * líneas de productos y el resumen financiero con descuentos aplicados.
     */
    private void mostrarDetallePedido(Pedido p) {
        if (p == null) {
            lblCodigoDetalle.setText("Comanda del pedido");
            areaDetalle.clear();
            btnCerrarPedido.setDisable(true);
            return;
        }
        lblCodigoDetalle.setText("Comanda Pedido #" + p.getCodigo());
        btnCerrarPedido.setDisable(p.getEstado() != EstadoPedido.ABIERTO);

        StringBuilder sb = new StringBuilder();
        sb.append("MODALIDAD : ").append(p.getClass().getSimpleName().replace("Pedido", "")).append("\n");
        sb.append("ESTADO    : ").append(p.getEstado()).append("\n");
        sb.append("------------------------------------\n");

        if (p.getDetalles() == null || p.getDetalles().isEmpty()) {
            sb.append("Sin productos registrados.\n");
        } else {
            for (DetallePedido d : p.getDetalles()) {
                String nombreProd = d.getProducto() != null ? d.getProducto().getNombre() : "Producto";
                sb.append(String.format("%dx %-18s $%,.0f\n", d.getCantidad(), nombreProd, d.calcularSubtotal()));
            }
            sb.append("------------------------------------\n");
            sb.append(String.format("Subtotal   : $%,.0f\n", p.calcularSubtotal()));
            sb.append(String.format("Descuento  : -$%,.0f\n", p.calcularDescuento(gestionDescuento)));
            sb.append(String.format("TOTAL      : $%,.0f COP", p.calcularTotal(gestionDescuento)));
        }
        areaDetalle.setText(sb.toString());
    }

    private void filtrarPorEstado() {
        String filtro = comboFiltroEstado.getValue();
        if (filtro == null || filtro.equals("Todos")) {
            datosTabla.setAll(restaurante.getPedidos());
            return;
        }
        datosTabla.clear();
        for (Pedido p : restaurante.getPedidos()) {
            if (p.getEstado() != null && p.getEstado().name().equals(filtro)) {
                datosTabla.add(p);
            }
        }
    }

    /**
     * Transiciona el pedido seleccionado a {@code EstadoPedido.CERRADO}, persiste los cambios
     * y actualiza los indicadores de recaudo.
     */
    private void cerrarPedidoSeleccionado() {
        if (pedidoSeleccionado == null) return;
        try {
            pedidoSeleccionado.cerrarPedido();
            tablaPedidos.refresh();
            mostrarDetallePedido(pedidoSeleccionado);
            actualizarMetricas();
            if (persistencia != null) persistencia.guardarDatos(restaurante);
            mostrarMensaje("Pedido #" + pedidoSeleccionado.getCodigo() + " cerrado correctamente.");
        } catch (IllegalStateException ex) {
            mostrarMensaje(ex.getMessage());
        }
    }

    private void confirmarEliminar(Pedido p) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Eliminar pedido");
        confirm.setHeaderText(null);
        confirm.setContentText("¿Eliminar el Pedido #" + p.getCodigo() + "?");
        confirm.showAndWait().ifPresent(res -> {
            if (res == ButtonType.OK) {
                restaurante.getPedidos().remove(p);
                datosTabla.remove(p);
                if (pedidoSeleccionado == p) {
                    pedidoSeleccionado = null;
                    mostrarDetallePedido(null);
                }
                actualizarMetricas();
                if (persistencia != null) persistencia.guardarDatos(restaurante);
            }
        });
    }

    private void actualizarMetricas() {
        List<Pedido> lista = restaurante.getPedidos();
        int abiertos = 0;
        int cerrados = 0;
        double total = 0;
        for (Pedido p : lista) {
            if (p.getEstado() == EstadoPedido.ABIERTO) abiertos++;
            else if (p.getEstado() == EstadoPedido.CERRADO) cerrados++;
            total += p.calcularTotal(gestionDescuento);
        }
        lblAbiertosVal.setText(abiertos + " Abiertos");
        lblCerradosVal.setText(cerrados + " Cerrados");
        lblRecaudoVal.setText(String.format("$%,.0f", total));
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

    private void mostrarMensaje(String msg) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("Pedidos");
        alerta.setHeaderText(null);
        alerta.setContentText(msg);
        alerta.showAndWait();
    }
}