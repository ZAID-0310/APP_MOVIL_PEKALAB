package com.example.pekalab_app;

import com.example.pekalab_app.dto.AsistenciaResponse;
import com.example.pekalab_app.dto.HorarioResponse;
import com.example.pekalab_app.dto.MarcadoRequest;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;

/**
 * Interfaz de Retrofit para el Sistema Pekalaba
 */
public interface ApiService {

    // --- AUTENTICACIÓN ---

    @POST("api/auth/login")
    Call<LoginResponse> login(@Body LoginRequest request);


    // --- GESTIÓN DE HORARIOS (MOTORIZADO) ---

    /**
     * PESTAÑA PRINCIPAL: Trae horarios de hoy y futuros que están pendientes de marcar.
     */
    @GET("api/horarios/proximos/{usuarioId}")
    Call<List<HorarioResponse>> getHorariosProximos(@Path("usuarioId") String usuarioId);

    /**
     * PESTAÑA HISTORIAL: Trae todos los horarios pasados del motorizado.
     */
    @GET("api/horarios/historial/{usuarioId}")
    Call<List<HorarioResponse>> getHistorialHorarios(@Path("usuarioId") String usuarioId);

    /**
     * Endpoint general (Opcional, si aún lo usas en alguna vista)
     */
    @GET("api/horarios/mi-horario/{usuarioId}")
    Call<List<HorarioResponse>> getMiHorario(@Path("usuarioId") String usuarioId);


    // --- ASISTENCIA Y MARCADO GPS ---

    @POST("api/asistencia/marcar-entrada")
    Call<AsistenciaResponse> marcarEntrada(@Body MarcadoRequest request);

    /**
     * Finaliza el turno actual. Se usa el ID de la asistencia generada al entrar.
     */
    @POST("api/asistencia/marcar-salida/{asistenciaId}")
    Call<AsistenciaResponse> marcarSalida(@Path("asistenciaId") String asistenciaId);

    /**
     * VALIDACIÓN: Verifica si el motorizado ya realizó marcas para un horario específico.
     * Evita errores de "Requerimiento no encontrado" o duplicados.
     */
    @GET("api/asistencia/estado-hoy/{usuarioId}/{horarioId}")
    Call<Map<String, Object>> consultarEstadoHoy(
            @Path("usuarioId") String usuarioId,
            @Path("horarioId") String horarioId
    );
}