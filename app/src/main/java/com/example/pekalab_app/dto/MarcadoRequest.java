package com.example.pekalab_app.dto;

public class MarcadoRequest {
    private String usuarioId;      // Lo enviamos como String (el UUID se convierte solo)
    private String requerimientoId; // Lo enviamos como String
    private Double latitud;
    private Double longitud;

    public MarcadoRequest(String usuarioId, String requerimientoId, Double latitud, Double longitud) {
        this.usuarioId = usuarioId;
        this.requerimientoId = requerimientoId;
        this.latitud = latitud;
        this.longitud = longitud;
    }

    public MarcadoRequest() {
    }

    public String getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(String usuarioId) {
        this.usuarioId = usuarioId;
    }

    public String getRequerimientoId() {
        return requerimientoId;
    }

    public void setRequerimientoId(String requerimientoId) {
        this.requerimientoId = requerimientoId;
    }

    public Double getLatitud() {
        return latitud;
    }

    public void setLatitud(Double latitud) {
        this.latitud = latitud;
    }

    public Double getLongitud() {
        return longitud;
    }

    public void setLongitud(Double longitud) {
        this.longitud = longitud;
    }
}