package com.ruraldata.recoleccion.modelos;

import java.io.Serializable;

public class Medidor implements Serializable {
    private int medidor_id;
    private String serial;
    private String ubicacion;
    private boolean activo;
    private int user_id;

    // getters
    public int getMedidor_id() { return medidor_id; }
    public String getSerial() { return serial; }
    public String getUbicacion() { return ubicacion; }
    public boolean isActivo() { return activo; }
    public int getUser_id() { return user_id; }
}
