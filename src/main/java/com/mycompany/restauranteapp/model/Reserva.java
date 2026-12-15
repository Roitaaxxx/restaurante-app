package com.mycompany.restauranteapp.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.io.Serializable;
import java.util.UUID;

/**
 * Entidad del dominio que modela una reservación de mesa programada por un cliente.
 *
 * <p>Intención: Encapsular la fecha, hora, número de comensales y código único de
 * seguimiento ({@code idReserva}), permitiendo gestionar el ciclo de vida de la cita
 * gastronómica y su eventual cancelación sin eliminar el registro histórico.</p>
 */
public class Reserva implements Serializable {

    private String idReserva;
    private LocalDate fecha;
    private LocalTime hora;
    private int numPersonas;

    /**
     * Inicializa una reserva generando automáticamente un identificador alfanumérico corto
     * con prefijo {@code RVA-} derivado de {@code UUID} para evitar colisiones entre reservas.
     */
    public Reserva(LocalDate fecha, LocalTime hora, int numPersonas) {
        this.idReserva = "RVA-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        this.fecha = fecha;
        this.hora = hora;
        this.numPersonas = numPersonas;
    }

    /**
     * Construye un resumen legible de los datos de la reserva para mostrar en confirmaciones
     * e historial del cliente.
     */
    public String detallesReserva() {
        return "Reserva \nID de reserva: " + idReserva
                + "\nFecha: " + fecha
                + "\nHora: " + hora
                + "\nNumero de personas: " + numPersonas;
    }

    /**
     * Marca la reserva como cancelada de forma idempotente (evita concatenar múltiples veces
     * el sufijo {@code - CANCELADA} si el método se invoca más de una vez).
     */
    public void cancelarReserva() {
        if (!this.idReserva.endsWith(" - CANCELADA")) {
            this.idReserva += " - CANCELADA";
        }
    }

    public String getIdReserva() {
        return idReserva;
    }

    public void setIdReserva(String idReserva) {
        this.idReserva = idReserva;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public LocalTime getHora() {
        return hora;
    }

    public void setHora(LocalTime hora) {
        this.hora = hora;
    }

    public int getNumPersonas() {
        return numPersonas;
    }

    public void setNumPersonas(int numPersonas) {
        this.numPersonas = numPersonas;
    }
}