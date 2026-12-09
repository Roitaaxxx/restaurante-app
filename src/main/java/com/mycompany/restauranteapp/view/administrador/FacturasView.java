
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
import java.io.InputStream;
import java.time.format.DateTimeFormatter;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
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

        setSpacing(18);
        setPadding(new Insets(24, 32, 32, 32));
        setMinWidth(0);
        setMaxWidth(Double.MAX_VALUE);
        setStyle("-fx-background-color: #FAF6F0;");

        construirEncabezado();
        construirTabla();
        construirVistaPrevia();
        cargarFacturasDePedidosCerrados();
    }

    private void construirEncabezado() {
        VBox textos = new VBox(3);
        Label titulo = new Label("Gestión de facturas");
        titulo.getStyleClass().add("admin-titulo-principal");

        Label descripcion = new Label("Consulta las facturas de pedidos cerrados y genera su comprobante en PDF.");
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

    private void construirTabla() {
        Label tituloTabla = new Label("Facturas generadas (pedidos cerrados)");
        tituloTabla.getStyleClass().add("admin-subtitulo");

        Button btnGenerarPdf = new Button("Generar PDF");
        btnGenerarPdf.getStyleClass().add("admin-boton-principal");
        btnGenerarPdf.setOnAction(e -> exportarPdf());

        Button btnActualizar = new Button("Actualizar lista");
        btnActualizar.setStyle("-fx-background-color: #C99B42; -fx-text-fill: #1F1A17; -fx-font-weight: bold; -fx-background-radius: 10; -fx-padding: 10 18; -fx-cursor: hand;");
        btnActualizar.setOnAction(e -> cargarFacturasDePedidosCerrados());

        Region esp = new Region();
        HBox.setHgrow(esp, Priority.ALWAYS);

        HBox barraSuperior = new HBox(10, tituloTabla, esp, btnGenerarPdf, btnActualizar);
        barraSuperior.setAlignment(Pos.CENTER_LEFT);

        tablaFacturas = new TableView<>(datosTabla);
        tablaFacturas.setPrefHeight(250);
        tablaFacturas.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Factura, Number> colNumero = new TableColumn<>("Factura #");
        colNumero.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().getNumero()));

        TableColumn<Factura, String> colFecha = new TableColumn<>("Fecha emisión");
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        colFecha.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getFecha() != null ? cell.getValue().getFecha().format(fmt) : ""
        ));

        TableColumn<Factura, Number> colPedido = new TableColumn<>("Pedido #");
        colPedido.setCellValueFactory(cell -> new SimpleIntegerProperty(
                cell.getValue().getPedido() != null ? cell.getValue().getPedido().getCodigo() : 0
        ));

        TableColumn<Factura, String> colTipo = new TableColumn<>("Modalidad");
        colTipo.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getPedido() != null ? cell.getValue().getPedido().getClass().getSimpleName() : ""
        ));

        TableColumn<Factura, Number> colTotal = new TableColumn<>("Total pagado");
        colTotal.setCellValueFactory(cell -> new SimpleDoubleProperty(
                cell.getValue().getPedido() != null
                        ? cell.getValue().getPedido().calcularTotal(gestionDescuento)
                        : 0.0
        ));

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
        tarjetaTabla.setPadding(new Insets(20, 24, 20, 24));

        getChildren().add(tarjetaTabla);
    }

    private void construirVistaPrevia() {
        Label tituloPrev = new Label("Detalle de factura seleccionada");
        tituloPrev.getStyleClass().add("admin-subtitulo");

        areaVistaPrevia = new TextArea();
        areaVistaPrevia.setEditable(false);
        areaVistaPrevia.setPrefHeight(130);
        areaVistaPrevia.setPromptText("Selecciona una factura de la tabla para previsualizar su contenido.");
        areaVistaPrevia.setStyle("-fx-control-inner-background: #FAF6F0; -fx-text-fill: #1F1A17;");

        VBox tarjetaPrev = new VBox(10, tituloPrev, areaVistaPrevia);
        tarjetaPrev.getStyleClass().add("admin-tarjeta");
        tarjetaPrev.setPadding(new Insets(20, 24, 20, 24));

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