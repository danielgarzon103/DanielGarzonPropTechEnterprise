package com.proptech.model;

import com.proptech.enums.*;

public class CambioPrecio {
    private String codigoInmueble;
    private double precioAnterior;
    private double precioNuevo;

    public CambioPrecio(String codigoInmueble, double precioAnterior, double precioNuevo) {
        this.codigoInmueble = codigoInmueble;
        this.precioAnterior = precioAnterior;
        this.precioNuevo = precioNuevo;
    }

    public String getCodigoInmueble() { return codigoInmueble; }
    public double getPrecioAnterior() { return precioAnterior; }
    public double getPrecioNuevo() { return precioNuevo; }

    @Override
    public String toString() {
        return codigoInmueble + " | Antes: $" + precioAnterior + " | Nuevo: $" + precioNuevo;
    }
}
