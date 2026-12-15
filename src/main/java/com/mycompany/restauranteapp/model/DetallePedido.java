package com.mycompany.restauranteapp.model;

import java.io.Serializable;

/**
 * Entidad de composición que representa una línea individual dentro de un {@code Pedido}.
 *
 * <p>Intención: Vincular un {@code Producto} con la cantidad solicitada y congelar su
 * {@code precioUnitario} al momento de la orden. Esto evita que futuras actualizaciones
 * de precios en el menú alteren retroactivamente el valor histórico de pedidos o facturas
 * ya emitidas.</p>
 */
public class DetallePedido implements Serializable {

    private static final long serialVersionUID = 1L;
    private Producto producto;
    private int cantidad;

    /**
     * Precio histórico capturado al instante de agregar el ítem a la orden.
     */
    private double precioUnitario;

    public DetallePedido() {
    }

    public DetallePedido(Producto producto, int cantidad, double precioUnitario) {
        this.producto = producto;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
    }

    public Producto getProducto() {
        return producto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public double getPrecioUnitario() {
        return precioUnitario;
    }

    /**
     * Asigna el producto validando que la referencia no sea nula para mantener la integridad
     * de la línea de pedido.
     */
    public void setProducto(Producto producto) {
        if (producto == null) {
            throw new IllegalArgumentException("El producto no puede ser nulo");
        }
        this.producto = producto;
    }

    /**
     * Actualiza la cantidad solicitada exigiendo un valor estrictamente positivo ({@code > 0});
     * para anular un ítem completo debe removerse el detalle desde la colección del pedido.
     */
    public void setCantidad(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero");
        }
        this.cantidad = cantidad;
    }

    /**
     * Establece el precio unitario impidiendo valores negativos que reduzcan artificialmente
     * el total de la cuenta.
     */
    public void setPrecioUnitario(double precioUnitario) {
        if (precioUnitario < 0) {
            throw new IllegalArgumentException("El precio no puede ser negativo");
        }
        this.precioUnitario = precioUnitario;
    }

    /**
     * Calcula el importe parcial de esta línea multiplicando unidades por precio unitario congelado.
     */
    public double calcularSubtotal() {
        return cantidad * precioUnitario;
    }
}