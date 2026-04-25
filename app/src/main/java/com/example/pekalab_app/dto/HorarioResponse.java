package com.example.pekalab_app.dto;

import java.io.Serializable;

public class HorarioResponse implements Serializable {
    private String id; // El UUID del requerimiento
    private String fecha;
    private String horaInicio;
    private String horaFin;
    private String estado;
    private TiendaDto tienda; // Objeto anidado para los datos de la tienda

    // Clase interna para los datos de la tienda
    public static class TiendaDto {
        private String nombreTienda;
        private String direccion;

        public String getNombreTienda() { return nombreTienda; }
        public String getDireccion() { return direccion; }
    }

    // Getters para HorarioResponse
    public String getId() { return id; }
    public String getFecha() { return fecha; }
    public String getHoraInicio() { return horaInicio; }
    public String getHoraFin() { return horaFin; }
    public String getEstado() { return estado; }
    public TiendaDto getTienda() { return tienda; }
}
