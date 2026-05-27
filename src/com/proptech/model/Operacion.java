package com.proptech.model;

import com.proptech.enums.*;

public class Operacion {
    private String id;
    private String inmuebleCodigo;
    private String clienteId;
    private String asesorId;
    private String fecha;
    private TipoOperacion tipoOperacion;
    private double valorAcordado;
    private double comision;
    private EstadoOperacion estadoOperacion;

    public Operacion(String id, String inmuebleCodigo, String clienteId, String asesorId,
                     String fecha, TipoOperacion tipoOperacion, double valorAcordado,
                     EstadoOperacion estadoOperacion) {
        this.id = id;
        this.inmuebleCodigo = inmuebleCodigo;
        this.clienteId = clienteId;
        this.asesorId = asesorId;
        this.fecha = fecha;
        this.tipoOperacion = tipoOperacion;
        this.valorAcordado = valorAcordado;
        this.comision = valorAcordado * 0.03;
        this.estadoOperacion = estadoOperacion;
    }

    public String getId() { return id; }
    public String getInmuebleCodigo() { return inmuebleCodigo; }
    public String getClienteId() { return clienteId; }
    public String getAsesorId() { return asesorId; }
    public String getFecha() { return fecha; }
    public TipoOperacion getTipoOperacion() { return tipoOperacion; }
    public double getValorAcordado() { return valorAcordado; }
    public double getComision() { return comision; }
    public EstadoOperacion getEstadoOperacion() { return estadoOperacion; }

    @Override
    public String toString() {
        return id + " | " + tipoOperacion + " | Inmueble: " + inmuebleCodigo +
                " | Cliente: " + clienteId + " | Valor: $" + valorAcordado +
                " | Comisión: $" + comision + " | Estado: " + estadoOperacion;
    }
}
