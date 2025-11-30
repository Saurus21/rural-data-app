package com.ruraldata.recoleccion.modelos;

import java.util.List;

public class SincronizacionRequest {
    private List<Lectura> lecturas;

    public SincronizacionRequest(List<Lectura> lecturas) {
        this.lecturas = lecturas;
    }

    public List<Lectura> getLecturas() {
        return lecturas;
    }
}
