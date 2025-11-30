package com.ruraldata.recoleccion.ui.registro;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.ruraldata.recoleccion.R;
import com.ruraldata.recoleccion.database.AppDatabase;
import com.ruraldata.recoleccion.database.LecturaPendiente;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class RegistrarLecturaActivity extends AppCompatActivity {

    private EditText etValorLectura, etObservacion;
    private Button btnGuardarLectura;
    private TextView tvSerialMedidor;

    private int medidorId;
    private String serialMedidor;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registrar_lectura);

        // obtener datos del intent
        medidorId = getIntent().getIntExtra("medidorId", -1);
        serialMedidor = getIntent().getStringExtra("serialMedidor");

        if (medidorId == -1 || serialMedidor == null) {
            Toast.makeText(this, "Error al obtener datos del medidor", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        db = AppDatabase.getInstance(getApplicationContext());


        // inicializar vistas
        etValorLectura = findViewById(R.id.etValorLectura);
        etObservacion = findViewById(R.id.etObservacion);
        btnGuardarLectura = findViewById(R.id.btnGuardarLectura);
        tvSerialMedidor = findViewById(R.id.tvSerialMedidor);
        tvSerialMedidor.setText("Registrando medidor: " + serialMedidor);

        btnGuardarLectura.setOnClickListener(v -> guardarLectura());
    }

    private void guardarLectura() {
        String valorStr = etValorLectura.getText().toString();
        String observacion = etObservacion.getText().toString();

        if (TextUtils.isEmpty(valorStr)) {
            Toast.makeText(this, "Por favor, ingrese un valor de lectura", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double valor = Double.parseDouble(valorStr);

            if (valor < 0) {
                etValorLectura.setError("El valor de lectura no puede ser negativo");
                return;
            }

            String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());

            LecturaPendiente nuevaLectura = new LecturaPendiente(
                    medidorId,
                    serialMedidor,
                    valor,
                    observacion,
                    timestamp
            );

            new Thread(() -> {
                try {
                    db.lecturaPendienteDao().insert(nuevaLectura);

                    runOnUiThread(() -> {
                        Toast.makeText(RegistrarLecturaActivity.this, "Lectura guardada correctamente", Toast.LENGTH_SHORT).show();
                        setResult(RESULT_OK);
                        finish();
                    });
                } catch (Exception e) {
                    runOnUiThread(() ->
                            Toast.makeText(RegistrarLecturaActivity.this, "Error al guardar la lectura: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                    );
                }
            }).start();

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Valor de lectura inválido", Toast.LENGTH_SHORT).show();
        }
    }
}