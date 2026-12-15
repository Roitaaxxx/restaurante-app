package com.mycompany.restauranteapp.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidad raíz (Aggregate Root) que representa la totalidad del negocio Restaurante Antojados.
 *
 * <p>Intención: Centralizar y coordinar todas las colecciones maestras del sistema
 * ({@code Menu}, mesas, pedidos históricos y activos, clientes, meseros, reservas,
 * políticas de descuento y localidades de cobertura), actuando además como objeto raíz
 * único serializado por {@code ArchivoPersistencia}.</p>
 */
public class Restaurante implements Serializable {

    private static final long serialVersionUID = 1L;
    private String nombre;
    private Menu menu;
    private List<Mesa> mesas;
    private List<Pedido> pedidos;
    private List<Cliente> clientes;
    private List<Mesero> meseros;
    private List<Reserva> reservas;
    private GestionDescuento gestionDescuentos;
    private String rutaLogo;
    private ArrayList<Localidad> localidades;

    /**
     * Inicializa el restaurante con todas sus colecciones y gestores instanciados
     * para prevenir excepciones {@code NullPointerException} en operaciones iniciales.
     */
    public Restaurante(String nombre, String rutaLogo) {
        this.nombre = nombre;
        this.rutaLogo = rutaLogo;
        this.menu = new Menu();
        this.mesas = new ArrayList<>();
        this.pedidos = new ArrayList<>();
        this.clientes = new ArrayList<>();
        this.meseros = new ArrayList<>();
        this.reservas = new ArrayList<>();
        this.gestionDescuentos = new GestionDescuento();
        this.localidades = new ArrayList<>();
    }

    /**
     * Registra una mesa en el inventario del salón evitando referencias nulas o duplicadas.
     */
    public void agregarMesa(Mesa mesa) {
        if (mesa != null && !this.mesas.contains(mesa)) {
            this.mesas.add(mesa);
        }
    }

    /**
     * Incorpora un cliente registrado al directorio maestro del restaurante.
     */
    public void agregarCliente(Cliente cliente) {
        if (cliente != null && !this.clientes.contains(cliente)) {
            this.clientes.add(cliente);
        }
    }

    /**
     * Registra un miembro del equipo de atención en salón dentro de la nómina operativa.
     */
    public void agregarMeseros(Mesero mesero) {
        if (mesero != null && !this.meseros.contains(mesero)) {
            this.meseros.add(mesero);
        }
    }

    /**
     * Almacena una orden (de salón o domicilio) en el registro general de operaciones.
     */
    public void agregarPedido(Pedido pedido) {
        if (pedido != null && !this.pedidos.contains(pedido)) {
            this.pedidos.add(pedido);
        }
    }

    /**
     * Registra una reserva programada en la agenda del establecimiento.
     */
    public void agregarReserva(Reserva reserva) {
        if (reserva != null && !this.reservas.contains(reserva)) {
            this.reservas.add(reserva);
        }
    }

    /**
     * Filtra y retorna únicamente las mesas cuyo estado actual es {@code EstadoMesa.Libre}
     * para asignar nuevos comensales en el módulo de Mesero.
     */
    public List<Mesa> consultarMesaDisponible() {
        List<Mesa> disponibles = new ArrayList<>();
        for (Mesa m : this.mesas) {
            if (m.getEstado() == EstadoMesa.Libre) {
                disponibles.add(m);
            }
        }
        return disponibles;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Menu getMenu() {
        return menu;
    }

    public void setMenu(Menu menu) {
        this.menu = menu;
    }

    public List<Mesa> getMesas() {
        return mesas;
    }

    public List<Pedido> getPedidos() {
        return pedidos;
    }

    public List<Cliente> getClientes() {
        return clientes;
    }

    public List<Mesero> getMeseros() {
        return meseros;
    }

    public List<Reserva> getReservas() {
        return reservas;
    }

    public GestionDescuento getGestionDescuentos() {
        return gestionDescuentos;
    }

    public void setGestionDescuentos(GestionDescuento gestionDescuentos) {
        this.gestionDescuentos = gestionDescuentos;
    }

    public String getRutaLogo() {
        return rutaLogo;
    }

    public void setRutaLogo(String rutaLogo) {
        this.rutaLogo = rutaLogo;
    }

    /**
     * Retorna la lista de localidades aplicando inicialización perezosa ({@code lazy init}).
     *
     * <p>Justificación: Garantiza retrocompatibilidad al deserializar archivos {@code .dat}
     * antiguos generados antes de incorporar el atributo {@code localidades}.</p>
     */
    public ArrayList<Localidad> getLocalidades() {
        if (localidades == null) {
            localidades = new ArrayList<>();
        }
        return localidades;
    }
}