package com.example.pekalab_app;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.graphics.Insets;
import android.view.View;
import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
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

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private FusedLocationProviderClient fusedLocationClient;
    private TextView tvResultado, tvTiendaSeleccionada;
    private Button btnMarcar, btnVerProximos, btnVerHistorial;
    private RecyclerView rvHorarios;
    private HorarioAdapter adapter;
    private ImageButton btnLogout;
    private String usuarioIdActual = null;
    private String requerimientoIdSeleccionado = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences pref = getSharedPreferences("PekalabPrefs", MODE_PRIVATE);
        usuarioIdActual = pref.getString("usuario_id", null);
        String token = pref.getString("token", null);

        if (usuarioIdActual == null || token == null) {
            irAlLogin();
            return;
        }

        setContentView(R.layout.activity_main);

        // Pon esto dentro del onCreate, justo debajo de setContentView
        View mainView = findViewById(R.id.main);
        ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            // Esto aplica los márgenes de la hora y el menú de abajo automáticamente
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        btnLogout = (ImageButton) findViewById(R.id.btnLogout);
        btnVerProximos = findViewById(R.id.btnVerProximos);
        btnVerHistorial = findViewById(R.id.btnVerHistorial);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        tvResultado = findViewById(R.id.tvResultado);
        tvTiendaSeleccionada = findViewById(R.id.tvTiendaSeleccionada);
        btnMarcar = findViewById(R.id.btnMarcarEntrada);
        rvHorarios = findViewById(R.id.rvHorarios);

        rvHorarios.setLayoutManager(new LinearLayoutManager(this));

        adapter = new HorarioAdapter(new ArrayList<>(), horario -> {
            requerimientoIdSeleccionado = horario.getId();
            tvTiendaSeleccionada.setText("Tienda: " + horario.getTienda().getNombreTienda());

            String fechaHoy = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(new java.util.Date());
            if (horario.getFecha().equals(fechaHoy)) {
                verificarEstadoMarcado(usuarioIdActual, horario.getId());
            } else {
                deshabilitarBotonMarcado("TURNO NO DISPONIBLE HOY");
            }
        });
        rvHorarios.setAdapter(adapter);

        btnVerProximos.setOnClickListener(v -> cargarHorarios(false));
        btnVerHistorial.setOnClickListener(v -> cargarHorarios(true));

        btnLogout.setOnClickListener(v -> {
            SharedPreferences.Editor editor = pref.edit();
            editor.clear();
            editor.apply();
            irAlLogin();
        });

        cargarHorarios(false);
    }

    private void cargarHorarios(boolean esHistorial) {
        Call<List<HorarioResponse>> call;
        if (esHistorial) {
            call = RetrofitClient.getService(this).getHistorialHorarios(usuarioIdActual);
            btnVerHistorial.setBackgroundColor(Color.parseColor("#424242")); // Gris Oscuro
            btnVerProximos.setBackgroundColor(Color.parseColor("#BDBDBD")); // Gris Claro
        } else {
            call = RetrofitClient.getService(this).getHorariosProximos(usuarioIdActual);
            btnVerProximos.setBackgroundColor(Color.parseColor("#2196F3")); // Azul
            btnVerHistorial.setBackgroundColor(Color.parseColor("#BDBDBD")); // Gris Claro
        }

        call.enqueue(new Callback<List<HorarioResponse>>() {
            @Override
            public void onResponse(Call<List<HorarioResponse>> call, Response<List<HorarioResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    adapter.setHorarios(response.body(), esHistorial);
                    if (response.body().isEmpty()) {
                        Toast.makeText(MainActivity.this, "No hay registros en esta sección", Toast.LENGTH_SHORT).show();
                    }
                }
            }
            @Override
            public void onFailure(Call<List<HorarioResponse>> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Error de red: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void deshabilitarBotonMarcado(String mensaje) {
        btnMarcar.setEnabled(false);
        btnMarcar.setText(mensaje);
        btnMarcar.setBackgroundColor(Color.parseColor("#9E9E9E"));
        tvResultado.setText(mensaje);
    }

    private void verificarEstadoMarcado(String userId, String horarioId) {
        RetrofitClient.getService(this).consultarEstadoHoy(userId, horarioId).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Map<String, Object> body = response.body();
                    boolean yaMarcoEntrada = body.containsKey("marcoEntrada") && (boolean) body.get("marcoEntrada");
                    boolean yaMarcoSalida = body.containsKey("marcoSalida") && (boolean) body.get("marcoSalida");

                    if (yaMarcoSalida) {
                        btnMarcar.setEnabled(false);
                        btnMarcar.setText("JORNADA FINALIZADA");
                        btnMarcar.setBackgroundColor(Color.BLACK);
                    } else if (yaMarcoEntrada) {
                        btnMarcar.setEnabled(true);
                        btnMarcar.setText("MARCAR SALIDA");
                        btnMarcar.setBackgroundColor(Color.parseColor("#FF9800"));
                        String asistenciaId = (String) body.get("asistenciaId");
                        btnMarcar.setOnClickListener(v -> marcarSalida(asistenciaId));
                    } else {
                        btnMarcar.setEnabled(true);
                        btnMarcar.setText("MARCAR ENTRADA");
                        btnMarcar.setBackgroundColor(Color.parseColor("#4CAF50"));
                        btnMarcar.setOnClickListener(v -> obtenerUbicacionYMarcar(requerimientoIdSeleccionado));
                    }
                }
            }
            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {}
        });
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
                    verificarEstadoMarcado(usuarioIdActual, reqId);
                }
            }
            @Override
            public void onFailure(Call<AsistenciaResponse> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Falla: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void marcarSalida(String asistenciaId) {
        RetrofitClient.getService(this).marcarSalida(asistenciaId).enqueue(new Callback<AsistenciaResponse>() {
            @Override
            public void onResponse(Call<AsistenciaResponse> call, Response<AsistenciaResponse> response) {
                if (response.isSuccessful()) {
                    tvResultado.setText("✅ Salida registrada con éxito");
                    btnMarcar.setEnabled(false);
                    btnMarcar.setText("JORNADA FINALIZADA");
                    btnMarcar.setBackgroundColor(Color.BLACK);
                }
            }
            @Override
            public void onFailure(Call<AsistenciaResponse> call, Throwable t) {}
        });
    }

    private void irAlLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}