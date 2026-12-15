package com.mycompany.restauranteapp.model;

import java.io.Serializable;

/**
 * Entidad de seguridad que encapsula las credenciales y el estado de acceso de un actor del sistema.
 *
 * <p>Intención: Separar la identidad de autenticación (correo, contraseña, rol y bandera
 * de habilitación) de los datos específicos de negocio de {@code Cliente} o {@code Mesero},
 * permitiendo habilitar o revocar acceso sin perder integridad referencial en pedidos
 * o facturas históricas.</p>
 */
public class Usuario implements Serializable {

    private static final long serialVersionUID = 1L;
    private int id;
    private String correo;
    private String contrasena;
    private Rol rol;
    private boolean activo;

    public Usuario(int id, String correo, String contrasena, Rol rol, boolean activo) {
        this.id = id;
        this.correo = correo;
        this.contrasena = contrasena;
        this.rol = rol;
        this.activo = activo;
    }

    public int getId() {
        return id;
    }

    public String getCorreo() {
        return correo;
    }

    public String getContrasena() {
        return contrasena;
    }

    public Rol getRol() {
        return rol;
    }

    public boolean isActivo() {
        return activo;
    }

    /**
     * Actualiza la clave de acceso del usuario manteniendo intactos su identificador y rol.
     */
    public void cambiarContrasena(String nuevaContrasena) {
        this.contrasena = nuevaContrasena;
    }

    /**
     * Habilita el inicio de sesión para esta cuenta.
     */
    public void activarCuenta() {
        activo = true;
    }

    /**
     * Deshabilita lógicamente la cuenta (borrado lógico) para impedir futuros accesos
     * conservando la trazabilidad histórica de las operaciones realizadas por el usuario.
     */
    public void desactivarCuenta() {
        activo = false;
    }

    public boolean verificarEstado() {
        return activo;
    }
}