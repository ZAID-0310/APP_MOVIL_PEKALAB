package com.example.pekalab_app.dto;

public class AsistenciaResponse {
    private String status;
    private String mensaje;
    private boolean esValida;
    private String observacion;
    private String hora;


    public AsistenciaResponse(String status, String mensaje, boolean esValida, String observacion, String hora) {
        this.status = status;
        this.mensaje = mensaje;
        this.esValida = esValida;
        this.observacion = observacion;
        this.hora = hora;
    }

    public AsistenciaResponse() {
    }

    // Getters
    public String getMensaje() { return mensaje; }
    public boolean isEsValida() { return esValida; }
    public String getObservacion() { return observacion; }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }

    public void setEsValida(boolean esValida) {
        this.esValida = esValida;
    }

    public void setObservacion(String observacion) {
        this.observacion = observacion;
    }

    public void setHora(String hora) {
        this.hora = hora;
    }
}
