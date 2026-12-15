package com.mycompany.restauranteapp.model;

import java.io.Serializable;

/**
 * Entidad del dominio que representa un plato, bebida o artículo comercializable de la carta.
 *
 * <p>Intención: Encapsular los atributos comerciales y multimedia de cada ítem del menú
 * (identificador, nombre, descripción, precio vigente, disponibilidad operativa y ruta
 * de imagen), manteniendo su asociación con la {@code Categoria} a la que pertenece.</p>
 */
public class Producto implements Serializable {

    private String nombre;
    private String descripcion;
    private double precio;
    private boolean disponible;
    private int id;
    private String rutaImagen;

    /**
     * Referencia bidireccional hacia la categoría contenedora; indispensable para evaluar
     * si aplican descuentos por categoría al liquidar un pedido.
     */
    private Categoria categoria;

    public Producto() {
    }

    public Producto(String nombre, String descripcion, double precio, boolean disponible, int id, String rutaImagen) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precio = precio;
        this.disponible = disponible;
        this.id = id;
        this.rutaImagen = rutaImagen;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public double getPrecio() {
        return precio;
    }

    public boolean isDisponible() {
        return disponible;
    }

    public int getId() {
        return id;
    }

    public String getRutaImagen() {
        return rutaImagen;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /**
     * Actualiza el precio de venta protegiendo la integridad del catálogo frente a valores
     * nulos o negativos ({@code precio > 0}).
     */
    public void setPrecio(double precio) {
        if (precio > 0) {
            this.precio = precio;
        }
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    /**
     * Vincula el producto a una categoría obligatoria para garantizar que todo artículo
     * tenga clasificación dentro del menú y del motor de descuentos.
     */
    public void setCategoria(Categoria categoria) {
        if (categoria == null) {
            throw new IllegalArgumentException("La categoria no puede ser nula");
        }
        this.categoria = categoria;
    }

    public void marcarDisponible() {
        disponible = true;
    }

    public void marcarNoDisponible() {
        disponible = false;
    }

    public void modificarPrecio(double nuevoPrecio) {
        if (nuevoPrecio > 0) {
            precio = nuevoPrecio;
        }
    }

    public void modificarDescripcion(String nuevaDescripcion) {
        descripcion = nuevaDescripcion;
    }

    public void setRutaImagen(String rutaImagen) {
        this.rutaImagen = rutaImagen;
    }

    @Override
    public String toString() {
        return "Producto: " + nombre + " | ID: " + id + " | Precio: $" + precio + " | Disponible: " + disponible;
    }
}