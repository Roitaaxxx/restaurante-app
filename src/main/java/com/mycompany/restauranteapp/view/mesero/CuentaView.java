package com.mycompany.restauranteapp.view.mesero;

import com.mycompany.restauranteapp.model.ArchivoPersistencia;
import com.mycompany.restauranteapp.model.DetallePedido;
import com.mycompany.restauranteapp.model.EstadoPedido;
import com.mycompany.restauranteapp.model.Factura;
import com.mycompany.restauranteapp.model.GestionDescuento;
import com.mycompany.restauranteapp.model.Mesa;
import com.mycompany.restauranteapp.model.Pedido;
import com.mycompany.restauranteapp.model.PedidoMesa;
import com.mycompany.restauranteapp.model.Restaurante;
import java.awt.Desktop;
import java.io.File;
import java.util.LinkedHashMap;
import java.util.Map;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

/**
 * Vista de liquidación, gestión de propinas y facturación PDF para cuentas de mesa.
 *
 * <p>Intención: Permitir al mesero consultar el desglose de consumo de las mesas con
 * cuenta abierta, aplicar propina (sugerida 10%, personalizada en pesos o sin propina),
 * calcular descuentos del día e IVA (19%), cerrar la orden liberando la {@code Mesa} y
 * generar/abrir automáticamente el comprobante oficial mediante {@code Factura}.</p>
 */
public class CuentaView extends VBox {

    private final Restaurante restaurante;
    private final ArchivoPersistencia persistencia;

    private ComboBox<PedidoMesa> comboMesasConCuenta;
    private VBox listaDetalle;
    private Label lblSubtotal;
    private Label lblDescuento;
    private Label lblImpuestos;
    private Label lblPropinaValor;
    private Label lblTotal;

