package com.ruraldata.recoleccion.modelos;

import com.google.gson.annotations.SerializedName;

public class Lectura {
    @SerializedName("medidor_id")
    private int medidor_id;

    double valor;
    String observacion;

    @SerializedName("fecha")
    String fecha;

    public Lectura(int medidor_id, double valor, String observacion, String fecha) {
        this.medidor_id = medidor_id;
        this.valor = valor;
        this.observacion = observacion;
        this.fecha = fecha;
    }
}