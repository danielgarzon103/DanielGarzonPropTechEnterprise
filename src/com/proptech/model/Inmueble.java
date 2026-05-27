package com.proptech.model;

import com.proptech.enums.*;

public class Inmueble {
    private String codigo;
    private String direccion;
    private String ciudad;
    private String zona;
    private TipoInmueble tipo;
    private Finalidad finalidad;
    private double precio;
    private double area;
    private int habitaciones;
    private int banios;
    private EstadoInmueble estado;
    private boolean disponible;
    private String asesorId;
    private int visitas;
    private int cambiosPrecio;

    public Inmueble(String codigo, String direccion, String ciudad, String zona,
                    TipoInmueble tipo, Finalidad finalidad, double precio, double area,
                    int habitaciones, int banios, EstadoInmueble estado,
                    boolean disponible, String asesorId) {
        this.codigo = codigo;
        this.direccion = direccion;
        this.ciudad = ciudad;
        this.zona = zona;
        this.tipo = tipo;
        this.finalidad = finalidad;
        this.precio = precio;
        this.area = area;
        this.habitaciones = habitaciones;
        this.banios = banios;
        this.estado = estado;
        this.disponible = disponible;
        this.asesorId = asesorId;
        this.visitas = 0;
        this.cambiosPrecio = 0;
    }

    public String getCodigo() { return codigo; }
    public String getDireccion() { return direccion; }
    public String getCiudad() { return ciudad; }
    public String getZona() { return zona; }
    public TipoInmueble getTipo() { return tipo; }
    public Finalidad getFinalidad() { return finalidad; }
    public double getPrecio() { return precio; }
    public double getArea() { return area; }
    public int getHabitaciones() { return habitaciones; }
    public int getBanios() { return banios; }
    public EstadoInmueble getEstado() { return estado; }
    public boolean isDisponible() { return disponible; }
    public String getAsesorId() { return asesorId; }
    public int getVisitas() { return visitas; }
    public int getCambiosPrecio() { return cambiosPrecio; }

    public void setPrecio(double precio) {
        this.precio = precio;
        this.cambiosPrecio++;
    }

    public void restaurarPrecio(double precio) {
        this.precio = precio;
    }

    public void setDisponible(boolean disponible) { this.disponible = disponible; }
    public void setEstado(EstadoInmueble estado) { this.estado = estado; }
    public void incrementarVisitas() { visitas++; }

    public boolean coincideCon(String zona, TipoInmueble tipo, Finalidad finalidad,
                               double presupuestoMaximo, int habitacionesMinimas) {
        return disponible
                && this.zona.equalsIgnoreCase(zona)
                && this.tipo == tipo
                && this.finalidad == finalidad
                && this.precio <= presupuestoMaximo
                && this.habitaciones >= habitacionesMinimas;
    }

    @Override
    public String toString() {
        return codigo + " | " + tipo + " | " + finalidad + " | " + zona +
                " | $" + precio + " | Hab: " + habitaciones + " | Disponible: " + disponible;
    }
}