    public CuentaView(Restaurante restaurante, ArchivoPersistencia persistencia, PedidoMesa pedidoPreseleccionado) {
        this.restaurante = restaurante;
        this.persistencia = persistencia;

        setSpacing(18);
        setPadding(new Insets(18, 26, 26, 26));
        setAlignment(Pos.TOP_LEFT);
        setStyle("-fx-background-color: #FAF6F0;");

        Label titulo = new Label("Cuentas y Facturación");
        titulo.getStyleClass().add("admin-titulo-principal");

        Label descripcion = new Label("Al presionar 'Cerrar Cuenta y Generar Factura PDF', la mesa vuelve a quedar Libre y se abre el PDF oficial.");
        descripcion.getStyleClass().add("admin-descripcion");

        comboMesasConCuenta = new ComboBox<>();
        comboMesasConCuenta.setPromptText("Selecciona una mesa con cuenta abierta...");
        comboMesasConCuenta.setPrefWidth(440);
        comboMesasConCuenta.setConverter(new StringConverter<PedidoMesa>() {
            @Override
            public String toString(PedidoMesa p) {
                if (p == null) return "";
                int numMesa = (p.getMesa() != null) ? p.getMesa().getCodigo() : 0;
                return "Mesa #" + numMesa + "  —  Cuenta #" + p.getCodigo();
            }

            @Override
            public PedidoMesa fromString(String string) {
                return null;
            }
        });

        cargarMesasConCuentaAbierta();

        VBox tarjetaTotales = new VBox(12);
        tarjetaTotales.getStyleClass().add("admin-tarjeta");
        tarjetaTotales.setMaxWidth(520);
        tarjetaTotales.setPadding(new Insets(20));

        Label lblResumen = new Label("Resumen de Consumo");
        lblResumen.getStyleClass().add("admin-subtitulo");

        listaDetalle = new VBox(4);
        Separator sep1 = new Separator();

        lblSubtotal = new Label("Subtotal: $0");
        lblDescuento = new Label("Descuento del día: -$0");
        lblImpuestos = new Label("IVA (19%): $0");
        lblPropinaValor = new Label("Propina: $0");

        Separator sep2 = new Separator();

        lblTotal = new Label("Total a pagar: $0 COP");
        lblTotal.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #B92620;");

        Label lblPropina = new Label("Propina:");
        lblPropina.getStyleClass().add("admin-subtitulo");

        HBox botonesPropina = new HBox(10);
        Button btnPropina10 = new Button("Sugerida (10%)");
        Button btnPropinaPers = new Button("Personalizada");
        Button btnSinPropina = new Button("Sin propina ($0)");

        btnPropina10.getStyleClass().add("admin-boton-secundario");
        btnPropinaPers.getStyleClass().add("admin-boton-secundario");
        btnSinPropina.getStyleClass().add("admin-boton-secundario");

        btnPropina10.setOnAction(e -> {
            PedidoMesa sel = comboMesasConCuenta.getValue();
            if (sel != null) {
                sel.seleccionarPropina(10);
                calcularTotales(sel);
            }
        });

        btnSinPropina.setOnAction(e -> {
            PedidoMesa sel = comboMesasConCuenta.getValue();
            if (sel != null) {
                sel.quitarPropina();
                calcularTotales(sel);
            }
        });

        btnPropinaPers.setOnAction(e -> {
            PedidoMesa sel = comboMesasConCuenta.getValue();
            if (sel != null) {
                TextInputDialog dialog = new TextInputDialog();
                dialog.setTitle("Propina personalizada");
                dialog.setHeaderText(null);
                dialog.setContentText("Ingresa el valor de la propina en pesos:");
                dialog.showAndWait().ifPresent(valor -> {
                    try {
                        double propina = Double.parseDouble(valor.trim());
                        if (propina < 0) throw new NumberFormatException();
                        sel.establecerPropina(propina);
                        calcularTotales(sel);
                    } catch (NumberFormatException ex) {
                        mostrarAlerta(Alert.AlertType.ERROR, "Ingresa un valor numérico válido.");
                    }
                });
            }
        });

        botonesPropina.getChildren().addAll(btnPropina10, btnPropinaPers, btnSinPropina);

        Button btnFacturar = new Button("Cerrar Cuenta y Generar Factura PDF");
        btnFacturar.getStyleClass().add("admin-boton-principal");
        btnFacturar.setMaxWidth(Double.MAX_VALUE);
        btnFacturar.setOnAction(e -> cerrarCuentaYFacturar());

        tarjetaTotales.getChildren().addAll(
            lblResumen,
            listaDetalle,
            sep1,
            lblSubtotal,
            lblDescuento,
            lblImpuestos,
            lblPropinaValor,
            sep2,
            lblTotal,
            lblPropina,
            botonesPropina,
            btnFacturar
        );

        getChildren().addAll(titulo, descripcion, comboMesasConCuenta, tarjetaTotales);

        comboMesasConCuenta.setOnAction(e -> calcularTotales(comboMesasConCuenta.getValue()));

        if (pedidoPreseleccionado != null) {
            for (PedidoMesa pm : comboMesasConCuenta.getItems()) {
                if (pm.getCodigo() == pedidoPreseleccionado.getCodigo()) {
                    comboMesasConCuenta.setValue(pm);
                    calcularTotales(pm);
                    break;
                }
            }
        }
    }

    public CuentaView(Restaurante restaurante, ArchivoPersistencia persistencia) {
        this(restaurante, persistencia, null);
    }

    private void cargarMesasConCuentaAbierta() {
        comboMesasConCuenta.getItems().clear();
        if (restaurante == null || restaurante.getPedidos() == null) return;

        Map<Integer, PedidoMesa> porMesa = new LinkedHashMap<>();
        for (Pedido p : restaurante.getPedidos()) {
            if (p instanceof PedidoMesa && p.getEstado() != EstadoPedido.CERRADO) {
                PedidoMesa pm = (PedidoMesa) p;
                int codMesa = (pm.getMesa() != null) ? pm.getMesa().getCodigo() : pm.getCodigo();
                porMesa.putIfAbsent(codMesa, pm);
            }
        }
        comboMesasConCuenta.getItems().addAll(porMesa.values());
    }

