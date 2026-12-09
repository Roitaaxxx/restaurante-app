package com.mycompany.restauranteapp.model;

import java.util.ArrayList;

public class Autenticacion {

    private final ArrayList<Usuario> usuarios;

    public Autenticacion() {
        this.usuarios = new ArrayList<>();

        // Crear administrador inicial
        Usuario administrador = new Usuario(
            1,
            "admin@antojados.com",
            "admin123",
            Rol.ADMINISTRADOR,
            true
        );

        usuarios.add(administrador);
    }

    public void sincronizarDesdeRestaurante(Restaurante restaurante) {
        // Conservar solo el administrador inicial y reconstruir desde el archivo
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

    public Usuario validarCredenciales(String correo, String contrasena) {

        Usuario usuario = buscarUsuario(correo);

        if (usuario == null) {
            return null;
        }

        if (!usuario.isActivo()) {
            return null;
        }

        if (usuario.getContrasena().equals(contrasena)) {
            return usuario;
        }

        return null;
    }

    public Usuario buscarUsuario(String correo) {

        if (correo == null || correo.isEmpty()) {
            return null;
        }

        for (Usuario user : usuarios) {

            if (user.getCorreo() != null &&
                user.getCorreo().equalsIgnoreCase(correo)) {

                return user;
            }
        }

        return null;
    }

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