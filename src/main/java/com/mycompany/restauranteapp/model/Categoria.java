package com.mycompany.restauranteapp.model;

import java.util.ArrayList;
import java.util.List;
import java.io.Serializable;

/**
 * Entidad del dominio que agrupa productos gastronómicos bajo una misma línea de la carta.
 *
 * <p>Intención: Estructurar jerárquicamente el {@code Menu} mediante una relación de
 * composición ({@code Categoria} contiene múltiples {@code Producto}), facilitando el
 * filtrado comercial tanto en la gestión administrativa como en los catálogos de
 * Mesero y Cliente.</p>
 */
public class Categoria implements Serializable {

    private String nombre;
    private String descripcion;

    /**
     * Colección encapsulada de productos pertenecientes a esta categoría.
     */
    private List<Producto> productos = new ArrayList<>();
    private String rutaImagen;

    public Categoria(String nombre, String descripcion, String rutaImagen) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.rutaImagen = rutaImagen;
    }

    /**
     * Vincula un {@code Producto} a esta categoría manteniendo integridad referencial
     * bidireccional ({@code producto.setCategoria(this)}) y evitando duplicados en la lista.
     */
    public void agregarProducto(Producto producto) {
        if (producto != null && !this.productos.contains(producto)) {
            producto.setCategoria(this);
            this.productos.add(producto);
        }
    }

    public void eliminarProducto(Producto producto) {
        this.productos.remove(producto);
    }

    /**
     * Localiza un producto dentro de la categoría comparando su nombre sin distinción
     * entre mayúsculas y minúsculas.
     */
    public Producto buscarProducto(String nombre) {
        for (Producto producto : this.productos) {
            if (producto.getNombre().equalsIgnoreCase(nombre)) {
                return producto;
            }
        }
        return null;
    }

    /**
     * Retorna la totalidad de productos de la categoría (disponibles y agotados) para
     * su administración en el módulo del Administrador.
     */
    public List<Producto> consultarProductos() {
        return this.productos;
    }

    /**
     * Filtra y retorna únicamente los productos marcados como disponibles ({@code isDisponible()}).
     *
     * <p>Justificación: Protege la operación comercial evitando que meseros o clientes
     * agreguen artículos agotados a una orden activa sin eliminar el producto del catálogo.</p>
     */
    public List<Producto> consultarProductosDisponibles() {
        List<Producto> disponibles = new ArrayList<>();
        for (Producto producto : this.productos) {
            if (producto.isDisponible()) {
                disponibles.add(producto);
            }
        }
        return disponibles;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getRutaImagen() {
        return rutaImagen;
    }

    public void setRutaImagen(String rutaImagen) {
        this.rutaImagen = rutaImagen;
    }
}