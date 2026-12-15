package com.mycompany.restauranteapp.model;

import java.io.Serializable;

/**
 * Entidad del dominio que representa a un empleado de atención en salón.
 *
 * <p>Intención: Encapsular los datos laborales y remunerativos del mesero (salario base
 * y acumulado de propinas voluntarias) junto con su asociación a {@code Usuario},
 * permitiendo gestionar su nómina operativa y controlar su acceso al sistema.</p>
 */
public class Mesero implements Serializable {

    private static final long serialVersionUID = 1L;
    private int id;
    private String nombre;
    private double salario;

    /**
     * Acumulador de propinas voluntarias recaudadas en los pedidos de salón atendidos.
     */
    private double propinas;

    /**
     * Cuenta de acceso asociada al mesero, generada por el Administrador y notificada por correo.
     */
    private Usuario usuario;

    public Mesero() {
    }

    public Mesero(int id, String nombre, double salario, Usuario usuario) {
        this.id = id;
        this.nombre = nombre;
        this.salario = salario;
        this.usuario = usuario;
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

    public double getSalario() {
        return salario;
    }

    public void setSalario(double salario) {
        this.salario = salario;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    /**
     * Incrementa el saldo acumulado de propinas del mesero al cerrar cuentas con servicio voluntario.
     */
    public void agregarPropina(double valor) {
        propinas += valor;
    }

    /**
     * Modifica la asignación salarial base del empleado desde el módulo de Administración.
     */
    public void actualizarSalarario(double nuevoSalario) {
        salario = nuevoSalario;
    }

    /**
     * Calcula la remuneración total consolidada sumando el salario base más las propinas acumuladas.
     */
    public double calcularSueldoTotal() {
        return salario + propinas;
    }

    @Override
    public String toString() {
        return "Mesero ID: " + id + " | Nombre: " + nombre + " | Salario: $" + salario;
    }
}