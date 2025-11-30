package com.ruraldata.recoleccion.ui.sincronizar;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.ruraldata.recoleccion.R;
import com.ruraldata.recoleccion.api.ApiClient;
import com.ruraldata.recoleccion.api.AguaRuralApi;
import com.ruraldata.recoleccion.database.AppDatabase;
import com.ruraldata.recoleccion.database.LecturaPendiente;
import com.ruraldata.recoleccion.modelos.Lectura;
import com.ruraldata.recoleccion.modelos.SincronizacionRequest;

import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SincronizarActivity extends AppCompatActivity {

    private ProgressBar progressBar;
    private Button btnSincronizar;
    private TextView tvDescripcion;
    private AppDatabase db;
    private AguaRuralApi apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sincronizar);

        btnSincronizar = findViewById(R.id.btnSincronizar);
        progressBar = findViewById(R.id.progressBar);
        tvDescripcion = findViewById(R.id.tvDescripcion);

        db = AppDatabase.getInstance(this);
        apiService = ApiClient.getRetrofitInstance(this).create(AguaRuralApi.class);

        verificarPendientes();

        btnSincronizar.setOnClickListener(v -> iniciarSincronizacion());
    }

    private void verificarPendientes() {
        new Thread(() -> {
            int cantidad = db.lecturaPendienteDao().getLecturasNoSincronizadas().size();
            runOnUiThread(() -> {
                if (cantidad > 0) {
                    tvDescripcion.setText("Hay " + cantidad + " lecturas pendientes de sincronizar");
                    btnSincronizar.setEnabled(true);
                } else {
                    tvDescripcion.setText("No hay lecturas pendientes de sincronizar");
                    btnSincronizar.setEnabled(false);
                }
            });
        }).start();
    }

    private void iniciarSincronizacion() {
        progressBar.setVisibility(View.VISIBLE);
        btnSincronizar.setEnabled(false);

        // obtener lecturas de la bd local
        new Thread(() -> {
            List<LecturaPendiente> pendientes = db.lecturaPendienteDao().getLecturasNoSincronizadas();

            if (pendientes.isEmpty()) {
                runOnUiThread(() -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "No hay lecturas pendientes", Toast.LENGTH_SHORT).show();
                });
                return;
            }

            // convertir a modelo de api
            List<Lectura> listaApi = new ArrayList<>();
            for (LecturaPendiente p : pendientes) {
                listaApi.add(new Lectura(
                        p.medidorId,
                        p.valor,
                        p.observacion,
                        p.timestamp
                ));
            }

            // preparar request
            SincronizacionRequest request = new SincronizacionRequest(listaApi);
            String token = getToken();

            // enviar a api
            apiService.enviarLecturas("Bearer " + token, request).enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    if (response.isSuccessful()) {
                        // marcar lecturas como sincronizadas
                        marcarLoteComoSincronizadas(pendientes);
                    } else {
                        manejarError("Error del servidor: " + response.code());
                    }
                }

                @Override
                public void onFailure(Call<Void> call, Throwable t) {
                    manejarError("Fallo de conexión: " + t.getMessage());
                }
            });
        }).start();
    }

    private void manejarError(String mensaje) {
        runOnUiThread(() -> {
            progressBar.setVisibility(View.GONE);
            btnSincronizar.setEnabled(true);
            tvDescripcion.setText(mensaje + "\nIntenta nuevamente.");
            Toast.makeText(this, "Error", Toast.LENGTH_LONG).show();
        });
    }

    private void marcarLoteComoSincronizadas(List<LecturaPendiente> lista) {
        new Thread(() -> {
            for (LecturaPendiente p : lista) {
                p.sincronizado = true;
                db.lecturaPendienteDao().update(p);
            }
            runOnUiThread(() -> {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(this, "¡Sincronización Exitosa!", Toast.LENGTH_LONG).show();
                verificarPendientes();
            });
        }).start();
    }

    private String getToken() {
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        return prefs.getString("auth_token", "");
    }
}
