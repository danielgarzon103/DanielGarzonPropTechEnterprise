package com.proptech.model;

import com.proptech.enums.*;

import java.util.LinkedList;

public class Asesor {
    private String identificacion;
    private String nombre;
    private String contacto;
    private String zonaAsignada;
    private int cierresRealizados;
    private LinkedList<String> inmueblesAsignados;
    private LinkedList<Visita> visitasAgendadas;

    public Asesor(String identificacion, String nombre, String contacto, String zonaAsignada) {
        this.identificacion = identificacion;
        this.nombre = nombre;
        this.contacto = contacto;
        this.zonaAsignada = zonaAsignada;
        this.cierresRealizados = 0;
        this.inmueblesAsignados = new LinkedList<>();
        this.visitasAgendadas = new LinkedList<>();
    }

    public String getIdentificacion() { return identificacion; }
    public String getNombre() { return nombre; }
    public String getContacto() { return contacto; }
    public String getZonaAsignada() { return zonaAsignada; }
    public int getCierresRealizados() { return cierresRealizados; }
    public int getCargaVisitas() { return visitasAgendadas.size(); }
    public LinkedList<String> getInmueblesAsignados() { return inmueblesAsignados; }

    public void agregarInmueble(String codigoInmueble) {
        if (!inmueblesAsignados.contains(codigoInmueble)) inmueblesAsignados.add(codigoInmueble);
    }

    public void agregarVisita(Visita visita) {
        visitasAgendadas.add(visita);
    }

    public void registrarCierre() {
        cierresRealizados++;
    }

    public double efectividad() {
        if (visitasAgendadas.isEmpty()) return 0;
        return (cierresRealizados * 100.0) / visitasAgendadas.size();
    }

    @Override
    public String toString() {
        return identificacion + " | " + nombre + " | Zona: " + zonaAsignada +
                " | Visitas: " + getCargaVisitas() + " | Cierres: " + cierresRealizados +
                " | Efectividad: " + String.format("%.1f", efectividad()) + "%";
    }
}