    /**
     * Renderiza el detalle línea por línea del pedido y actualiza las etiquetas de subtotal,
     * descuento promocional, base gravable con IVA (19%), propina y total final.
     */
    private void calcularTotales(PedidoMesa pedido) {
        if (pedido == null) return;

        listaDetalle.getChildren().clear();
        for (DetallePedido det : pedido.getDetalles()) {
            HBox fila = new HBox();
            Label nom = new Label(det.getCantidad() + "x " + det.getProducto().getNombre());
            Region esp = new Region();
            HBox.setHgrow(esp, Priority.ALWAYS);
            Label val = new Label(String.format("$%,.0f", det.calcularSubtotal()));
            fila.getChildren().addAll(nom, esp, val);
            listaDetalle.getChildren().add(fila);
        }

        GestionDescuento gestion = (restaurante != null) ? restaurante.getGestionDescuentos() : null;
        double subtotal = pedido.calcularSubtotal();
        double descuento = (gestion != null) ? pedido.calcularDescuento(gestion) : 0.0;
        double baseGravable = Math.max(0, subtotal - descuento);
        double iva = baseGravable * pedido.getIMPUESTO_IVA();
        double total = pedido.calcularTotal(gestion);
        double propina = Math.max(0, total - (baseGravable + iva));

        lblSubtotal.setText(String.format("Subtotal: $%,.0f", subtotal));
        lblDescuento.setText(String.format("Descuento del día: -$%,.0f", descuento));
        lblImpuestos.setText(String.format("IVA (19%%): $%,.0f", iva));
        lblPropinaValor.setText(String.format("Propina: $%,.0f", propina));
        lblTotal.setText(String.format("Total a pagar: $%,.0f COP", total));
    }

    /**
     * Cierra todas las órdenes abiertas asociadas a la mesa, cambia el estado de la {@code Mesa}
     * a libre, genera el archivo PDF de {@code Factura}, persiste los datos y abre el documento
     * con el visor predeterminado del sistema operativo.
     */
    private void cerrarCuentaYFacturar() {
        PedidoMesa seleccionado = comboMesasConCuenta.getValue();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selecciona una mesa primero.");
            return;
        }

        Mesa mesa = seleccionado.getMesa();
        if (mesa != null && restaurante != null && restaurante.getPedidos() != null) {
            for (Pedido p : restaurante.getPedidos()) {
                if (p instanceof PedidoMesa && p.getEstado() != EstadoPedido.CERRADO) {
                    PedidoMesa pm = (PedidoMesa) p;
                    if (pm.getMesa() != null && pm.getMesa().getCodigo() == mesa.getCodigo()) {
                        pm.setEstado(EstadoPedido.CERRADO);
                    }
                }
            }
            mesa.liberar();
        } else {
            seleccionado.setEstado(EstadoPedido.CERRADO);
        }

        int numFactura = 1001;
        if (restaurante != null && restaurante.getPedidos() != null) {
            long cerrados = restaurante.getPedidos().stream()
                    .filter(p -> p.getEstado() == EstadoPedido.CERRADO).count();
            numFactura = 1000 + (int) cerrados;
        }

        GestionDescuento gestion = (restaurante != null) ? restaurante.getGestionDescuentos() : null;
        Factura factura = new Factura(numFactura, seleccionado);
        File archivoPdf = factura.generarPDF(gestion);

        if (persistencia != null && restaurante != null) {
            persistencia.guardarDatos(restaurante);
        }

        if (archivoPdf != null && archivoPdf.exists()) {
            try {
                if (Desktop.isDesktopSupported()) Desktop.getDesktop().open(archivoPdf);
            } catch (Exception ignored) {
            }
        }

        mostrarAlerta(Alert.AlertType.INFORMATION,
                "Cuenta cerrada, mesa liberada y factura PDF abierta.");

        listaDetalle.getChildren().clear();
        lblSubtotal.setText("Subtotal: $0");
        lblDescuento.setText("Descuento del día: -$0");
        lblImpuestos.setText("IVA (19%): $0");
        lblPropinaValor.setText("Propina: $0");
        lblTotal.setText("Total a pagar: $0 COP");
        cargarMesasConCuentaAbierta();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String msg) {
        Alert alert = new Alert(tipo, msg);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}