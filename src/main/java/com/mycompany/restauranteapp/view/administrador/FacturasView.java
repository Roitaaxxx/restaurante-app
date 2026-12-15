package com.mycompany.restauranteapp.view.administrador;

import com.mycompany.restauranteapp.model.DetallePedido;
import com.mycompany.restauranteapp.model.EstadoPedido;
import com.mycompany.restauranteapp.model.Factura;
import com.mycompany.restauranteapp.model.GestionDescuento;
import com.mycompany.restauranteapp.model.Pedido;
import com.mycompany.restauranteapp.model.Restaurante;
import java.awt.Desktop;
import java.io.File;
import java.time.format.DateTimeFormatter;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

/**
 * Vista administrativa de auditoría contable y emisión de comprobantes PDF.
 *
 * <p>Intención: Consolidar todas las órdenes finalizadas ({@code EstadoPedido.CERRADO}),
 * calcular el recaudo total acumulado, renderizar una vista previa visual tipo recibo
 * oficial de caja y permitir su exportación e impresión inmediata en formato PDF
 * mediante {@code java.awt.Desktop}.</p>
 */
public class FacturasView extends VBox {

    private final Restaurante restaurante;
    private final GestionDescuento gestionDescuento;
    private final ObservableList<Factura> datosTabla;

    private Label lblTotalFacturasVal;
    private Label lblTotalIngresosVal;

    private TableView<Factura> tablaFacturas;
    private VBox hojaFactura;
    private Button btnGenerarPdf;
    private Factura facturaSeleccionada = null;

    public FacturasView(Restaurante restaurante) {
        this.restaurante = restaurante;
        if (restaurante.getGestionDescuentos() == null) {
            restaurante.setGestionDescuentos(new GestionDescuento());
        }
        this.gestionDescuento = restaurante.getGestionDescuentos();
        this.datosTabla = FXCollections.observableArrayList();

        setSpacing(16);
        setPadding(new Insets(14, 24, 24, 24));
        setMinWidth(0);
        setMaxWidth(Double.MAX_VALUE);
        setStyle("-fx-background-color: #FAF6F0;");

        construirCabeceraYMetricas();

        GridPane cuerpo = new GridPane();
        cuerpo.setHgap(16);
        cuerpo.setMinWidth(0);
        cuerpo.setMaxWidth(Double.MAX_VALUE);
        VBox.setVgrow(cuerpo, Priority.ALWAYS);

        ColumnConstraints colIzq = new ColumnConstraints();
        colIzq.setPercentWidth(58);
        colIzq.setMinWidth(0);

        ColumnConstraints colDer = new ColumnConstraints();
        colDer.setPercentWidth(42);
        colDer.setMinWidth(0);

        cuerpo.getColumnConstraints().addAll(colIzq, colDer);
        cuerpo.add(construirPanelTabla(), 0, 0);
        cuerpo.add(construirPanelComprobante(), 1, 0);

        getChildren().add(cuerpo);
        cargarFacturasDePedidosCerrados();
    }

    private void construirCabeceraYMetricas() {
        VBox textos = new VBox(4);
        Label titulo = new Label("Gestión de Facturas");
        titulo.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #2B1E16;");

        Label descripcion = new Label("Consulta los comprobantes detallados de pedidos cerrados y expórtalos en PDF");
        descripcion.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 12.5px; -fx-text-fill: #6E5849;");
        textos.getChildren().addAll(titulo, descripcion);

        Region espaciador = new Region();
        HBox.setHgrow(espaciador, Priority.ALWAYS);

        HBox kpis = new HBox(12);
        kpis.setAlignment(Pos.CENTER_RIGHT);

        lblTotalFacturasVal = new Label("0 Facturas");
        kpis.getChildren().add(crearTarjetaKpi("Emitidas", lblTotalFacturasVal));

        lblTotalIngresosVal = new Label("$0 COP");
        lblTotalIngresosVal.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #1E7E3E;");
        kpis.getChildren().add(crearTarjetaKpi("Recaudo Cerrado", lblTotalIngresosVal));

        HBox filaArriba = new HBox(textos, espaciador, kpis);
        filaArriba.setAlignment(Pos.CENTER_LEFT);
        getChildren().add(filaArriba);
    }

