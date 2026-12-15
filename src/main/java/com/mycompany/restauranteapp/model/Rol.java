package com.mycompany.restauranteapp.model;

/**
 * Enumeración que define los perfiles de autorización y acceso dentro del sistema.
 *
 * <p>Intención: Determinar los privilegios operativos de cada {@code Usuario} y
 * controlar el enrutamiento hacia los paneles correspondientes ({@code ADMINISTRADOR},
 * {@code MESERO} o {@code CLIENTE}) tras iniciar sesión.</p>
 */
public enum Rol {
    ADMINISTRADOR, MESERO, CLIENTE
}