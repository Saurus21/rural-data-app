package com.ruraldata.recoleccion.ui.login;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.ruraldata.recoleccion.R;
import com.ruraldata.recoleccion.api.ApiClient;
import com.ruraldata.recoleccion.api.AguaRuralApi;
import com.ruraldata.recoleccion.modelos.LoginRequest;
import com.ruraldata.recoleccion.modelos.Usuario;
import com.ruraldata.recoleccion.ui.dashboard.DashboardActivity;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin;
    private AguaRuralApi apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // omitir login si ya hay un token
        if (getToken() != null) {
            irADashboard();
            return;
        }

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);

        apiService = ApiClient.getRetrofitInstance(this).create(AguaRuralApi.class);

        btnLogin.setOnClickListener(v -> intentarLogin());
    }

    private void intentarLogin() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            // Toast.makeText(this, "Por favor, ingrese su correo electrónico y contraseña", Toast.LENGTH_SHORT).show();
            mostrarAlerta("Error", "Por favor, ingrese su correo electrónico y contraseña");
            return;
        }

        btnLogin.setEnabled(false); // deshabilitar boton
        LoginRequest loginRequest = new LoginRequest(email, password);

        apiService.login(loginRequest).enqueue(new Callback<Usuario>() {
            @Override
            public void onResponse(Call<Usuario> call, Response<Usuario> response) {
                btnLogin.setEnabled(true); // habilitar boton

                if (response.isSuccessful() && response.body() != null) {
                    guardarToken(response.body().getToken(), response.body());
                    irADashboard();
                } else {
                    mostrarAlerta("Error", "Credenciales inválidas.");

                }
            }

            @Override
            public void onFailure(Call<Usuario> call, Throwable t) {
                btnLogin.setEnabled(true); // habilitar boton
                mostrarAlerta("Error", "No se pudo conectar al servidor.\n" + t.getMessage());
            }
        });
    }

    private void guardarToken(String token, Usuario usuario) {
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        editor.putString("auth_token", token);

        // otros datos utiles
        editor.putInt("user_id", usuario.getUser().getId());
        editor.putString("user_name", usuario.getUser().getNombre());
        editor.putString("user_rol", usuario.getUser().getRol());

        editor.apply();
    }

    private String getToken() {
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        return prefs.getString("auth_token", null);
    }

    private void irADashboard() {
        Intent intent = new Intent(LoginActivity.this, DashboardActivity.class);
        startActivity(intent);
        finish(); // cerrar login
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        mostrarAlerta(titulo, mensaje, null);
    }

    private void mostrarAlerta(String titulo, String mensaje, Runnable onConfirm) {
        if (isFinishing() || isDestroyed()) {
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle(titulo)
                .setMessage(mensaje)
                .setPositiveButton("Aceptar", (dialog, which) -> {
                    if (onConfirm != null) {
                        onConfirm.run();
                    }
                    dialog.dismiss(); // cerrar dialog
                })
                .setCancelable(false)
                .show();
    }
}
