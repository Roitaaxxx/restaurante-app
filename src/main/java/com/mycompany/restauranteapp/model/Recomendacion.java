package com.mycompany.restauranteapp.model;

import java.io.Serializable;

/**
 * Servicio del dominio encargado de sugerir platos del menú a partir de las preferencias del cliente.
 *
 * <p>Intención: Evaluar los criterios registrados en una {@code Encuesta} (categoría deseada
 * y banda de presupuesto mínimo/máximo) contra la oferta activa del {@code Menu}, aplicando
 * una estrategia de búsqueda en dos etapas para maximizar la probabilidad de encontrar una
 * sugerencia disponible dentro del rango económico del comensal.</p>
 */
public class Recomendacion implements Serializable {

    /**
     * Selecciona un {@code Producto} disponible acorde al presupuesto del cliente.
     *
     * <p>Justificación: Primero prioriza la categoría solicitada explícitamente en la encuesta;
     * si ningún producto de esa línea cumple con el rango de precios o está agotado, ejecuta
     * una búsqueda de respaldo sobre el resto de categorías disponibles del menú antes de
     * retornar {@code null}.</p>
     */
    public Producto recomendarProducto(Encuesta encuesta, Menu menu) {
        if (encuesta == null || menu == null) {
            return null;
        }

        // Fase 1: Coincidencia exacta por categoría preferida y rango de precio
        Categoria categoria = menu.buscarCategoria(encuesta.getTipoProducto());
        if (categoria != null) {
            for (Producto p : categoria.consultarProductosDisponibles()) {
                if (p.getPrecio() >= encuesta.getPrecioMinimo()
                        && p.getPrecio() <= encuesta.getPrecioMaximo()) {
                    return p;
                }
            }
        }

        // Fase 2 (Fallback): Búsqueda global en todas las categorías disponibles dentro del presupuesto
        for (Categoria c : menu.consultarCategorias()) {
            for (Producto p : c.consultarProductosDisponibles()) {
                if (p.getPrecio() >= encuesta.getPrecioMinimo()
                        && p.getPrecio() <= encuesta.getPrecioMaximo()) {
                    return p;
                }
            }
        }

        return null;
    }
}