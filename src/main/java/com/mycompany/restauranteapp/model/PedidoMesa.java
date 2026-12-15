package com.mycompany.restauranteapp.model;

import java.io.Serializable;

/**
 * Subclase concreta de {@code Pedido} especializada en el consumo presencial en salón.
 *
 * <p>Intención: Asociar la orden con una {@code Mesa} física y el {@code Mesero}
 * responsable de su atención, especializando el cálculo total para gestionar el
 * servicio voluntario (propina porcentual o monto fijo) durante el cierre de cuenta.</p>
 */
public class PedidoMesa extends Pedido implements Serializable {

    private Mesa mesa;
    private double propina;
    private Mesero mesero;

    public PedidoMesa(int codigo, EstadoPedido estado, Mesa mesa, Mesero mesero) {
        super(codigo, estado);
        this.mesa = mesa;
        this.mesero = mesero;
        this.propina = 0.0;
    }

    /**
     * Calcula y asigna la propina voluntaria aplicando un porcentaje sobre el subtotal consumido.
     */
    public void seleccionarPropina(double porcentaje) {
        this.propina = calcularSubtotal() * (porcentaje / 100.0);
    }

    /**
     * Permite fijar manualmente un valor monetario de propina validando que no sea negativo.
     */
    public void establecerPropina(double valor) {
        if (valor >= 0) {
            this.propina = valor;
        }
    }

    /**
     * Restablece la propina a cero cuando el comensal decide no incluir servicio voluntario.
     */
    public void quitarPropina() {
        this.propina = 0.0;
    }

    /**
     * Implementación polimórfica del cálculo total para salón:
     * deduce promociones vigentes, calcula el IVA del 19% sobre la base imponible y
     * adiciona la propina voluntaria configurada al final de la cuenta.
     */
    @Override
    public double calcularTotal(GestionDescuento gestion) {
        double subtotal = calcularSubtotal();
        double descuento = (gestion != null) ? calcularDescuento(gestion) : 0.0;
        double baseImponible = subtotal - descuento;
        double iva = baseImponible * IMPUESTO_IVA;
        return baseImponible + iva + propina;
    }

    public Mesa getMesa() {
        return mesa;
    }

    public void setMesa(Mesa mesa) {
        this.mesa = mesa;
    }

    public double getPropina() {
        return propina;
    }

    public Mesero getMesero() {
        return mesero;
    }

    public void setMesero(Mesero mesero) {
        this.mesero = mesero;
    }
}