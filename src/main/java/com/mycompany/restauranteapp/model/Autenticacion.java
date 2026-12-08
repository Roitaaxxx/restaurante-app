
package com.mycompany.restauranteapp.model;

import java.util.ArrayList;
import java.util.List;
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

    // CARGAR LOS USUARIOS DE LOS CLIENTES GUARDADOS
    public void cargarClientes(List<Cliente> clientes) {

        if (clientes == null) {
            return;
        }

        for (Cliente cliente : clientes) {

            if (cliente != null && cliente.getUsuario() != null) {

                Usuario usuarioGuardado = cliente.getUsuario();

                if (buscarUsuario(usuarioGuardado.getCorreo()) == null) {
                    usuarios.add(usuarioGuardado);
                }
            }
        }
    }

    public Usuario registrarCliente(String correo, String contrasena) {

        if (buscarUsuario(correo) != null) {
            return null;
        }

        // Buscar el ID mayor para generar el siguiente
        int idMayor = 1;

        for (Usuario usuario : usuarios) {

            if (usuario.getId() > idMayor) {
                idMayor = usuario.getId();
            }
        }

        int id = idMayor + 1;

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
