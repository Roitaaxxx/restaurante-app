package com.mycompany.restauranteapp.model;

import java.util.ArrayList;

/**
 * Servicio de dominio encargado de la gestión de credenciales, registro y control de acceso.
 *
 * <p>Intención: Centralizar la validación de identidad y autorización por {@code Rol}
 * ({@code ADMINISTRADOR}, {@code MESERO}, {@code CLIENTE}), manteniendo sincronizadas
 * las cuentas persistidas en {@code Restaurante} con el proceso de inicio de sesión.</p>
 */
public class Autenticacion {

    private final ArrayList<Usuario> usuarios;

    /**
     * Inicializa el repositorio de credenciales con una cuenta maestra de Administrador
     * por defecto para garantizar el primer acceso administrativo al sistema.
     */
    public Autenticacion() {
        this.usuarios = new ArrayList<>();

        Usuario administrador = new Usuario(
            1,
            "admin@antojados.com",
            "admin123",
            Rol.ADMINISTRADOR,
            true
        );

        usuarios.add(administrador);
    }

    /**
     * Reconstruye la lista de usuarios activos a partir del estado persistido en {@code Restaurante}.
     *
     * <p>Justificación: Conserva al administrador base y recarga los clientes y meseros
     * guardados en disco evitando registros duplicados cuando se crean o desactivan cuentas
     * desde el panel administrativo durante la ejecución.</p>
     */
    public void sincronizarDesdeRestaurante(Restaurante restaurante) {
        usuarios.removeIf(u -> u.getRol() != Rol.ADMINISTRADOR);

        if (restaurante == null) {
            return;
        }
        if (restaurante.getClientes() != null) {
            for (Cliente c : restaurante.getClientes()) {
                Usuario u = c.getUsuario();
                if (u != null && u.getCorreo() != null && buscarUsuario(u.getCorreo()) == null) {
                    usuarios.add(u);
                }
            }
        }
        if (restaurante.getMeseros() != null) {
            for (Mesero m : restaurante.getMeseros()) {
                Usuario u = m.getUsuario();
                if (u != null && u.getCorreo() != null && buscarUsuario(u.getCorreo()) == null) {
                    usuarios.add(u);
                }
            }
        }
    }

    /**
     * Registra una nueva cuenta con rol {@code CLIENTE} garantizando la unicidad del correo
     * electrónico en todo el sistema antes de instanciar el usuario.
     */
    public Usuario registrarCliente(String correo, String contrasena) {
        if (buscarUsuario(correo) != null) {
            return null;
        }

        int id = usuarios.size() + 1;

        Usuario nuevoCliente = new Usuario(
            id,
            correo,
            contrasena,
            Rol.CLIENTE,
            true
        );

        usuarios.add(nuevoCliente);
        return nuevoCliente;
    }

    /**
     * Verifica la existencia del correo, el estado habilitado de la cuenta ({@code isActivo()})
     * y la coincidencia exacta de contraseña antes de conceder acceso.
     */
    public Usuario validarCredenciales(String correo, String contrasena) {
        Usuario usuario = buscarUsuario(correo);

        if (usuario == null) {
            return null;
        }

        // Bloquea el acceso a cuentas deshabilitadas por el administrador sin borrar su historial
        if (!usuario.isActivo()) {
            return null;
        }

        if (usuario.getContrasena().equals(contrasena)) {
            return usuario;
        }

        return null;
    }

    /**
     * Realiza búsqueda insensible a mayúsculas/minúsculas ({@code equalsIgnoreCase}) por correo
     * electrónico para evitar duplicidad de cuentas por variaciones tipográficas.
     */
    public Usuario buscarUsuario(String correo) {
        if (correo == null || correo.isEmpty()) {
            return null;
        }

        for (Usuario user : usuarios) {
            if (user.getCorreo() != null && user.getCorreo().equalsIgnoreCase(correo)) {
                return user;
            }
        }

        return null;
    }

    /**
     * Comprueba que un usuario autenticado y activo posea el privilegio {@code Rol} requerido
     * para operar sobre un módulo específico.
     */
    public boolean verificarPermiso(Usuario usuario, Rol rol) {
        if (usuario == null || rol == null) {
            return false;
        }

        if (!usuario.isActivo()) {
            return false;
        }

        return usuario.getRol() == rol;
    }
}