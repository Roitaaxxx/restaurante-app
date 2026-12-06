
/**
 *
 * @author johan
 */
package com.mycompany.restauranteapp.view.administrador;

import com.mycompany.restauranteapp.model.EstadoPedido;
import com.mycompany.restauranteapp.model.Factura;
import com.mycompany.restauranteapp.model.GestionDescuento;
import com.mycompany.restauranteapp.model.Pedido;
import com.mycompany.restauranteapp.model.Restaurante;
import java.io.File;
import java.time.format.DateTimeFormatter;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class FacturasView extends VBox {

    private final Restaurante restaurante;
    private final GestionDescuento gestionDescuento;
    private final ObservableList<Factura> datosTabla;

    private TableView<Factura> tablaFacturas;
    private TextArea areaVistaPrevia;
    private Factura facturaSeleccionada;

    public FacturasView(Restaurante restaurante) {
        this.restaurante = restaurante;
        if (restaurante.getGestionDescuentos() == null) {
            restaurante.setGestionDescuentos(new GestionDescuento());
        }
        this.gestionDescuento = restaurante.getGestionDescuentos();
        this.datosTabla = FXCollections.observableArrayList();

        setSpacing(20);
        setPadding(new Insets(40));

        construirEncabezado();
        construirTabla();
        construirVistaPrevia();
        cargarFacturasDePedidosCerrados();
    }

    private void construirEncabezado() {
        Label titulo = new Label("Gestión de facturas");
        titulo.getStyleClass().add("admin-titulo-principal");

        Label descripcion = new Label("Consulta las facturas de pedidos cerrados y genera su comprobante en PDF.");
        descripcion.getStyleClass().add("admin-descripcion");

        getChildren().addAll(titulo, descripcion);
    }

    private void construirTabla() {
        Label tituloTabla = new Label("Facturas generadas (pedidos cerrados)");
        tituloTabla.getStyleClass().add("admin-subtitulo");

        Button btnGenerarPdf = new Button("Generar PDF");
        btnGenerarPdf.getStyleClass().add("admin-boton-principal");
        btnGenerarPdf.setOnAction(e -> exportarPdf());

        Button btnActualizar = new Button("Actualizar lista");
        btnActualizar.getStyleClass().add("admin-boton-secundario");
        btnActualizar.setOnAction(e -> cargarFacturasDePedidosCerrados());

        HBox barraSuperior = new HBox(12, tituloTabla, btnGenerarPdf, btnActualizar);

        tablaFacturas = new TableView<>(datosTabla);
        tablaFacturas.setPrefHeight(260);

        TableColumn<Factura, Number> colNumero = new TableColumn<>("Factura #");
        colNumero.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().getNumero()));
        colNumero.setPrefWidth(100);

        TableColumn<Factura, String> colFecha = new TableColumn<>("Fecha emisión");
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        colFecha.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getFecha() != null ? cell.getValue().getFecha().format(fmt) : ""
        ));
        colFecha.setPrefWidth(160);

        TableColumn<Factura, Number> colPedido = new TableColumn<>("Pedido #");
        colPedido.setCellValueFactory(cell -> new SimpleIntegerProperty(
                cell.getValue().getPedido() != null ? cell.getValue().getPedido().getCodigo() : 0
        ));
        colPedido.setPrefWidth(100);

        TableColumn<Factura, String> colTipo = new TableColumn<>("Modalidad");
        colTipo.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getPedido() != null ? cell.getValue().getPedido().getClass().getSimpleName() : ""
        ));
        colTipo.setPrefWidth(150);

        TableColumn<Factura, Number> colTotal = new TableColumn<>("Total pagado");
        colTotal.setCellValueFactory(cell -> new SimpleDoubleProperty(
                cell.getValue().getPedido() != null
                        ? cell.getValue().getPedido().calcularTotal(gestionDescuento)
                        : 0.0
        ));
        colTotal.setPrefWidth(140);

        tablaFacturas.getColumns().addAll(colNumero, colFecha, colPedido, colTipo, colTotal);

        tablaFacturas.getSelectionModel().selectedItemProperty().addListener((obs, ant, sel) -> {
            facturaSeleccionada = sel;
            if (sel != null) {
                areaVistaPrevia.setText(sel.toString()
                        + "\nTotal cobrado: $" + sel.getPedido().calcularTotal(gestionDescuento));
            } else {
                areaVistaPrevia.clear();
            }
        });

        VBox tarjetaTabla = new VBox(12, barraSuperior, tablaFacturas);
        tarjetaTabla.getStyleClass().add("admin-tarjeta");
        tarjetaTabla.setPadding(new Insets(22));

        getChildren().add(tarjetaTabla);
    }

    private void construirVistaPrevia() {
        Label tituloPrev = new Label("Detalle de factura seleccionada");
        tituloPrev.getStyleClass().add("admin-subtitulo");

        areaVistaPrevia = new TextArea();
        areaVistaPrevia.setEditable(false);
        areaVistaPrevia.setPrefHeight(140);
        areaVistaPrevia.setPromptText("Selecciona una factura de la tabla para previsualizar su contenido.");

        VBox tarjetaPrev = new VBox(10, tituloPrev, areaVistaPrevia);
        tarjetaPrev.getStyleClass().add("admin-tarjeta");
        tarjetaPrev.setPadding(new Insets(22));

        getChildren().add(tarjetaPrev);
    }

    private void cargarFacturasDePedidosCerrados() {
        datosTabla.clear();
        int consecutivo = 1001;
        for (Pedido p : restaurante.getPedidos()) {
            if (p.getEstado() == EstadoPedido.CERRADO) {
                datosTabla.add(new Factura(consecutivo++, p));
            }
        }
    }

    private void exportarPdf() {
        if (facturaSeleccionada == null) {
            mostrarMensaje("Selecciona una factura de la tabla para generar su PDF.");
            return;
        }
        facturaSeleccionada.generarPDF();
        File archivo = new File("Factura_" + facturaSeleccionada.getNumero() + ".pdf");
        if (archivo.exists()) {
            mostrarMensaje("PDF generado correctamente en:\n" + archivo.getAbsolutePath());
        } else {
            mostrarMensaje("No se pudo verificar el archivo PDF generado.");
        }
    }

    private void mostrarMensaje(String msg) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("Facturas");
        alerta.setHeaderText(null);
        alerta.setContentText(msg);
        alerta.showAndWait();
    }
}