package com.ruraldata.recoleccion.modelos;

public class Usuario {
    String token;
    User user;

    public String getToken() { return token; }
    public User getUser() { return user; }

    public class User {
        int id;
        String nombre;
        String email;
        String rol;

        public int getId() { return id; }
        public String getNombre() { return nombre; }
        public String getEmail() { return email; }
        public String getRol() { return rol; }
    }
}
