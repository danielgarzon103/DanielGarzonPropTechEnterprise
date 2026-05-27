package com.proptech.enums;

public enum NivelAlerta {
    BAJA(1), MEDIA(2), ALTA(3), CRITICA(4);

    private int prioridad;

    NivelAlerta(int prioridad) {
        this.prioridad = prioridad;
    }

    public int getPrioridad() {
        return prioridad;
    }
}
