package com.mycompany.restauranteapp.model;

/**
 * Enumeración que define el ciclo de vida operativo de una mesa en el salón.
 *
 * <p>Intención: Restringir los estados posibles de una {@code Mesa} a valores
 * tipados y seguros en tiempo de compilación, evitando cadenas de texto libres
 * que puedan provocar inconsistencias al asignar o liberar mesas.</p>
 */
public enum EstadoMesa {
    Libre, Ocupada, Facturando
}