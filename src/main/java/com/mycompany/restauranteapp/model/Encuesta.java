package com.mycompany.restauranteapp.model;

import java.io.Serializable;

/**
 * Entidad del dominio destinada a capturar las preferencias gastronómicas y rango de
 * presupuesto de los clientes.
 *
 * <p>Intención: Estructurar criterios de recomendación comercial (categoría preferida,
 * producto favorito y banda de precios mínima/máxima) para apoyar decisiones sobre el
 * catálogo y promociones del restaurante.</p>
 */
public class Encuesta implements Serializable {

    private String preferencia;
    private String tipoProducto;
    private double precioMinimo;
    private double precioMaximo;

    public Encuesta(String preferencia, String tipoProducto, double precioMinimo, double precioMaximo) {
        this.preferencia = preferencia;
        this.tipoProducto = tipoProducto;
        this.precioMinimo = precioMinimo;
        this.precioMaximo = precioMaximo;
    }

    /**
     * Registra o actualiza la preferencia principal expresada por el comensal.
     */
    public void registrarPreferencia(String preferencia) {
        this.preferencia = preferencia;
    }

    public String getPreferencia() {
        return preferencia;
    }

    public String getTipoProducto() {
        return tipoProducto;
    }

    public void setTipoProducto(String tipoProducto) {
        this.tipoProducto = tipoProducto;
    }

    public double getPrecioMinimo() {
        return precioMinimo;
    }

    public void setPrecioMinimo(double precioMinimo) {
        this.precioMinimo = precioMinimo;
    }

    public double getPrecioMaximo() {
        return precioMaximo;
    }

    public void setPrecioMaximo(double precioMaximo) {
        this.precioMaximo = precioMaximo;
    }

    @Override
    public String toString() {
        return "Encuesta \nPreferencia: " + preferencia
                + "\nTipo de producto: " + tipoProducto
                + "\nPrecio minimo: $" + precioMinimo
                + "\nPrecio maximo: $" + precioMaximo;
    }
}