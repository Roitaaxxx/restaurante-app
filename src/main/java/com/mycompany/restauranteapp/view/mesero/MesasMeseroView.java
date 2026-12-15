package com.mycompany.restauranteapp.view.mesero;

import com.mycompany.restauranteapp.model.ArchivoPersistencia;
import com.mycompany.restauranteapp.model.EstadoMesa;
import com.mycompany.restauranteapp.model.EstadoPedido;
import com.mycompany.restauranteapp.model.GestionDescuento;
import com.mycompany.restauranteapp.model.Mesa;
import com.mycompany.restauranteapp.model.Pedido;
import com.mycompany.restauranteapp.model.PedidoMesa;
import com.mycompany.restauranteapp.model.Restaurante;
import java.util.function.Consumer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Vista interactiva de tarjetas del salón para el seguimiento en tiempo real de las mesas.
 *
 * <p>Intención: Renderizar una cuadrícula adaptable ({@code FlowPane}) donde cada tarjeta
 * refleja visualmente el estado de una {@code Mesa} ({@code Libre}, {@code Ocupada} o
 * {@code Facturando}), su cuenta activa y consumo acumulado, ofreciendo acciones directas
 * para abrir/editar pedidos o transicionar al módulo de facturación.</p>
 */
public class MesasMeseroView extends VBox {

    private final Restaurante restaurante;
    private final ArchivoPersistencia persistencia;
    private final Consumer<Mesa> accionAbrirPedido;
    private final Consumer<PedidoMesa> accionIrACobrar;
    private final FlowPane contenedorMesas;

    public MesasMeseroView(
            Restaurante restaurante,
            ArchivoPersistencia persistencia,
            Consumer<Mesa> accionAbrirPedido,
            Consumer<PedidoMesa> accionIrACobrar) {

        this.restaurante = restaurante;
        this.persistencia = persistencia;
        this.accionAbrirPedido = accionAbrirPedido;
        this.accionIrACobrar = accionIrACobrar;

        setSpacing(18);
        setPadding(new Insets(18, 26, 26, 26));
        setStyle("-fx-background-color: #FAF6F0;");

        construirEncabezado();

        contenedorMesas = new FlowPane(18, 18);
        getChildren().add(contenedorMesas);

        cargarMesas();
    }

    private void construirEncabezado() {
        VBox textos = new VBox(4);
        Label titulo = new Label("Control de Mesas del Salón");
        titulo.getStyleClass().add("admin-titulo-principal");

        Label descripcion = new Label("Usa los botones de cada mesa para abrir su pedido, agregar platos o pasar directamente a facturar.");
        descripcion.getStyleClass().add("admin-descripcion");
        textos.getChildren().addAll(titulo, descripcion);

        Region esp = new Region();
        HBox.setHgrow(esp, Priority.ALWAYS);

        Button btnRefrescar = new Button("Actualizar");
        btnRefrescar.getStyleClass().add("admin-boton-secundario");
        btnRefrescar.setOnAction(e -> cargarMesas());

        HBox barra = new HBox(textos, esp, btnRefrescar);
        barra.setAlignment(Pos.CENTER_LEFT);
        getChildren().add(barra);
    }

    /**
     * Localiza el {@code PedidoMesa} vigente (no cerrado) vinculado a la mesa consultada.
     */
    private PedidoMesa buscarPedidoAbierto(Mesa mesa) {
        if (mesa == null || restaurante == null || restaurante.getPedidos() == null) return null;
        for (Pedido p : restaurante.getPedidos()) {
            if (p instanceof PedidoMesa && p.getEstado() != EstadoPedido.CERRADO) {
                PedidoMesa pm = (PedidoMesa) p;
                if (pm.getMesa() != null && pm.getMesa().getCodigo() == mesa.getCodigo()) {
                    return pm;
                }
            }
        }
        return null;
    }

