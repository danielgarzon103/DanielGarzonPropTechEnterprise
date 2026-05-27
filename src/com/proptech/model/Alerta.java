package com.proptech.model;

import com.proptech.enums.NivelAlerta;

public class Alerta implements Comparable<Alerta> {
    private String id;
    private String descripcion;
    private NivelAlerta nivel;
    private String moduloOrigen;

    public Alerta(String id, String descripcion, NivelAlerta nivel, String moduloOrigen) {
        this.id = id;
        this.descripcion = descripcion;
        this.nivel = nivel;
        this.moduloOrigen = moduloOrigen;
    }

    public String getId() { return id; }
    public String getDescripcion() { return descripcion; }
    public NivelAlerta getNivel() { return nivel; }
    public String getModuloOrigen() { return moduloOrigen; }

    @Override
    public int compareTo(Alerta otra) {
        return Integer.compare(otra.nivel.getPrioridad(), this.nivel.getPrioridad());
    }

    @Override
    public String toString() {
        return id + " | " + nivel + " | " + moduloOrigen + " | " + descripcion;
    }
}
