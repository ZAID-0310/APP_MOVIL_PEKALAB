package com.example.pekalab_app;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private EditText etUsuario, etPassword;
    private Button btnLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etUsuario = findViewById(R.id.etUsuario);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);

        btnLogin.setOnClickListener(v -> ejecutarLogin());
    }

    private void ejecutarLogin() {
        String correo = etUsuario.getText().toString().trim();
        String pass = etPassword.getText().toString().trim();

        // Validación simple para no enviar datos vacíos
        if (correo.isEmpty() || pass.isEmpty()) {
            Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        LoginRequest loginRequest = new LoginRequest(correo, pass);

        // Llamada usando el contexto 'this' para que el interceptor funcione
        RetrofitClient.getService(this).login(loginRequest).enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    LoginResponse res = response.body();

                    // Guardado de sesión con las mismas llaves que usa el Interceptor y el MainActivity
                    SharedPreferences pref = getSharedPreferences("PekalabPrefs", MODE_PRIVATE);
                    SharedPreferences.Editor editor = pref.edit();

                    // Importante: Guardamos el token con "Bearer " incluido
                    editor.putString("token", "Bearer " + res.getToken());
                    editor.putString("usuario_id", res.getId());
                    editor.putString("nombre", res.getNombre());
                    editor.apply();

                    Toast.makeText(LoginActivity.this, "¡Bienvenido " + res.getNombre() + "!", Toast.LENGTH_SHORT).show();

                    // Navegación al MainActivity corregido
                    Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                    startActivity(intent);
                    finish();
                } else {
                    // Si el servidor responde 401 o 403
                    Toast.makeText(LoginActivity.this, "Correo o contraseña incorrectos", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                Log.e("API_ERROR", "Error de conexión: " + t.getMessage());
                Toast.makeText(LoginActivity.this, "No se pudo conectar con el servidor", Toast.LENGTH_SHORT).show();
            }
        });
    }
}