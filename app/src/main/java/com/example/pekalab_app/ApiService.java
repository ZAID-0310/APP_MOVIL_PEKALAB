package com.example.pekalab_app;

import com.example.pekalab_app.dto.AsistenciaResponse;
import com.example.pekalab_app.dto.HorarioResponse;
import com.example.pekalab_app.dto.MarcadoRequest;

import java.util.List;
import java.util.UUID;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface ApiService {

    @POST("api/auth/login")
    Call<LoginResponse> login(@Body LoginRequest request);


    @POST("api/asistencia/marcar-entrada")
    Call<AsistenciaResponse> marcarEntrada(@Body MarcadoRequest request);

    @POST("api/asistencia/marcar-salida/{asistenciaId}")
    Call<AsistenciaResponse> marcarSalida(@Path("asistenciaId") UUID id);


    @GET("api/horarios/mi-horario/{usuarioId}")
    Call<List<HorarioResponse>> getMiHorario(@Path("usuarioId") String usuarioId);
}
