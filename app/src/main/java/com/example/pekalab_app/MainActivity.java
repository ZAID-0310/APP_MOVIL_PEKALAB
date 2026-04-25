package com.example.pekalab_app;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.pekalab_app.dto.AsistenciaResponse;
import com.example.pekalab_app.dto.HorarioResponse;
import com.example.pekalab_app.dto.MarcadoRequest;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private FusedLocationProviderClient fusedLocationClient;
    private TextView tvResultado, tvTiendaSeleccionada;
    private Button btnMarcar;
    private RecyclerView rvHorarios;

    private String usuarioIdActual = null;
    private String requerimientoIdSeleccionado = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // --- 1. VALIDACIÓN DE SESIÓN ---
        // Se hace antes de cargar la vista para redirigir rápido si no hay usuario
        SharedPreferences pref = getSharedPreferences("PekalabPrefs", MODE_PRIVATE);
        usuarioIdActual = pref.getString("usuario_id", null);
        String token = pref.getString("token", null);

        if (usuarioIdActual == null || token == null) {
            irAlLogin();
            return;
        }

        // --- 2. CONFIGURACIÓN DE LA INTERFAZ ---
        // IMPORTANTE: Primero setContentView, luego los findViewById
        setContentView(R.layout.activity_main);

        // Inicializar componentes
        Button btnLogout = findViewById(R.id.btnLogout);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        tvResultado = findViewById(R.id.tvResultado);
        tvTiendaSeleccionada = findViewById(R.id.tvTiendaSeleccionada);
        btnMarcar = findViewById(R.id.btnMarcarEntrada);
        rvHorarios = findViewById(R.id.rvHorarios);

        rvHorarios.setLayoutManager(new LinearLayoutManager(this));

        // --- 3. LÓGICA DE CIERRE DE SESIÓN ---
        btnLogout.setOnClickListener(v -> {
            // Borrar datos guardados
            SharedPreferences.Editor editor = pref.edit();
            editor.clear();
            editor.apply();

            // Regresar al login
            irAlLogin();
        });

        // --- 4. CARGAR DATOS Y EVENTOS ---
        cargarHorariosDelDia(usuarioIdActual);

        btnMarcar.setOnClickListener(v -> {
            if (requerimientoIdSeleccionado != null) {
                obtenerUbicacionYMarcar(requerimientoIdSeleccionado);
            } else {
                Toast.makeText(this, "Por favor, selecciona un horario primero", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void irAlLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void cargarHorariosDelDia(String usuarioId) {
        RetrofitClient.getService(this).getMiHorario(usuarioId).enqueue(new Callback<List<HorarioResponse>>() {
            @Override
            public void onResponse(Call<List<HorarioResponse>> call, Response<List<HorarioResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    configurarLista(response.body());
                } else {
                    Toast.makeText(MainActivity.this, "No tienes turnos pendientes para hoy", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<HorarioResponse>> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Error de red: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void configurarLista(List<HorarioResponse> lista) {
        // Obtenemos la fecha de hoy en formato String (Ajusta el formato según tu BD, ej: "yyyy-MM-dd")
        String fechaHoy = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(new java.util.Date());

        HorarioAdapter adapter = new HorarioAdapter(lista, horario -> {
            requerimientoIdSeleccionado = horario.getId();
            tvTiendaSeleccionada.setText("Tienda: " + horario.getTienda().getNombreTienda());

            // --- LÓGICA DE HABILITACIÓN ---
            // Comparamos la fecha del turno con la fecha de hoy
            if (horario.getFecha().equals(fechaHoy)) {
                // Es de hoy: Habilitamos botón
                btnMarcar.setEnabled(true);
                btnMarcar.setBackgroundColor(Color.parseColor("#4CAF50")); // Verde
                tvTiendaSeleccionada.setTextColor(Color.parseColor("#1B5E20"));
                tvResultado.setText("Turno de hoy seleccionado. Pulse para marcar.");
            } else {
                // No es de hoy: Deshabilitamos botón
                btnMarcar.setEnabled(false);
                btnMarcar.setBackgroundColor(Color.parseColor("#9E9E9E")); // Gris
                tvTiendaSeleccionada.setTextColor(Color.RED);
                tvResultado.setText("Este turno es para el día: " + horario.getFecha());
                Toast.makeText(this, "Solo puedes marcar asistencia en turnos de hoy", Toast.LENGTH_SHORT).show();
            }
        });
        rvHorarios.setAdapter(adapter);
    }

    private void obtenerUbicacionYMarcar(String requerimientoId) {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 100);
            return;
        }

        fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
            if (location != null) {
                enviarAlBackend(location.getLatitude(), location.getLongitude(), requerimientoId);
            } else {
                Toast.makeText(this, "No se pudo obtener el GPS. Activa la ubicación.", Toast.LENGTH_LONG).show();
            }
        });
    }

    private void enviarAlBackend(double lat, double lon, String reqId) {
        MarcadoRequest request = new MarcadoRequest(usuarioIdActual, reqId, lat, lon);

        RetrofitClient.getService(this).marcarEntrada(request).enqueue(new Callback<AsistenciaResponse>() {
            @Override
            public void onResponse(Call<AsistenciaResponse> call, Response<AsistenciaResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    AsistenciaResponse res = response.body();
                    String msj = res.isEsValida() ? "✅ Marcado Válido" : "❌ Fuera de Rango";
                    tvResultado.setText(msj + ": " + res.getObservacion());
                    Toast.makeText(MainActivity.this, msj, Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(MainActivity.this, "Error en el servidor: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<AsistenciaResponse> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Falla de conexión: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}