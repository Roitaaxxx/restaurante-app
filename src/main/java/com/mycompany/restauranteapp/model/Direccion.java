package com.mycompany.restauranteapp.model;

import java.io.Serializable;

/**
 * Entidad del dominio que modela un punto físico de entrega asociado a un {@code Cliente}.
 *
 * <p>Intención: Descomponer la ubicación del cliente en una nomenclatura textual libre
 * ({@code descripcion}) y una asociación con {@code Localidad}, permitiendo determinar
 * automáticamente la tarifa de envío correspondiente en los pedidos a domicilio.</p>
 */
public class Direccion implements Serializable {

    private int id;
    private String descripcion;

    /**
     * Asociación con la zona geográfica de cobertura que define el costo del domicilio.
     */
    private Localidad localidad;

    public Direccion() {
    }

    public Direccion(int id, String descripcion, Localidad localidad) {
        this.id = id;
        this.descripcion = descripcion;
        this.localidad = localidad;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Localidad getLocalidad() {
        return localidad;
    }

    public void setLocalidad(Localidad localidad) {
        this.localidad = localidad;
    }

    /**
     * Actualiza la nomenclatura física de la dirección manteniendo intacta su asociación
     * con la localidad e identificador histórico.
     */
    public void actualizarDescripcion(String nuevaDescripcion) {
        descripcion = nuevaDescripcion;
    }

    @Override
    public String toString() {
        return "ID de direccion: " + id + "\nDescripcion: " + descripcion + "\nLocalidad: " + localidad;
    }
}