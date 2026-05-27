package com.proptech.model;

import com.proptech.enums.*;

public class Visita implements Comparable<Visita> {
    private String id;
    private String clienteId;
    private String inmuebleCodigo;
    private String fecha;
    private String hora;
    private String asesorId;
    private EstadoVisita estado;
    private int prioridad;
    private String observaciones;

    public Visita(String id, String clienteId, String inmuebleCodigo, String fecha,
                  String hora, String asesorId, EstadoVisita estado, int prioridad) {
        this.id = id;
        this.clienteId = clienteId;
        this.inmuebleCodigo = inmuebleCodigo;
        this.fecha = fecha;
        this.hora = hora;
        this.asesorId = asesorId;
        this.estado = estado;
        this.prioridad = prioridad;
        this.observaciones = "";
    }

    public String getId() { return id; }
    public String getClienteId() { return clienteId; }
    public String getInmuebleCodigo() { return inmuebleCodigo; }
    public String getFecha() { return fecha; }
    public String getHora() { return hora; }
    public String getAsesorId() { return asesorId; }
    public EstadoVisita getEstado() { return estado; }
    public int getPrioridad() { return prioridad; }
    public String getObservaciones() { return observaciones; }

    public void setFecha(String fecha) { this.fecha = fecha; }
    public void setHora(String hora) { this.hora = hora; }

    public void setEstado(EstadoVisita estado) { this.estado = estado; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }

    @Override
    public int compareTo(Visita otra) {
        return Integer.compare(otra.prioridad, this.prioridad);
    }

    @Override
    public String toString() {
        return id + " | Cliente: " + clienteId + " | Inmueble: " + inmuebleCodigo +
                " | " + fecha + " " + hora + " | Estado: " + estado + " | Prioridad: " + prioridad;
    }
}
