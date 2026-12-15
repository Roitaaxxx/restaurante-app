package com.mycompany.restauranteapp.model;

import java.io.Serializable;

/**
 * Entidad del dominio que representa una zona geográfica de cobertura para domicilios.
 *
 * <p>Intención: Encapsular el nombre del sector o localidad junto con su tarifa de
 * envío asociada ({@code valorDomicilio}), permitiendo que el Administrador actualice
 * los costos logísticos por zona y que {@code PedidoDomicilio} calcule automáticamente
 * el recargo correspondiente según la dirección del cliente.</p>
 */
public class Localidad implements Serializable {

    private String nombre;
    private double valorDomicilio;

    /**
     * Constructor por defecto requerido para serialización e instanciación flexible.
     */
    public Localidad() {
    }

    public Localidad(String nombre, double valorDomicilio) {
        this.nombre = nombre;
        this.valorDomicilio = valorDomicilio;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public double getValorDomicilio() {
        return valorDomicilio;
    }

    public void setValorDomicilio(double valorDomicilio) {
        this.valorDomicilio = valorDomicilio;
    }

    /**
     * Actualiza la tarifa de envío asignada a esta localidad desde el panel administrativo.
     */
    public void modificarValor(double nuevoValor) {
        valorDomicilio = nuevoValor;
    }

    @Override
    public String toString() {
        return "Localidad: " + nombre + " | Valor del domicilio: $" + valorDomicilio;
    }
}