    private VBox crearTarjetaKpi(String etiqueta, Label valor) {
        VBox tarjeta = new VBox(3);
        tarjeta.setPrefWidth(155);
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
        Label tituloTabla = new Label("Facturas generadas");
        tituloTabla.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #2B1E16;");
        Label subtituloTabla = new Label("Haz clic en un registro para inspeccionar el recibo oficial");
        subtituloTabla.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 12px; -fx-text-fill: #7C6A5B;");
        titulos.getChildren().addAll(tituloTabla, subtituloTabla);

        Button btnActualizar = new Button("Refrescar");
        btnActualizar.setStyle("-fx-background-color: #FAF6F0; -fx-text-fill: #4A3C31; -fx-border-color: #DCD3C6; -fx-border-radius: 6; -fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 12px; -fx-font-weight: bold; -fx-background-radius: 6; -fx-padding: 6 12; -fx-cursor: hand;");
        btnActualizar.setOnAction(e -> cargarFacturasDePedidosCerrados());

        Region esp = new Region();
        HBox.setHgrow(esp, Priority.ALWAYS);

        HBox barraSuperior = new HBox(10, titulos, esp, btnActualizar);
        barraSuperior.setAlignment(Pos.CENTER_LEFT);

        tablaFacturas = new TableView<>(datosTabla);
        VBox.setVgrow(tablaFacturas, Priority.ALWAYS);
        tablaFacturas.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Factura, String> colNumero = new TableColumn<>("Factura #");
        colNumero.setCellValueFactory(c -> new SimpleStringProperty(String.format("FAC-%04d", c.getValue().getNumero())));
        colNumero.setStyle("-fx-font-weight: bold;");

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        TableColumn<Factura, String> colFecha = new TableColumn<>("Fecha emisión");
        colFecha.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getFecha() != null ? c.getValue().getFecha().format(fmt) : ""
        ));

        TableColumn<Factura, String> colPedido = new TableColumn<>("Orden");
        colPedido.setCellValueFactory(c -> new SimpleStringProperty(
                "#" + (c.getValue().getPedido() != null ? c.getValue().getPedido().getCodigo() : 0)
        ));

        TableColumn<Factura, String> colTipo = new TableColumn<>("Modalidad");
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getPedido() != null
                        ? c.getValue().getPedido().getClass().getSimpleName().replace("Pedido", "") : ""
        ));

        TableColumn<Factura, String> colTotal = new TableColumn<>("Total pagado");
        colTotal.setCellValueFactory(c -> new SimpleStringProperty(
                String.format("$%,.0f", c.getValue().getPedido() != null
                        ? c.getValue().getPedido().calcularTotal(gestionDescuento) : 0.0)
        ));
        colTotal.setStyle("-fx-font-weight: bold; -fx-text-fill: #1E7E3E;");

        tablaFacturas.getColumns().addAll(colNumero, colFecha, colPedido, colTipo, colTotal);
        tablaFacturas.getSelectionModel().selectedItemProperty().addListener((obs, ant, sel) -> {
            facturaSeleccionada = sel;
            if (sel != null) {
                renderizarHojaFactura(sel);
                btnGenerarPdf.setDisable(false);
            } else {
                mostrarPlaceholderFactura();
                btnGenerarPdf.setDisable(true);
            }
        });

        tarjeta.getChildren().addAll(barraSuperior, tablaFacturas);
        return tarjeta;
    }

    private VBox construirPanelComprobante() {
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

        hojaFactura = new VBox(10);
        hojaFactura.setPadding(new Insets(18, 18, 18, 18));
        hojaFactura.setStyle(
            "-fx-background-color: #FFFDF9; "
            + "-fx-border-color: #DCD3C6; "
            + "-fx-border-width: 1; "
            + "-fx-border-radius: 6; "
            + "-fx-background-radius: 6; "
            + "-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.05), 6, 0, 0, 2);"
        );

        ScrollPane scrollHoja = new ScrollPane(hojaFactura);
        scrollHoja.setFitToWidth(true);
        scrollHoja.setStyle("-fx-background: transparent; -fx-background-color: transparent; -fx-padding: 0;");
        VBox.setVgrow(scrollHoja, Priority.ALWAYS);

        mostrarPlaceholderFactura();

        btnGenerarPdf = new Button("Abrir y Guardar PDF");
        btnGenerarPdf.setMaxWidth(Double.MAX_VALUE);
        btnGenerarPdf.setDisable(true);
        btnGenerarPdf.setStyle("-fx-background-color: #B92620; -fx-text-fill: #FFFFFF; -fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 13px; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 10; -fx-cursor: hand;");
        btnGenerarPdf.setOnAction(e -> exportarPdf());
        HBox.setHgrow(btnGenerarPdf, Priority.ALWAYS);

        Button btnAbrirCarpeta = new Button("Carpeta");
        btnAbrirCarpeta.setStyle("-fx-background-color: #FAF6F0; -fx-text-fill: #4A3C31; -fx-border-color: #DCD3C6; -fx-border-radius: 8; -fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 12.5px; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 10 14; -fx-cursor: hand;");
        btnAbrirCarpeta.setOnAction(e -> abrirCarpetaFacturas());

        HBox barraAcciones = new HBox(8, btnGenerarPdf, btnAbrirCarpeta);
        barraAcciones.setAlignment(Pos.CENTER);

        tarjeta.getChildren().addAll(scrollHoja, barraAcciones);
        return tarjeta;
    }

    private void mostrarPlaceholderFactura() {
        hojaFactura.getChildren().clear();
        hojaFactura.setAlignment(Pos.CENTER);

        Label lblVacio = new Label("Selecciona una factura de la tabla\npara visualizar el comprobante oficial.");
        lblVacio.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 12.5px; -fx-text-fill: #8C7A6B; -fx-text-alignment: center;");
        hojaFactura.getChildren().add(lblVacio);
    }

    /**
     * Construye visualmente el comprobante tipo tirilla POS dentro de la tarjeta lateral,
     * desglosando ítems, subtotal, descuentos aplicados, IVA del 19% y cargos adicionales.
     */
    private void renderizarHojaFactura(Factura fac) {
        hojaFactura.getChildren().clear();
        hojaFactura.setAlignment(Pos.TOP_LEFT);

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy • HH:mm");

        VBox headerEmpresa = new VBox(2);
        headerEmpresa.setAlignment(Pos.CENTER);

        Label lblMarca = new Label("RESTAURANTE ANTOJADOS");
        lblMarca.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #8A1C18; -fx-letter-spacing: 0.8px;");

        Label lblNit = new Label("Sabor Artesanal & Comida Rápida\nNIT: 901.482.310-7 • Cartagena de Indias");
        lblNit.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 10.5px; -fx-text-fill: #6E5849; -fx-text-alignment: center;");

        headerEmpresa.getChildren().addAll(lblMarca, lblNit);

        Separator sep1 = new Separator();

        Pedido p = fac.getPedido();
        String modalidad = (p != null) ? p.getClass().getSimpleName().replace("Pedido", "") : "N/A";
        int codigoOrden = (p != null) ? p.getCodigo() : 0;

        HBox filaNumEstado = new HBox();
        filaNumEstado.setAlignment(Pos.CENTER_LEFT);
        Label lblNumFac = new Label(String.format("FACTURA FAC-%04d", fac.getNumero()));
        lblNumFac.setStyle("-fx-font-family: 'Consolas', monospace; -fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #2B1E16;");

        Region esp1 = new Region();
        HBox.setHgrow(esp1, Priority.ALWAYS);

        Label badgeEstado = new Label("PAGADA");
        badgeEstado.setStyle("-fx-background-color: #E2F3E8; -fx-text-fill: #1E7E3E; -fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 10px; -fx-font-weight: bold; -fx-padding: 2 8; -fx-background-radius: 4;");
        filaNumEstado.getChildren().addAll(lblNumFac, esp1, badgeEstado);

        Label lblMeta = new Label(
                "Fecha: " + (fac.getFecha() != null ? fac.getFecha().format(fmt) : "")
                + "\nOrden #" + codigoOrden + " • Modalidad: " + modalidad
        );
        lblMeta.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 11.5px; -fx-text-fill: #5A4B3F;");

        Separator sep2 = new Separator();

        HBox headerCols = new HBox();
        Label hCant = new Label("CANT");
        hCant.setPrefWidth(42);
        hCant.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 10.5px; -fx-font-weight: bold; -fx-text-fill: #7C6A5B;");

        Label hDesc = new Label("DESCRIPCIÓN");
        HBox.setHgrow(hDesc, Priority.ALWAYS);
        hDesc.setMaxWidth(Double.MAX_VALUE);
        hDesc.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 10.5px; -fx-font-weight: bold; -fx-text-fill: #7C6A5B;");

        Label hSub = new Label("IMPORTE");
        hSub.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 10.5px; -fx-font-weight: bold; -fx-text-fill: #7C6A5B;");
        headerCols.getChildren().addAll(hCant, hDesc, hSub);

        VBox listaItems = new VBox(6);
        if (p != null) {
            for (DetallePedido det : p.getDetalles()) {
                HBox filaItem = new HBox();
                filaItem.setAlignment(Pos.TOP_LEFT);

                Label lblCant = new Label(det.getCantidad() + "x");
                lblCant.setPrefWidth(42);
                lblCant.setStyle("-fx-font-family: 'Consolas', monospace; -fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #8A1C18;");

                VBox infoProd = new VBox(1);
                HBox.setHgrow(infoProd, Priority.ALWAYS);
                String nombreProd = det.getProducto() != null ? det.getProducto().getNombre() : "Producto";
                Label lblNombre = new Label(nombreProd);
                lblNombre.setWrapText(true);
                lblNombre.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 12px; -fx-font-weight: 600; -fx-text-fill: #2B1E16;");

                Label lblUnit = new Label(String.format("$%,.0f c/u", det.getPrecioUnitario()));
                lblUnit.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 10.5px; -fx-text-fill: #7C6A5B;");
                infoProd.getChildren().addAll(lblNombre, lblUnit);

                Label lblImp = new Label(String.format("$%,.0f", det.calcularSubtotal()));
                lblImp.setStyle("-fx-font-family: 'Consolas', monospace; -fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #2B1E16;");

                filaItem.getChildren().addAll(lblCant, infoProd, lblImp);
                listaItems.getChildren().add(filaItem);
            }
        }

        Separator sep3 = new Separator();

        VBox bloqueTotales = new VBox(4);
        if (p != null) {
            double subtotal = p.calcularSubtotal();
            double descuento = (gestionDescuento != null) ? p.calcularDescuento(gestionDescuento) : 0.0;
            double baseGravable = Math.max(0, subtotal - descuento);
            double iva = baseGravable * p.getIMPUESTO_IVA();
            double totalFinal = (gestionDescuento != null) ? p.calcularTotal(gestionDescuento) : (baseGravable + iva);
            double cargosExtra = Math.max(0, totalFinal - (baseGravable + iva));

            bloqueTotales.getChildren().add(crearFilaTotal("Subtotal", String.format("$%,.0f", subtotal), false));
            if (descuento > 0) {
                bloqueTotales.getChildren().add(crearFilaTotal("Descuento aplicado", String.format("-$%,.0f", descuento), false));
            }
            bloqueTotales.getChildren().add(crearFilaTotal("IVA (19%)", String.format("$%,.0f", iva), false));
            if (cargosExtra > 1) {
                bloqueTotales.getChildren().add(crearFilaTotal("Domicilio / Servicio", String.format("$%,.0f", cargosExtra), false));
            }

            Separator sepTotal = new Separator();
            sepTotal.setPadding(new Insets(4, 0, 4, 0));
            bloqueTotales.getChildren().add(sepTotal);
            bloqueTotales.getChildren().add(crearFilaTotal("TOTAL PAGADO", String.format("$%,.0f COP", totalFinal), true));
        }

        Label lblGracias = new Label("¡Gracias por preferir Antojados!\nComprobante generado desde el sistema administrativo.");
        lblGracias.setMaxWidth(Double.MAX_VALUE);
        lblGracias.setAlignment(Pos.CENTER);
        lblGracias.setPadding(new Insets(8, 0, 0, 0));
        lblGracias.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 10.5px; -fx-text-fill: #7C6A5B; -fx-text-alignment: center;");

        hojaFactura.getChildren().addAll(
            headerEmpresa, sep1, filaNumEstado, lblMeta, sep2, headerCols, listaItems, sep3, bloqueTotales, lblGracias
        );
    }

    private HBox crearFilaTotal(String etiqueta, String monto, boolean destacado) {
        HBox fila = new HBox();
        fila.setAlignment(Pos.CENTER_LEFT);

        Label lblEtiq = new Label(etiqueta);
        lblEtiq.setStyle(destacado
                ? "-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #2B1E16;"
                : "-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 11.5px; -fx-text-fill: #5A4B3F;");

        Region esp = new Region();
        HBox.setHgrow(esp, Priority.ALWAYS);

        Label lblMonto = new Label(monto);
        lblMonto.setStyle(destacado
                ? "-fx-font-family: 'Consolas', monospace; -fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1E7E3E;"
                : "-fx-font-family: 'Consolas', monospace; -fx-font-size: 11.5px; -fx-font-weight: bold; -fx-text-fill: #2B1E16;");

        fila.getChildren().addAll(lblEtiq, esp, lblMonto);
        return fila;
    }

    /**
     * Filtra los pedidos en estado {@code CERRADO}, les asigna un consecutivo de facturación
     * y actualiza los indicadores globales de emisión y recaudo.
     */
    private void cargarFacturasDePedidosCerrados() {
        datosTabla.clear();
        int consecutivo = 1001;
        double totalIngresos = 0;
        for (Pedido p : restaurante.getPedidos()) {
            if (p.getEstado() == EstadoPedido.CERRADO) {
                datosTabla.add(new Factura(consecutivo++, p));
                totalIngresos += p.calcularTotal(gestionDescuento);
            }
        }
        lblTotalFacturasVal.setText(datosTabla.size() + " Facturas");
        lblTotalIngresosVal.setText(String.format("$%,.0f COP", totalIngresos));
    }

    private void exportarPdf() {
        if (facturaSeleccionada == null) return;
        File archivo = facturaSeleccionada.generarPDF(gestionDescuento);
        if (archivo != null && archivo.exists()) {
            try {
                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().open(archivo);
                }
            } catch (Exception e) {
                mostrarMensaje("Factura PDF guardada en:\n" + archivo.getAbsolutePath());
            }
        } else {
            mostrarMensaje("No se pudo generar el archivo PDF.");
        }
    }

    private void abrirCarpetaFacturas() {
        try {
            File carpeta = Factura.obtenerCarpetaFacturas();
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(carpeta);
            }
        } catch (Exception e) {
            mostrarMensaje("Las facturas se guardan en:\n" + Factura.obtenerCarpetaFacturas().getAbsolutePath());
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