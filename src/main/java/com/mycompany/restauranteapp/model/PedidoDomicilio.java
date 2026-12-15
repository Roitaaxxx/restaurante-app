package com.mycompany.restauranteapp.model;

import java.io.Serializable;

/**
 * Subclase concreta de {@code Pedido} especializada en órdenes con entrega a domicilio.
 *
 * <p>Intención: Vincular una orden con el {@code Cliente} solicitante y su
 * {@code Direccion} de destino, especializando polimórficamente el cálculo total
 * para incorporar la tarifa logística asociada a la {@code Localidad} de entrega.</p>
 */
public class PedidoDomicilio extends Pedido implements Serializable {

    private Cliente cliente;
    private Direccion direccion;

    public PedidoDomicilio(int codigo, EstadoPedido estado, Cliente cliente, Direccion direccion) {
        super(codigo, estado);
        this.cliente = cliente;
        this.direccion = direccion;
    }

    /**
     * Obtiene el recargo de transporte desde la {@code Localidad} vinculada a la dirección,
     * retornando {@code 0.0} de forma segura si alguna referencia geográfica no fue definida.
     */
    public double calcularCostoDomicilio() {
        if (direccion != null && direccion.getLocalidad() != null) {
            return direccion.getLocalidad().getValorDomicilio();
        }
        return 0.0;
    }

    /**
     * Implementación polimórfica del cálculo total para domicilios:
     * aplica descuentos vigentes sobre el subtotal, calcula el IVA del 19% sobre la
     * base imponible y suma el costo de envío de la localidad (exento de IVA).
     */
    @Override
    public double calcularTotal(GestionDescuento gestion) {
        double subtotal = calcularSubtotal();
        double descuento = (gestion != null) ? calcularDescuento(gestion) : 0.0;
        double baseImponible = subtotal - descuento;
        double iva = baseImponible * IMPUESTO_IVA;
        return baseImponible + iva + calcularCostoDomicilio();
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public Direccion getDireccion() {
        return direccion;
    }

    public void setDireccion(Direccion direccion) {
        this.direccion = direccion;
    }
}