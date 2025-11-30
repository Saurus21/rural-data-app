package com.ruraldata.recoleccion.ui.medidores;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import com.ruraldata.recoleccion.R;
import com.ruraldata.recoleccion.database.AppDatabase;
import com.ruraldata.recoleccion.modelos.Medidor;
import java.util.List;

public class MedidorAdapter extends RecyclerView.Adapter<MedidorAdapter.MedidorViewHolder> {

    private List<Medidor> medidores;
    private OnMedidorClickListener listener;
    private Context context;

    public interface OnMedidorClickListener {
        void onMedidorClick(Medidor medidor);
    }

    public MedidorAdapter(Context context, List<Medidor> medidores, OnMedidorClickListener listener) {
        this.context = context;
        this.medidores = medidores;
        this.listener = listener;
    }

    @NonNull
    @Override
    public MedidorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_medidor, parent, false);
        return new MedidorViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MedidorViewHolder holder, int position) {
        Medidor medidor = medidores.get(position);
        holder.bind(medidor, listener, context);
    }

    @Override
    public int getItemCount() {
        return medidores.size();
    }

    static class MedidorViewHolder extends RecyclerView.ViewHolder {
        TextView tvSerial, tvUbicacion, tvContador;

        public MedidorViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSerial = itemView.findViewById(R.id.tvSerialMedidor);
            tvUbicacion = itemView.findViewById(R.id.tvUbicacionMedidor);
            tvContador = itemView.findViewById(R.id.tvLecturasContador);
        }

        public void bind(Medidor medidor, OnMedidorClickListener listener, Context context) {
            tvSerial.setText("Serial: " + medidor.getSerial());
            tvUbicacion.setText(medidor.getUbicacion());

            // contar lecturas pendientes para este medidor
            new Thread (() -> {
                int count = AppDatabase.getInstance(context).lecturaPendienteDao()
                        .countLecturasParaMedidor(medidor.getMedidor_id());
                tvContador.post(() -> tvContador.setText(String.valueOf(count)));
            }).start();

            itemView.setOnClickListener(v -> listener.onMedidorClick(medidor));
        }
    }
}
