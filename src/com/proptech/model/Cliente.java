package com.proptech.model;

import com.proptech.enums.*;

import java.util.LinkedList;

public class Cliente {
    private String identificacion;
    private String nombre;
    private String correo;
    private String telefono;
    private TipoCliente tipoCliente;
    private double presupuesto;
    private String zonaInteres;
    private TipoInmueble tipoInmuebleDeseado;
    private Finalidad finalidadDeseada;
    private int habitacionesMinimas;
    private EstadoBusqueda estadoBusqueda;

    private LinkedList<String> favoritos;
    private LinkedList<String> historialConsultas;
    private LinkedList<String> inmueblesVisitados;
    private LinkedList<String> inmueblesDescartados;

    public Cliente(String identificacion, String nombre, String correo, String telefono,
                   TipoCliente tipoCliente, double presupuesto, String zonaInteres,
                   TipoInmueble tipoInmuebleDeseado, Finalidad finalidadDeseada,
                   int habitacionesMinimas, EstadoBusqueda estadoBusqueda) {
        this.identificacion = identificacion;
        this.nombre = nombre;
        this.correo = correo;
        this.telefono = telefono;
        this.tipoCliente = tipoCliente;
        this.presupuesto = presupuesto;
        this.zonaInteres = zonaInteres;
        this.tipoInmuebleDeseado = tipoInmuebleDeseado;
        this.finalidadDeseada = finalidadDeseada;
        this.habitacionesMinimas = habitacionesMinimas;
        this.estadoBusqueda = estadoBusqueda;
        this.favoritos = new LinkedList<>();
        this.historialConsultas = new LinkedList<>();
        this.inmueblesVisitados = new LinkedList<>();
        this.inmueblesDescartados = new LinkedList<>();
    }

    public String getIdentificacion() { return identificacion; }
    public String getNombre() { return nombre; }
    public String getCorreo() { return correo; }
    public String getTelefono() { return telefono; }
    public TipoCliente getTipoCliente() { return tipoCliente; }
    public double getPresupuesto() { return presupuesto; }
    public String getZonaInteres() { return zonaInteres; }
    public TipoInmueble getTipoInmuebleDeseado() { return tipoInmuebleDeseado; }
    public Finalidad getFinalidadDeseada() { return finalidadDeseada; }
    public int getHabitacionesMinimas() { return habitacionesMinimas; }
    public EstadoBusqueda getEstadoBusqueda() { return estadoBusqueda; }
    public LinkedList<String> getFavoritos() { return favoritos; }
    public LinkedList<String> getHistorialConsultas() { return historialConsultas; }
    public LinkedList<String> getInmueblesVisitados() { return inmueblesVisitados; }
    public LinkedList<String> getInmueblesDescartados() { return inmueblesDescartados; }

    public void agregarFavorito(String codigoInmueble) {
        if (!favoritos.contains(codigoInmueble)) favoritos.add(codigoInmueble);
    }

    public void agregarConsulta(String codigoInmueble) {
        historialConsultas.add(codigoInmueble);
    }

    public void agregarVisitado(String codigoInmueble) {
        inmueblesVisitados.add(codigoInmueble);
    }

    public void marcarDescartado(String codigoInmueble) {
        if (!inmueblesDescartados.contains(codigoInmueble)) inmueblesDescartados.add(codigoInmueble);
    }

    public int probabilidadCierre() {
        int puntos = 0;
        if (tipoCliente == TipoCliente.VIP) puntos += 30;
        if (estadoBusqueda == EstadoBusqueda.ACTIVA) puntos += 25;
        if (favoritos.size() >= 2) puntos += 15;
        if (inmueblesVisitados.size() >= 2) puntos += 20;
        if (historialConsultas.size() >= 3) puntos += 10;
        return Math.min(puntos, 100);
    }

    @Override
    public String toString() {
        return identificacion + " | " + nombre + " | " + tipoCliente + " | $" + presupuesto +
                " | Busca: " + tipoInmuebleDeseado + " en " + zonaInteres +
                " | Cierre: " + probabilidadCierre() + "%";
    }
}
