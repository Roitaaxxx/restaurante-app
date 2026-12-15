package com.mycompany.restauranteapp.model;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.io.Serializable;

/**
 * Clase abstracta base que modela una orden comercial dentro de Restaurante Antojados.
 *
 * <p>Intención: Encapsular los atributos y comportamientos compartidos por cualquier
 * modalidad de consumo (identificador, colección compuesta de {@code DetallePedido},
 * estado operativo, fecha de emisión, cálculo de subtotal, aplicación de descuentos
 * vigentes e impuesto IVA del 19%), delegando mediante polimorfismo el cálculo final
 * del importe a pagar a sus subclases concretas ({@code PedidoMesa} y {@code PedidoDomicilio}).</p>
 */
public abstract class Pedido implements Serializable {

    protected static final long serialVersionUID = 1L;
    protected int codigo;

    /**
     * Relación de composición: un pedido se compone de múltiples líneas de detalle y
     * controla su ciclo de vida e integridad.
     */
    protected ArrayList<DetallePedido> detalles;
    protected EstadoPedido estado;

    /**
     * Tasa tributaria estándar aplicada sobre la base gravable neta (subtotal menos descuentos).
     */
    protected static final double IMPUESTO_IVA = 0.19;
    protected LocalDate fecha;
    protected boolean facturado;

    public Pedido() {
        this.detalles = new ArrayList<>();
        this.facturado = false;
    }

    public Pedido(int codigo, EstadoPedido estado) {
        this.codigo = codigo;
        this.estado = estado;
        this.detalles = new ArrayList<>();
        this.fecha = LocalDate.now();
        this.facturado = false;
    }

    public int getCodigo() {
        return codigo;
    }

    public ArrayList<DetallePedido> getDetalles() {
        return detalles;
    }

    public EstadoPedido getEstado() {
        return estado;
    }

    public double getIMPUESTO_IVA() {
        return IMPUESTO_IVA;
    }

    public void setCodigo(int codigo) {
        this.codigo = codigo;
    }

    public void setDetalles(ArrayList<DetallePedido> detalles) {
        this.detalles = detalles;
    }

    public void setEstado(EstadoPedido estado) {
        this.estado = estado;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public boolean isFacturado() {
        return facturado;
    }

    /**
     * Marca el pedido como facturado asegurando dos reglas de integridad contable:
     * 1) El pedido debe encontrarse previamente en estado {@code CERRADO}.
     * 2) Un pedido ya facturado no puede volver a emitirse para evitar duplicidad fiscal.
     */
    public void marcarFacturado() {
        if (this.estado != EstadoPedido.CERRADO) {
            throw new IllegalStateException(
                "No se puede facturar un pedido que no está cerrado"
            );
        }

        if (this.facturado) {
            throw new IllegalStateException(
                "El pedido ya está facturado"
            );
        }

        this.facturado = true;
    }

    /**
     * Incorpora un producto disponible al pedido mientras permanezca {@code ABIERTO}.
     *
     * <p>Justificación: Si el artículo ya existe en la orden, acumula la cantidad sobre
     * la misma línea de detalle en lugar de duplicar registros; además congela el precio
     * vigente al crear un nuevo {@code DetallePedido}.</p>
     */
    public void agregarProducto(Producto producto, int cantidad) {
        if (this.estado == EstadoPedido.CERRADO) {
            throw new IllegalStateException("El pedido está cerrado");
        }

        if (producto == null) {
            throw new IllegalArgumentException("El producto no puede ser nulo");
        }

        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero");
        }

        if (!producto.isDisponible()) {
            throw new IllegalArgumentException("El producto no está disponible");
        }

        for (DetallePedido detalle : this.detalles) {
            if (detalle.getProducto().getId() == producto.getId()) {
                detalle.setCantidad(detalle.getCantidad() + cantidad);
                return;
            }
        }

        DetallePedido nuevoDetalle = new DetallePedido(
            producto,
            cantidad,
            producto.getPrecio()
        );

        this.detalles.add(nuevoDetalle);
    }

    /**
     * Remueve un producto de la comanda verificando previamente que el pedido siga abierto
     * para impedir alteraciones posteriores al cierre de caja.
     */
    public void eliminarProducto(Producto producto) {
        if (this.estado == EstadoPedido.CERRADO) {
            throw new IllegalStateException("El pedido está cerrado");
        }

        if (producto == null) {
            throw new IllegalArgumentException("El producto no puede ser nulo");
        }

        for (int i = 0; i < this.detalles.size(); i++) {
            if (this.detalles.get(i).getProducto().getId() == producto.getId()) {
                this.detalles.remove(i);
                return;
            }
        }
    }

    /**
     * Actualiza la cantidad exacta de un ítem existente dentro de una orden abierta.
     */
    public void modificarCantidad(Producto producto, int cantidad) {
        if (this.estado == EstadoPedido.CERRADO) {
            throw new IllegalStateException("El pedido está cerrado");
        }

        if (producto == null) {
            throw new IllegalArgumentException("El producto no puede ser nulo");
        }

        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero");
        }

        for (DetallePedido detalle : this.detalles) {
            if (detalle.getProducto().getId() == producto.getId()) {
                detalle.setCantidad(cantidad);
                return;
            }
        }

        throw new IllegalArgumentException("El producto no está en el pedido");
    }

    /**
     * Suma los importes brutos de todas las líneas de detalle antes de impuestos o descuentos.
     */
    public double calcularSubtotal() {
        double subtotal = 0.0;
        for (DetallePedido detalle : detalles) {
            subtotal += detalle.getPrecioUnitario() * detalle.getCantidad();
        }
        return subtotal;
    }

    /**
     * Evalúa línea por línea si la categoría del producto cuenta con una promoción activa
     * para el día de la semana en que se generó el pedido, acumulando el ahorro total.
     */
    public double calcularDescuento(GestionDescuento gestion) {
        double descuentoTotal = 0;

        if (gestion == null) {
            throw new IllegalArgumentException("La gestion de descuentos no puede ser nula");
        }

        for (DetallePedido detalle : this.detalles) {
            Producto producto = detalle.getProducto();
            Categoria categoria = producto.getCategoria();

            Descuento descuento = gestion.buscarDescuento(
                this.fecha.getDayOfWeek(),
                categoria
            );

            if (descuento != null) {
                double subtotal = detalle.calcularSubtotal();
                double valorConDescuento = descuento.aplicarDescuento(subtotal);
                descuentoTotal += subtotal - valorConDescuento;
            }
        }

        return descuentoTotal;
    }

    /**
     * Contrato polimórfico que obliga a cada subclase concreta a definir cómo se suman
     * sus cargos específicos (propina en salón o tarifa de envío en domicilio) al total neto.
     */
    public abstract double calcularTotal(GestionDescuento gestion);

    /**
     * Finaliza el ciclo operativo de la orden impidiendo el cierre de pedidos vacíos
     * o previamente liquidados.
     */
    public void cerrarPedido() {
        if (this.estado == EstadoPedido.CERRADO) {
            throw new IllegalStateException("El pedido ya está cerrado");
        }

        if (this.detalles.isEmpty()) {
            throw new IllegalStateException("No se puede cerrar un pedido vacío");
        }

        this.estado = EstadoPedido.CERRADO;
    }
}