package com.ruraldata.recoleccion.ui.dashboard;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.ruraldata.recoleccion.R;
import com.ruraldata.recoleccion.ui.login.LoginActivity;
import com.ruraldata.recoleccion.ui.medidores.MedidoresActivity;
import com.ruraldata.recoleccion.ui.sincronizar.SincronizarActivity;

public class DashboardActivity extends AppCompatActivity {

    private TextView tvUserName, tvUserRole;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        tvUserName = findViewById(R.id.tvUserName);
        tvUserRole = findViewById(R.id.tvUserRole);

        cargarDatosUsuario();

        // botón de medidores
        View btnMedidores = findViewById(R.id.btnMedidores);
        ((TextView) btnMedidores.findViewById(R.id.dashboardButtonText)).setText("Mis Medidores");
        // ((ImageView) btnMedidores.findViewById(R.id.dashboardButtonIcon)).setImageResource(R.drawable.ic_medidor);
        btnMedidores.setOnClickListener(v -> startActivity(new Intent(this, MedidoresActivity.class)));

        // botón para sincronizar
        View btnSincronizar = findViewById(R.id.btnSincronizar);
        ((TextView) btnSincronizar.findViewById(R.id.dashboardButtonText)).setText("Sincronizar Datos");
        // ((ImageView) btnSincronizar.findViewById(R.id.dashboardButtonIcon)).setImageResource(R.drawable.ic_sync);
        btnSincronizar.setOnClickListener(v -> startActivity(new Intent(this, SincronizarActivity.class)));

        // botón para cerrar sesión
        View btnLogout = findViewById(R.id.btnLogout);
        ((TextView) btnLogout.findViewById(R.id.dashboardButtonText)).setText("Cerrar Sesión");
        // ((ImageView) btnLogout.findViewById(R.id.dashboardButtonIcon)).setImageResource(R.drawable.ic_logout);
        btnLogout.setOnClickListener(v -> cerrarSesion());
    }

    private void cargarDatosUsuario() {
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);

        String nombre = prefs.getString("user_nombre", "Usuario");
        String rol = prefs.getString("user_rol", "N/A");

        tvUserName.setText(nombre);
        tvUserRole.setText("Rol: " + rol);
    }

    private void cerrarSesion() {
        // limpiar token
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        prefs.edit().remove("auth_token").apply();

        // volver a login
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