    /**
     * Reconstruye las tarjetas de cada {@code Mesa} aplicando códigos de color por estado
     * y configurando los botones de flujo operativo correspondientes.
     */
    private void cargarMesas() {
        contenedorMesas.getChildren().clear();

        if (restaurante == null || restaurante.getMesas() == null || restaurante.getMesas().isEmpty()) {
            Label vacio = new Label("No hay mesas registradas. El administrador debe crearlas en el panel.");
            vacio.getStyleClass().add("admin-descripcion");
            contenedorMesas.getChildren().add(vacio);
            return;
        }

        GestionDescuento gd = restaurante.getGestionDescuentos();

        for (Mesa mesa : restaurante.getMesas()) {
            PedidoMesa pedidoActivo = buscarPedidoAbierto(mesa);

            VBox tarjeta = new VBox(10);
            tarjeta.setPrefSize(235, 195);
            tarjeta.setPadding(new Insets(16));
            tarjeta.setAlignment(Pos.TOP_CENTER);

            String colorBorde;
            String colorBadge;
            String fondoBadge;

            if (mesa.getEstado() == EstadoMesa.Libre) {
                colorBorde = "#1E7E3E";
                colorBadge = "#1E7E3E";
                fondoBadge = "#E2F3E8";
            } else if (mesa.getEstado() == EstadoMesa.Ocupada) {
                colorBorde = "#B92620";
                colorBadge = "#B92620";
                fondoBadge = "#FBECE8";
            } else {
                colorBorde = "#C99B42";
                colorBadge = "#8C6518";
                fondoBadge = "#FAF0D7";
            }

            tarjeta.setStyle(
                "-fx-background-color: #FFFFFF; "
                + "-fx-border-color: " + colorBorde + " #E6DDD0 #E6DDD0 #E6DDD0; "
                + "-fx-border-width: 4 1 1 1; "
                + "-fx-border-radius: 12; "
                + "-fx-background-radius: 12; "
                + "-fx-effect: dropshadow(gaussian, rgba(35, 20, 10, 0.05), 8, 0, 0, 2);"
            );

            HBox topFila = new HBox();
            topFila.setAlignment(Pos.CENTER_LEFT);
            Label lblCodigo = new Label("Mesa #" + mesa.getCodigo());
            lblCodigo.setStyle("-fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: #2B1E16;");

            Region esp = new Region();
            HBox.setHgrow(esp, Priority.ALWAYS);

            Label lblEstado = new Label(mesa.getEstado().toString().toUpperCase());
            lblEstado.setStyle("-fx-background-color: " + fondoBadge + "; -fx-text-fill: " + colorBadge + "; -fx-font-size: 10px; -fx-font-weight: bold; -fx-padding: 3 8; -fx-background-radius: 6;");
            topFila.getChildren().addAll(lblCodigo, esp, lblEstado);

            Label lblInfo = new Label();
            lblInfo.setWrapText(true);
            lblInfo.setStyle("-fx-font-size: 12px; -fx-text-fill: #5A4B3F;");

            if (pedidoActivo != null) {
                lblInfo.setText("Cuenta #" + pedidoActivo.getCodigo()
                        + " • " + pedidoActivo.getDetalles().size() + " ítems\n"
                        + "Consumo: " + String.format("$%,.0f COP", pedidoActivo.calcularTotal(gd)));
            } else {
                lblInfo.setText("Capacidad: " + mesa.getCapacidad() + " personas\nSin pedido activo");
            }

            Region espVertical = new Region();
            VBox.setVgrow(espVertical, Priority.ALWAYS);

            VBox cajaBotones = new VBox(6);
            cajaBotones.setMaxWidth(Double.MAX_VALUE);

            if (mesa.getEstado() == EstadoMesa.Libre) {
                Button btnAbrir = new Button("+ Abrir Pedido");
                btnAbrir.getStyleClass().add("admin-boton-principal");
                btnAbrir.setMaxWidth(Double.MAX_VALUE);
                btnAbrir.setOnAction(e -> {
                    if (accionAbrirPedido != null) accionAbrirPedido.accept(mesa);
                });
                cajaBotones.getChildren().add(btnAbrir);

            } else if (mesa.getEstado() == EstadoMesa.Ocupada) {
                Button btnAgregar = new Button("Ver / Agregar Platos");
                btnAgregar.getStyleClass().add("admin-boton-secundario");
                btnAgregar.setMaxWidth(Double.MAX_VALUE);
                btnAgregar.setOnAction(e -> {
                    if (accionAbrirPedido != null) accionAbrirPedido.accept(mesa);
                });

                Button btnPedirCuenta = new Button("Cobrar Cuenta →");
                btnPedirCuenta.getStyleClass().add("admin-boton-principal");
                btnPedirCuenta.setMaxWidth(Double.MAX_VALUE);
                btnPedirCuenta.setOnAction(e -> {
                    mesa.iniciarFacturacion();
                    if (persistencia != null) persistencia.guardarDatos(restaurante);
                    if (accionIrACobrar != null && pedidoActivo != null) {
                        accionIrACobrar.accept(pedidoActivo);
                    } else {
                        cargarMesas();
                    }
                });

                cajaBotones.getChildren().addAll(btnAgregar, btnPedirCuenta);

            } else { // Facturando
                Button btnFacturar = new Button("Ir a Cerrar Factura →");
                btnFacturar.getStyleClass().add("admin-boton-principal");
                btnFacturar.setMaxWidth(Double.MAX_VALUE);
                btnFacturar.setOnAction(e -> {
                    if (accionIrACobrar != null && pedidoActivo != null) {
                        accionIrACobrar.accept(pedidoActivo);
                    }
                });

                Button btnCancelarFact = new Button("Volver a Ocupada");
                btnCancelarFact.getStyleClass().add("admin-boton-secundario");
                btnCancelarFact.setMaxWidth(Double.MAX_VALUE);
                btnCancelarFact.setOnAction(e -> {
                    mesa.ocupar();
                    if (persistencia != null) persistencia.guardarDatos(restaurante);
                    cargarMesas();
                });

                cajaBotones.getChildren().addAll(btnFacturar, btnCancelarFact);
            }

            tarjeta.getChildren().addAll(topFila, lblInfo, espVertical, cajaBotones);
            contenedorMesas.getChildren().add(tarjeta);
        }
    }
}