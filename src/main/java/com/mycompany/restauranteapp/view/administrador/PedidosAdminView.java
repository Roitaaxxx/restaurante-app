
/**
 *
 * @author johan
 */
package com.mycompany.restauranteapp.view.administrador;

import com.mycompany.restauranteapp.model.ArchivoPersistencia;
import com.mycompany.restauranteapp.model.DetallePedido;
import com.mycompany.restauranteapp.model.EstadoPedido;
import com.mycompany.restauranteapp.model.GestionDescuento;
import com.mycompany.restauranteapp.model.Pedido;
import com.mycompany.restauranteapp.model.Restaurante;
import java.io.InputStream;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class PedidosAdminView extends VBox {

    private final Restaurante restaurante;
    private final ArchivoPersistencia persistencia;
    private final GestionDescuento gestionDescuento;
    private final ObservableList<Pedido> datosTabla;

    private TableView<Pedido> tablaPedidos;
    private ComboBox<String> comboFiltroEstado;
    private TextArea areaDetalle;

    private Pedido pedidoSeleccionado;

    public PedidosAdminView(Restaurante restaurante, ArchivoPersistencia persistencia) {
        this.restaurante = restaurante;
        this.persistencia = persistencia;

        if (restaurante.getGestionDescuentos() == null) {
            restaurante.setGestionDescuentos(new GestionDescuento());
        }
        this.gestionDescuento = restaurante.getGestionDescuentos();
        this.datosTabla = FXCollections.observableArrayList(restaurante.getPedidos());

        setSpacing(18);
        setPadding(new Insets(24, 32, 32, 32));
        setMinWidth(0);
        setMaxWidth(Double.MAX_VALUE);
        setStyle("-fx-background-color: #FAF6F0;");

        construirEncabezado();
        construirTablaYAcciones();
        construirDetalle();
    }

    private void construirEncabezado() {
        VBox textos = new VBox(3);
        Label titulo = new Label("Gestión de pedidos");
        titulo.getStyleClass().add("admin-titulo-principal");

        Label descripcion = new Label("Supervisa los pedidos activos y cerrados, consulta sus productos y totales.");
        descripcion.getStyleClass().add("admin-descripcion");
        textos.getChildren().addAll(titulo, descripcion);

        Region espaciador = new Region();
        HBox.setHgrow(espaciador, Priority.ALWAYS);

        HBox cabecera = new HBox(14, textos, espaciador, crearInsigniaLogo());
        cabecera.setAlignment(Pos.CENTER_LEFT);
        cabecera.setPadding(new Insets(14, 18, 14, 18));
        cabecera.setStyle(
            "-fx-background-color: #F3ECE1; "
            + "-fx-border-color: #E6DDD0; "
            + "-fx-border-radius: 12; "
            + "-fx-background-radius: 12;"
        );

        getChildren().add(cabecera);
    }

    private HBox crearInsigniaLogo() {
        HBox badge = new HBox(8);
        badge.setAlignment(Pos.CENTER);
        badge.setPadding(new Insets(6, 12, 6, 12));
        badge.setStyle(
            "-fx-background-color: #FFFFFF; "
            + "-fx-border-color: #C99B42; "
            + "-fx-border-width: 1.2; "
            + "-fx-border-radius: 10; "
            + "-fx-background-radius: 10;"
        );

        InputStream flujo = getClass().getResourceAsStream("/com/mycompany/restauranteapp/images/logo-antojados.png");
        if (flujo != null) {
            ImageView visor = new ImageView(new Image(flujo));
            visor.setFitWidth(34);
            visor.setFitHeight(34);
            visor.setPreserveRatio(true);
            badge.getChildren().add(visor);
        }

        Label lbl = new Label("ANTOJADOS");
        lbl.setStyle("-fx-font-weight: bold; -fx-font-size: 11px; -fx-text-fill: #8C130D;");
        badge.getChildren().add(lbl);
        return badge;
    }

    private void construirTablaYAcciones() {
        Label tituloTabla = new Label("Pedidos registrados");
        tituloTabla.getStyleClass().add("admin-subtitulo");

        comboFiltroEstado = new ComboBox<>();
        comboFiltroEstado.getItems().addAll("Todos", "ABIERTO", "CERRADO");
        comboFiltroEstado.setValue("Todos");
        comboFiltroEstado.setPrefWidth(140);
        comboFiltroEstado.setOnAction(e -> filtrarPorEstado());

        Button btnCerrarPedido = new Button("Cerrar pedido seleccionado");
        btnCerrarPedido.getStyleClass().add("admin-boton-principal");
        btnCerrarPedido.setOnAction(e -> cerrarPedidoSeleccionado());

        Button btnEliminar = new Button("Eliminar");
        btnEliminar.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #8C130D; -fx-border-width: 1.2; -fx-text-fill: #8C130D; -fx-font-weight: bold; -fx-background-radius: 10; -fx-border-radius: 10; -fx-padding: 9 16; -fx-cursor: hand;");
        btnEliminar.setOnAction(e -> eliminarPedido());

        Region esp = new Region();
        HBox.setHgrow(esp, Priority.ALWAYS);

        HBox barraSuperior = new HBox(10, tituloTabla, esp, comboFiltroEstado, btnCerrarPedido, btnEliminar);
        barraSuperior.setAlignment(Pos.CENTER_LEFT);

        tablaPedidos = new TableView<>(datosTabla);
        tablaPedidos.setPrefHeight(250);
        tablaPedidos.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Pedido, Integer> colCodigo = new TableColumn<>("Código");
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));

        TableColumn<Pedido, String> colTipo = new TableColumn<>("Tipo");
        colTipo.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getClass().getSimpleName()
        ));

        TableColumn<Pedido, Number> colItems = new TableColumn<>("Productos");
        colItems.setCellValueFactory(cell -> new SimpleIntegerProperty(
                cell.getValue().getDetalles() != null ? cell.getValue().getDetalles().size() : 0
        ));

        TableColumn<Pedido, Number> colSubtotal = new TableColumn<>("Subtotal");
        colSubtotal.setCellValueFactory(cell -> new SimpleDoubleProperty(
                cell.getValue().calcularSubtotal()
        ));

        TableColumn<Pedido, Number> colTotal = new TableColumn<>("Total");
        colTotal.setCellValueFactory(cell -> new SimpleDoubleProperty(
                cell.getValue().calcularTotal(gestionDescuento)
        ));

        TableColumn<Pedido, EstadoPedido> colEstado = new TableColumn<>("Estado");
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));

        tablaPedidos.getColumns().addAll(colCodigo, colTipo, colItems, colSubtotal, colTotal, colEstado);

        tablaPedidos.getSelectionModel().selectedItemProperty().addListener((obs, ant, sel) -> {
            pedidoSeleccionado = sel;
            mostrarDetallePedido(sel);
        });

        VBox tarjetaTabla = new VBox(12, barraSuperior, tablaPedidos);
        tarjetaTabla.getStyleClass().add("admin-tarjeta");
        tarjetaTabla.setPadding(new Insets(20, 24, 20, 24));

        getChildren().add(tarjetaTabla);
    }

    private void construirDetalle() {
        Label tituloDetalle = new Label("Detalle del pedido seleccionado");
        tituloDetalle.getStyleClass().add("admin-subtitulo");

        areaDetalle = new TextArea();
        areaDetalle.setEditable(false);
        areaDetalle.setPrefHeight(130);
        areaDetalle.setPromptText("Selecciona un pedido de la tabla para ver sus productos, cantidades y subtotales.");
        areaDetalle.setStyle("-fx-control-inner-background: #FAF6F0; -fx-text-fill: #1F1A17;");

        VBox tarjetaDetalle = new VBox(10, tituloDetalle, areaDetalle);
        tarjetaDetalle.getStyleClass().add("admin-tarjeta");
        tarjetaDetalle.setPadding(new Insets(20, 24, 20, 24));

        getChildren().add(tarjetaDetalle);
    }

    private void mostrarDetallePedido(Pedido p) {
        if (p == null) {
            areaDetalle.clear();
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Pedido #").append(p.getCodigo())
          .append(" | Tipo: ").append(p.getClass().getSimpleName())
          .append(" | Estado: ").append(p.getEstado()).append("\n\n");

        if (p.getDetalles() == null || p.getDetalles().isEmpty()) {
            sb.append("Este pedido aún no tiene productos agregados.");
        } else {
            for (DetallePedido d : p.getDetalles()) {
                sb.append("• ")
                  .append(d.getProducto() != null ? d.getProducto().getNombre() : "Producto")
                  .append(" x").append(d.getCantidad())
                  .append(" — $").append(d.getPrecioUnitario())
                  .append(" (Subtotal: $").append(d.calcularSubtotal()).append(")\n");
            }
            sb.append("\nSubtotal: $").append(p.calcularSubtotal())
              .append(" | Descuento: $").append(p.calcularDescuento(gestionDescuento))
              .append(" | Total final: $").append(p.calcularTotal(gestionDescuento));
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

    private void cerrarPedidoSeleccionado() {
        if (pedidoSeleccionado == null) {
            mostrarMensaje("Selecciona un pedido de la tabla.");
            return;
        }
        try {
            pedidoSeleccionado.cerrarPedido();
            tablaPedidos.refresh();
            mostrarDetallePedido(pedidoSeleccionado);
            guardarCambios();
        } catch (IllegalStateException ex) {
            mostrarMensaje(ex.getMessage());
        }
    }

    private void eliminarPedido() {
        if (pedidoSeleccionado == null) {
            mostrarMensaje("Selecciona un pedido de la tabla.");
            return;
        }
        restaurante.getPedidos().remove(pedidoSeleccionado);
        datosTabla.remove(pedidoSeleccionado);
        areaDetalle.clear();
        pedidoSeleccionado = null;
        guardarCambios();
    }

    private void guardarCambios() {
        if (persistencia != null) {
            persistencia.guardarDatos(restaurante);
        }
    }

    private void mostrarMensaje(String msg) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("Pedidos");
        alerta.setHeaderText(null);
        alerta.setContentText(msg);
        alerta.showAndWait();
    }
}