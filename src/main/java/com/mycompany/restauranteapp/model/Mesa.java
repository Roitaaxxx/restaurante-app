package com.mycompany.restauranteapp.model;

import java.io.Serializable;

/**
 * Entidad del dominio que modela una mesa física dentro del salón del restaurante.
 *
 * <p>Intención: Encapsular el identificador numérico ({@code codigo}), el aforo máximo
 * ({@code capacidad}) y el estado operativo ({@code EstadoMesa}), controlando las
 * transiciones de disponibilidad entre {@code Libre}, {@code Ocupada} y {@code Facturando}
 * mediante métodos de dominio explícitos.</p>
 */
public class Mesa implements Serializable {

    private int codigo;
    private int capacidad;
    private EstadoMesa estado;

    public Mesa() {
    }

    public Mesa(int codigo, int capacidad, EstadoMesa estado) {
        this.codigo = codigo;
        this.capacidad = capacidad;
        this.estado = estado;
    }

    public int getCodigo() {
        return codigo;
    }

    public void setCodigo(int codigo) {
        this.codigo = codigo;
    }

    public int getCapacidad() {
        return capacidad;
    }

    public void setCapacidad(int capacidad) {
        this.capacidad = capacidad;
    }

    public EstadoMesa getEstado() {
        return estado;
    }

    public void setEstado(EstadoMesa estado) {
        this.estado = estado;
    }

    /**
     * Cambia el estado de la mesa a {@code Ocupada} al asignarle una comanda activa en salón.
     */
    public void ocupar() {
        this.estado = EstadoMesa.Ocupada;
    }

    /**
     * Restaura el estado de la mesa a {@code Libre} una vez liquidada y cerrada su cuenta.
     */
    public void liberar() {
        this.estado = EstadoMesa.Libre;
    }

    /**
     * Evalúa si la mesa puede recibir nuevos comensales ({@code true} únicamente cuando
     * su estado es {@code EstadoMesa.Libre}).
     */
    public boolean estaDisponible() {
        return this.estado == EstadoMesa.Libre;
    }

    /**
     * Marca la mesa en estado {@code Facturando} durante el proceso de liquidación de cuenta
     * y emisión de comprobante PDF.
     */
    public void iniciarFacturacion() {
        this.estado = EstadoMesa.Facturando;
    }

    @Override
    public String toString() {
        return "Mesa #" + codigo + " | Capacidad: " + capacidad + " | Estado: " + estado;
    }
}