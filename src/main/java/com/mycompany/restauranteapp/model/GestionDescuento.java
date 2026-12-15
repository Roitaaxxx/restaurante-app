package com.mycompany.restauranteapp.model;

import java.util.ArrayList;
import java.time.DayOfWeek;
import java.io.Serializable;

/**
 * Gestor centralizado de políticas promocionales del restaurante.
 *
 * <p>Intención: Administrar el catálogo de reglas de {@code Descuento} mediante
 * encapsulamiento estricto (copias defensivas), garantizar que no existan promociones
 * duplicadas para una misma combinación de día y categoría, y resolver dinámicamente
 * los descuentos vigentes al liquidar un {@code Pedido}.</p>
 */
public class GestionDescuento implements Serializable {

    private ArrayList<Descuento> descuentos;

    public GestionDescuento() {
        this.descuentos = new ArrayList<>();
    }

    public GestionDescuento(ArrayList<Descuento> descuentos) {
        this.descuentos = new ArrayList<>();
        if (descuentos != null) {
            this.descuentos.addAll(descuentos);
        }
    }

    /**
     * Retorna una copia defensiva ({@code new ArrayList<>(descuentos)}) para impedir que
     * clases externas alteren directamente la colección interna sin pasar por las
     * validaciones de negocio de {@code agregarDescuento()}.
     */
    public ArrayList<Descuento> getDescuentos() {
        return new ArrayList<>(descuentos);
    }

    public void setDescuentos(ArrayList<Descuento> descuentos) {
        if (descuentos == null) {
            throw new IllegalArgumentException("La lista no puede ser nula");
        }
        this.descuentos = new ArrayList<>(descuentos);
    }

    /**
     * Registra una nueva regla promocional previa verificación de unicidad por
     * día de la semana y categoría para evitar conflictos en la liquidación de pedidos.
     */
    public void agregarDescuento(Descuento descuento) {
        if (descuento == null) {
            throw new IllegalArgumentException("El descuento no puede ser nulo");
        }

        if (!validarDescuento(descuento.getDia(), descuento.getCategoria())) {
            throw new IllegalArgumentException("Ya existe un descuento para ese dia y categoria");
        }

        this.descuentos.add(descuento);
    }

    public void eliminarDescuento(Descuento descuento) {
        if (descuento != null) {
            this.descuentos.remove(descuento);
        }
    }

    /**
     * Localiza un descuento activo que coincida exactamente con el día actual y la
     * categoría del producto evaluado durante el cálculo del total de un pedido.
     */
    public Descuento buscarDescuento(DayOfWeek dia, Categoria categoria) {
        for (Descuento descuento : descuentos) {
            if (descuento.getDia() == dia
                    && descuento.getCategoria() == categoria
                    && descuento.isActivo()) {
                return descuento;
            }
        }
        return null;
    }

    public ArrayList<Descuento> consultarDescuentos() {
        return new ArrayList<>(descuentos);
    }

    /**
     * Verifica la regla de unicidad: retorna {@code true} únicamente si no existe
     * previamente otra promoción registrada para el par ({@code dia}, {@code categoria}).
     */
    public boolean validarDescuento(DayOfWeek dia, Categoria categoria) {
        if (dia == null || categoria == null) {
            return false;
        }

        for (Descuento descuento : descuentos) {
            if (descuento.getDia() == dia && descuento.getCategoria() == categoria) {
                return false;
            }
        }

        return true;
    }
}