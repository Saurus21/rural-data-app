package com.ruraldata.recoleccion.ui.medidores;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.ruraldata.recoleccion.R;
import com.ruraldata.recoleccion.api.ApiClient;
import com.ruraldata.recoleccion.api.AguaRuralApi;
import com.ruraldata.recoleccion.modelos.Medidor;
import com.ruraldata.recoleccion.modelos.MedidoresResponse;
import com.ruraldata.recoleccion.ui.registro.RegistrarLecturaActivity;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MedidoresActivity extends AppCompatActivity implements MedidorAdapter.OnMedidorClickListener {

    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private MedidorAdapter adapter;
    private List<Medidor> listaMedidores = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_medidores);

        recyclerView = findViewById(R.id.recyclerViewMedidores);
        progressBar = findViewById(R.id.progressBar);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MedidorAdapter(this, listaMedidores, this);
        recyclerView.setAdapter(adapter);

        cargarMedidoresAsignados();
    }

    private void cargarMedidoresAsignados() {
        progressBar.setVisibility(View.VISIBLE);
        String token = getToken();

        AguaRuralApi apiService = ApiClient.getRetrofitInstance(this).create(AguaRuralApi.class);

        // llamar nuevo endpoint
        Call<MedidoresResponse> call = apiService.getMedidoresAsignados("Bearer " + token);

        call.enqueue(new Callback<MedidoresResponse>() {
            @Override
            public void onResponse(Call<MedidoresResponse> call, Response<MedidoresResponse> response) {
                progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {
                    List<Medidor> medidores = response.body().getMedidores();
                    if (medidores != null) {
                        listaMedidores.clear();
                        listaMedidores.addAll(medidores);
                        adapter.notifyDataSetChanged();
                    }

                } else {
                    Toast.makeText(MedidoresActivity.this, "No se encontraron medidores", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<MedidoresResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(MedidoresActivity.this, "Error al cargar medidores: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                Log.e("MedidoresActivity", "Error al cargar medidores", t);
            }
        });
    }

    @Override
    public void onMedidorClick(Medidor medidor) {
        // al hacer click redirige a RegistrarLectura
        Intent intent = new Intent(this, RegistrarLecturaActivity.class);
        intent.putExtra("medidorId", medidor.getMedidor_id());
        intent.putExtra("serialMedidor", medidor.getSerial());
        startActivity(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }

    private String getToken() {
        return getSharedPreferences("app_prefs", MODE_PRIVATE).getString("auth_token", null);
    }
}
