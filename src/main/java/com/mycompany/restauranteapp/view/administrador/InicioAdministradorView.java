/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.restauranteapp.view.administrador;

/**
 *
 * @author johan
 */
import com.mycompany.restauranteapp.model.Factura;
import com.mycompany.restauranteapp.model.Pedido;
import com.mycompany.restauranteapp.model.Restaurante;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class InicioAdministradorView extends VBox {

    private final Restaurante restaurante;

    public InicioAdministradorView(Restaurante restaurante) {
        this.restaurante = restaurante;

        setSpacing(24);
        setPadding(new Insets(40));

        construirEncabezado();
        construirTarjetasKPI();
        construirPanelResumen();
    }

    private void construirEncabezado() {
        Label bienvenida = new Label("BIENVENIDO, ADMINISTRADOR");
        bienvenida.getStyleClass().add("admin-bienvenida");

        Label titulo = new Label("Panel de administración");
        titulo.getStyleClass().add("admin-titulo-principal");

        Label descripcion = new Label("Resumen general de operaciones, mesas y ventas de "
                + (restaurante.getNombre() != null ? restaurante.getNombre() : "Antojados") + ".");
        descripcion.getStyleClass().add("admin-descripcion");

        VBox header = new VBox(6, bienvenida, titulo, descripcion);
        getChildren().add(header);
    }

    private void construirTarjetasKPI() {
        int totalProductos = 0;
        if (restaurante.getMenu() != null && restaurante.getMenu().consultarCategorias() != null) {
            totalProductos = restaurante.getMenu().consultarCategorias().stream()
                    .mapToInt(c -> c.consultarProductos().size())
                    .sum();
        }

        int mesasDisponibles = restaurante.consultarMesaDisponible().size();
        int totalMesas = restaurante.getMesas().size();
        int totalPedidos = restaurante.getPedidos().size();
        int totalReservas = restaurante.getReservas().size();

        HBox filaKPI = new HBox(18,
                crearTarjetaKPI("MESAS DISPONIBLES", mesasDisponibles + " / " + totalMesas, "Listas para atender"),
                crearTarjetaKPI("PEDIDOS REGISTRADOS", String.valueOf(totalPedidos), "Mesa y domicilio"),
                crearTarjetaKPI("RESERVAS ACTIVAS", String.valueOf(totalReservas), "Agenda del restaurante"),
                crearTarjetaKPI("PLATOS EN MENÚ", String.valueOf(totalProductos), "En carta actual")
        );

        getChildren().add(filaKPI);
    }

    private VBox crearTarjetaKPI(String titulo, String valor, String detalle) {
        Label lblTitulo = new Label(titulo);
        lblTitulo.getStyleClass().add("admin-kpi-titulo");

        Label lblValor = new Label(valor);
        lblValor.getStyleClass().add("admin-kpi-numero");

        Label lblDetalle = new Label(detalle);
        lblDetalle.getStyleClass().add("admin-descripcion");

        VBox tarjeta = new VBox(6, lblTitulo, lblValor, lblDetalle);
        tarjeta.getStyleClass().add("admin-tarjeta");
        tarjeta.setPadding(new Insets(20));
        tarjeta.setPrefWidth(220);
        HBox.setHgrow(tarjeta, Priority.ALWAYS);

        return tarjeta;
    }

    private void construirPanelResumen() {
        Label subtitulo = new Label("Estado rápido del sistema");
        subtitulo.getStyleClass().add("admin-subtitulo");

        Label infoClientes = new Label("• Clientes registrados: " + restaurante.getClientes().size());
        infoClientes.getStyleClass().add("admin-descripcion");

        Label infoMeseros = new Label("• Meseros activos: " + restaurante.getMeseros().size());
        infoMeseros.getStyleClass().add("admin-descripcion");

        int categorias = (restaurante.getMenu() != null) ? restaurante.getMenu().consultarCategorias().size() : 0;
        Label infoCategorias = new Label("• Categorías del menú: " + categorias);
        infoCategorias.getStyleClass().add("admin-descripcion");

        VBox cardResumen = new VBox(10, subtitulo, infoClientes, infoMeseros, infoCategorias);
        cardResumen.getStyleClass().add("admin-tarjeta");
        cardResumen.setPadding(new Insets(22));

        getChildren().add(cardResumen);
    }
}