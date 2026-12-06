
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
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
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

        setSpacing(20);
        setPadding(new Insets(40));

        construirEncabezado();
        construirTablaYAcciones();
        construirDetalle();
    }

    private void construirEncabezado() {
        Label titulo = new Label("Gestión de pedidos");
        titulo.getStyleClass().add("admin-titulo-principal");

        Label descripcion = new Label("Supervisa los pedidos activos y cerrados, consulta sus productos y totales.");
        descripcion.getStyleClass().add("admin-descripcion");

        getChildren().addAll(titulo, descripcion);
    }

    private void construirTablaYAcciones() {
        Label tituloTabla = new Label("Pedidos registrados");
        tituloTabla.getStyleClass().add("admin-subtitulo");

        comboFiltroEstado = new ComboBox<>();
        comboFiltroEstado.getItems().addAll("Todos", "ABIERTO", "CERRADO");
        comboFiltroEstado.setValue("Todos");
        comboFiltroEstado.setOnAction(e -> filtrarPorEstado());

        Button btnCerrarPedido = new Button("Cerrar pedido seleccionado");
        btnCerrarPedido.getStyleClass().add("admin-boton-principal");
        btnCerrarPedido.setOnAction(e -> cerrarPedidoSeleccionado());

        Button btnEliminar = new Button("Eliminar");
        btnEliminar.getStyleClass().add("admin-boton-secundario");
        btnEliminar.setOnAction(e -> eliminarPedido());

        HBox barraSuperior = new HBox(12, tituloTabla, comboFiltroEstado, btnCerrarPedido, btnEliminar);

        tablaPedidos = new TableView<>(datosTabla);
        tablaPedidos.setPrefHeight(260);

        TableColumn<Pedido, Integer> colCodigo = new TableColumn<>("Código");
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colCodigo.setPrefWidth(90);

        TableColumn<Pedido, String> colTipo = new TableColumn<>("Tipo");
        colTipo.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getClass().getSimpleName()
        ));
        colTipo.setPrefWidth(150);

        TableColumn<Pedido, Number> colItems = new TableColumn<>("Productos");
        colItems.setCellValueFactory(cell -> new SimpleIntegerProperty(
                cell.getValue().getDetalles() != null ? cell.getValue().getDetalles().size() : 0
        ));
        colItems.setPrefWidth(100);

        TableColumn<Pedido, Number> colSubtotal = new TableColumn<>("Subtotal");
        colSubtotal.setCellValueFactory(cell -> new SimpleDoubleProperty(
                cell.getValue().calcularSubtotal()
        ));
        colSubtotal.setPrefWidth(120);

        TableColumn<Pedido, Number> colTotal = new TableColumn<>("Total");
        colTotal.setCellValueFactory(cell -> new SimpleDoubleProperty(
                cell.getValue().calcularTotal(gestionDescuento)
        ));
        colTotal.setPrefWidth(120);

        TableColumn<Pedido, EstadoPedido> colEstado = new TableColumn<>("Estado");
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colEstado.setPrefWidth(110);

        tablaPedidos.getColumns().addAll(colCodigo, colTipo, colItems, colSubtotal, colTotal, colEstado);

        tablaPedidos.getSelectionModel().selectedItemProperty().addListener((obs, ant, sel) -> {
            pedidoSeleccionado = sel;
            mostrarDetallePedido(sel);
        });

        VBox tarjetaTabla = new VBox(12, barraSuperior, tablaPedidos);
        tarjetaTabla.getStyleClass().add("admin-tarjeta");
        tarjetaTabla.setPadding(new Insets(22));

        getChildren().add(tarjetaTabla);
    }

    private void construirDetalle() {
        Label tituloDetalle = new Label("Detalle del pedido seleccionado");
        tituloDetalle.getStyleClass().add("admin-subtitulo");

        areaDetalle = new TextArea();
        areaDetalle.setEditable(false);
        areaDetalle.setPrefHeight(130);
        areaDetalle.setPromptText("Selecciona un pedido de la tabla para ver sus productos, cantidades y subtotales.");

        VBox tarjetaDetalle = new VBox(10, tituloDetalle, areaDetalle);
        tarjetaDetalle.getStyleClass().add("admin-tarjeta");
        tarjetaDetalle.setPadding(new Insets(22));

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