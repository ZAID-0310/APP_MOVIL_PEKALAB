package com.example.pekalab_app;

public class LoginResponse {
    private String token;
    private String rol;
    private String nombre;
    private String id; // CAMBIADO: De Long a String para soportar el UUID de Postgres

    // Getters
    public String getToken() { return token; }
    public String getRol() { return rol; }
    public String getNombre() { return nombre; }
    public String getId() { return id; }
}