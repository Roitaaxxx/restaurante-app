package com.mycompany.restauranteapp.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidad raíz de la carta gastronómica del restaurante.
 *
 * <p>Intención: Actuar como contenedor principal de composición sobre las instancias
 * de {@code Categoria}, centralizando las operaciones de registro, eliminación y
 * búsqueda insensible a mayúsculas/minúsculas para toda la aplicación.</p>
 */
public class Menu implements Serializable {

    /**
     * Colección encapsulada de categorías que estructuran la oferta comercial.
     */
    private List<Categoria> categorias;

    public Menu() {
        this.categorias = new ArrayList<>();
    }

    /**
     * Registra una nueva categoría verificando que no sea nula y evitando duplicados
     * dentro de la carta.
     */
    public void agregarCategoria(Categoria categoria) {
        if (categoria != null && !categorias.contains(categoria)) {
            categorias.add(categoria);
        }
    }

    public void eliminarCategoria(Categoria categoria) {
        categorias.remove(categoria);
    }

    /**
     * Localiza una categoría por nombre comparando sin distinción entre mayúsculas y
     * minúsculas ({@code equalsIgnoreCase}) para evitar fallos en búsquedas o filtros.
     */
    public Categoria buscarCategoria(String nombre) {
        if (nombre == null) {
            return null;
        }
        for (Categoria c : categorias) {
            if (c.getNombre().equalsIgnoreCase(nombre)) {
                return c;
            }
        }
        return null;
    }

    public List<Categoria> consultarCategorias() {
        return categorias;
    }
}