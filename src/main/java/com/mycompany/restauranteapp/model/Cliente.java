package com.mycompany.restauranteapp.model;

import java.util.ArrayList;
import java.io.Serializable;

/**
 * Entidad del dominio que representa a un consumidor registrado en Restaurante Antojados.
 *
 * <p>Intención: Encapsular los datos personales de contacto del cliente, asociarlo con
 * sus credenciales de acceso ({@code Usuario}) y administrar una colección flexible de
 * múltiples direcciones de entrega ({@code Direccion}) para pedidos a domicilio.</p>
 */
public class Cliente implements Serializable {

    private static final long serialVersionUID = 1L;
    private int id;
    private String nombre;
    private String telefono;

    /**
     * Asociación con la cuenta de autenticación que habilita el inicio de sesión del cliente.
     */
    private Usuario usuario;

    /**
     * Lista de direcciones registradas por el cliente; permite seleccionar distintos puntos
     * de entrega con tarifas de domicilio según su {@code Localidad}.
     */
    private ArrayList<Direccion> direccion;

    public Cliente() {
        this.direccion = new ArrayList<>();
    }

    public Cliente(int id, String nombre, String telefono, Usuario usuario, ArrayList<Direccion> direccion) {
        this.id = id;
        this.nombre = nombre;
        this.telefono = telefono;
        this.usuario = usuario;
        // Garantiza que la colección nunca sea nula incluso si se construye sin direcciones previas
        this.direccion = (direccion != null) ? direccion : new ArrayList<>();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public ArrayList<Direccion> getDireccion() {
        return direccion;
    }

    public void setDireccion(ArrayList<Direccion> direccion) {
        this.direccion = direccion;
    }

    /**
     * Actualiza de forma controlada los datos básicos de contacto del cliente desde su perfil.
     */
    public void actualizarDatos(String nombre, String telefono) {
        this.nombre = nombre;
        this.telefono = telefono;
    }

    /**
     * Incorpora una nueva dirección de entrega validando que la referencia no sea nula
     * para preservar la integridad de la colección en tiempo de ejecución.
     */
    public void agregarDireccion(Direccion nuevaDireccion) {
        if (nuevaDireccion != null) {
            direccion.add(nuevaDireccion);
        }
    }

    /**
     * Elimina una dirección existente previa verificación de pertenencia en la lista del cliente.
     */
    public void eliminarDireccion(Direccion direccionAEliminar) {
        if (direccion.contains(direccionAEliminar)) {
            direccion.remove(direccionAEliminar);
        }
    }

    /**
     * Genera una representación textual resumida del cliente mostrando su dirección principal
     * o un indicador por defecto si aún no tiene direcciones registradas.
     */
    @Override
    public String toString() {
        String nombreDir = (direccion.isEmpty()) ? "Ninguna" : direccion.get(0).getDescripcion();
        return "Cliente \nID de cliente: " + id + "\nNombre: " + nombre + "\nTelefono: " + telefono + "\nDireccion principal: " + nombreDir;
    }
}