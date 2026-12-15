package com.mycompany.restauranteapp.model;

import java.time.DayOfWeek;
import java.io.Serializable;

/**
 * Entidad del dominio que modela una regla promocional aplicable a los pedidos.
 *
 * <p>Intención: Encapsular los criterios de vigencia de una promoción (porcentaje de
 * rebaja, día específico de la semana mediante {@code DayOfWeek}, categoría objetivo y
 * estado activo/inactivo), protegiendo la integridad financiera frente a porcentajes
 * o montos fuera de rango.</p>
 */
public class Descuento implements Serializable {

    private int id;
    private String nombre;
    private double porcentaje;

    /**
     * Día de la semana en el que se habilita automáticamente la promoción
     * (utiliza el enum estándar {@code DayOfWeek} para evitar errores tipográficos).
     */
    private DayOfWeek dia;

    /**
     * Categoría gastronómica asociada; si es nula, la regla puede evaluarse a nivel general.
     */
    private Categoria categoria;
    private boolean activo;

    public Descuento() {
    }

    public Descuento(int id, String nombre, double porcentaje, DayOfWeek dia, Categoria categoria, boolean activo) {
        this.id = id;
        this.porcentaje = porcentaje;
        this.nombre = nombre;
        this.categoria = categoria;
        this.activo = activo;
        this.dia = dia;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public double getPorcentaje() {
        return porcentaje;
    }

    public void setPorcentaje(double porcentaje) {
        this.porcentaje = porcentaje;
    }

    public DayOfWeek getDia() {
        return dia;
    }

    public void setDia(DayOfWeek dia) {
        this.dia = dia;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    /**
     * Calcula el valor neto tras deducir el porcentaje promocional sobre un monto base.
     *
     * <p>Justificación: Valida que el importe recibido no sea negativo para impedir
     * distorsiones contables en la liquidación de subtotales e impuestos.</p>
     */
    public double aplicarDescuento(double valor) {
        if (valor < 0) {
            throw new IllegalArgumentException("El valor no puede ser negativo");
        }
        return valor - (valor * porcentaje / 100);
    }

    public void activar() {
        activo = true;
    }

    public void desactivar() {
        activo = false;
    }

    /**
     * Actualiza el porcentaje de rebaja restringiendo el dominio matemático al intervalo [0, 100]
     * para evitar descuentos negativos (recargos ocultos) o superiores al 100% del valor del producto.
     */
    public void modificarPorcentaje(double nuevoPorcentaje) {
        if (nuevoPorcentaje < 0 || nuevoPorcentaje > 100) {
            throw new IllegalArgumentException("El porcentaje debe estar entre 0 y 100");
        }
        porcentaje = nuevoPorcentaje;
    }

    /**
     * Reasigna el día de vigencia asegurando que nunca quede una regla activa sin día definido.
     */
    public void modificarDia(DayOfWeek nuevoDia) {
        if (nuevoDia == null) {
            throw new IllegalArgumentException("El dia no puede ser nulo");
        }
        dia = nuevoDia;
    }
}