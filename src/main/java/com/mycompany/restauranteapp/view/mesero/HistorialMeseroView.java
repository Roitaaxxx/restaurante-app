package com.mycompany.restauranteapp.view.mesero;

import com.mycompany.restauranteapp.model.ArchivoPersistencia;
import com.mycompany.restauranteapp.model.DetallePedido;
import com.mycompany.restauranteapp.model.EstadoPedido;
import com.mycompany.restauranteapp.model.GestionDescuento;
import com.mycompany.restauranteapp.model.Pedido;
import com.mycompany.restauranteapp.model.PedidoMesa;
import com.mycompany.restauranteapp.model.Restaurante;
import java.time.format.DateTimeFormatter;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Vista de consulta histórica de comandas atendidas en salón ({@code PedidoMesa}).
 *
 * <p>Intención: Mostrar al mesero el registro completo de órdenes de mesa con filtrado
 * por estado ({@code Todos los pedidos}, {@code Solo Cerrados}, {@code Solo Abiertos}),
 * resumiendo en cada fila los productos consumidos, la fecha formateada y el total calculado
 * con descuentos vigentes.</p>
 */
public class HistorialMeseroView extends VBox {

    private final Restaurante restaurante;
    private TableView<PedidoMesa> tablaHistorial;
    private ComboBox<String> comboFiltro;

    public HistorialMeseroView(Restaurante restaurante, ArchivoPersistencia persistencia) {
        this.restaurante = restaurante;

        setSpacing(18);
        setPadding(new Insets(18, 26, 26, 26));
        setStyle("-fx-background-color: #FAF6F0;");

        VBox textos = new VBox(4);
        Label titulo = new Label("Historial de Pedidos en Salón");
        titulo.getStyleClass().add("admin-titulo-principal");

        Label descripcion = new Label("Consulta todos los pedidos de mesa registrados (abiertos, en preparación y cerrados).");
        descripcion.getStyleClass().add("admin-descripcion");
        textos.getChildren().addAll(titulo, descripcion);

        Region esp = new Region();
        HBox.setHgrow(esp, Priority.ALWAYS);

        comboFiltro = new ComboBox<>();
        comboFiltro.getItems().addAll("Todos los pedidos", "Solo Cerrados", "Solo Abiertos");
        comboFiltro.getSelectionModel().selectFirst();
        comboFiltro.setOnAction(e -> cargarHistorial());

        Button btnRefrescar = new Button("Actualizar");
        btnRefrescar.getStyleClass().add("admin-boton-secundario");
        btnRefrescar.setOnAction(e -> cargarHistorial());

        HBox barraSuperior = new HBox(10, textos, esp, comboFiltro, btnRefrescar);
        barraSuperior.setAlignment(Pos.CENTER_LEFT);

        VBox tarjetaTabla = new VBox(12);
        tarjetaTabla.getStyleClass().add("admin-tarjeta");
        tarjetaTabla.setPadding(new Insets(16));

        tablaHistorial = new TableView<>();
        tablaHistorial.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tablaHistorial.setPrefHeight(380);
        tablaHistorial.setMinHeight(300);
        tablaHistorial.setMaxHeight(450);
        tablaHistorial.setPlaceholder(new Label("Aún no hay pedidos de mesa registrados."));

        TableColumn<PedidoMesa, String> colId = new TableColumn<>("Orden #");
        colId.setCellValueFactory(c -> new SimpleStringProperty("#" + c.getValue().getCodigo()));

        TableColumn<PedidoMesa, String> colMesa = new TableColumn<>("Mesa");
        colMesa.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getMesa() != null ? "Mesa #" + c.getValue().getMesa().getCodigo() : "Sin mesa"
        ));

        TableColumn<PedidoMesa, String> colDetalle = new TableColumn<>("Productos");
        colDetalle.setCellValueFactory(c -> {
            if (c.getValue().getDetalles() == null || c.getValue().getDetalles().isEmpty()) {
                return new SimpleStringProperty("Sin productos");
            }
            StringBuilder sb = new StringBuilder();
            for (DetallePedido d : c.getValue().getDetalles()) {
                if (d == null) continue;
                if (sb.length() > 0) sb.append(", ");
                String nomProd = (d.getProducto() != null && d.getProducto().getNombre() != null)
                        ? d.getProducto().getNombre() : "Producto";
                sb.append(d.getCantidad()).append("x ").append(nomProd);
            }
            return new SimpleStringProperty(sb.length() > 0 ? sb.toString() : "Sin productos");
        });

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        TableColumn<PedidoMesa, String> colFecha = new TableColumn<>("Fecha");
        colFecha.setCellValueFactory(c -> {
            try {
                return new SimpleStringProperty(
                        c.getValue().getFecha() != null ? c.getValue().getFecha().format(fmt) : "Hoy"
                );
            } catch (Exception ex) {
                return new SimpleStringProperty("Hoy");
            }
        });

        TableColumn<PedidoMesa, String> colEstado = new TableColumn<>("Estado");
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getEstado() != null ? c.getValue().getEstado().toString() : "ABIERTO"
        ));

        TableColumn<PedidoMesa, String> colTotal = new TableColumn<>("Total");
        colTotal.setCellValueFactory(c -> {
            try {
                GestionDescuento gd = (restaurante != null) ? restaurante.getGestionDescuentos() : null;
                double total = c.getValue().calcularTotal(gd);
                return new SimpleStringProperty(String.format("$%,.0f", total));
            } catch (Exception ex) {
                return new SimpleStringProperty("$0");
            }
        });

        tablaHistorial.getColumns().addAll(colId, colMesa, colDetalle, colFecha, colEstado, colTotal);

        cargarHistorial();

        tarjetaTabla.getChildren().add(tablaHistorial);
        getChildren().addAll(barraSuperior, tarjetaTabla);
    }

    /**
     * Filtra los pedidos de tipo {@code PedidoMesa} del restaurante según el criterio
     * seleccionado en el desplegable y actualiza las filas de la tabla.
     */
    private void cargarHistorial() {
        ObservableList<PedidoMesa> lista = FXCollections.observableArrayList();
        String filtro = comboFiltro.getValue();

        if (restaurante != null && restaurante.getPedidos() != null) {
            for (Pedido p : restaurante.getPedidos()) {
                if (p instanceof PedidoMesa) {
                    PedidoMesa pm = (PedidoMesa) p;
                    EstadoPedido est = pm.getEstado();
                    if ("Solo Cerrados".equals(filtro) && est != EstadoPedido.CERRADO) {
                        continue;
                    }
                    if ("Solo Abiertos".equals(filtro) && est == EstadoPedido.CERRADO) {
                        continue;
                    }
                    lista.add(pm);
                }
            }
        }
        tablaHistorial.setItems(lista);
    }
}