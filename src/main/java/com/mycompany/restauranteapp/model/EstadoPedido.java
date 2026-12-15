package com.mycompany.restauranteapp.model;

/**
 * Enumeración que controla el ciclo de vida comercial de una orden ({@code Pedido}).
 *
 * <p>Intención: Distinguir de forma inequívoca entre pedidos activos susceptibles
 * de modificación ({@code ABIERTO}) y pedidos liquidados/facturados ({@code CERRADO}),
 * determinando qué órdenes aparecen en cuentas activas frente al historial.</p>
 */
public enum EstadoPedido {
    ABIERTO, CERRADO;
}