package com.example.pekalab_app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.pekalab_app.dto.HorarioResponse;
import java.util.List;

public class HorarioAdapter extends RecyclerView.Adapter<HorarioAdapter.ViewHolder> {

    private List<HorarioResponse> horarios;
    private OnItemClickListener listener;

    // Interfaz para manejar el clic desde el MainActivity
    public interface OnItemClickListener {
        void onItemClick(HorarioResponse horario);
    }

    public HorarioAdapter(List<HorarioResponse> horarios, OnItemClickListener listener) {
        this.horarios = horarios;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_horario, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        HorarioResponse horario = horarios.get(position);

        holder.txtTienda.setText(horario.getTienda().getNombreTienda());
        holder.txtDireccion.setText(horario.getTienda().getDireccion());
        holder.txtFecha.setText("📅 " + horario.getFecha());
        holder.txtHora.setText("⏰ " + horario.getHoraInicio() + " - " + horario.getHoraFin());

        // Evento de clic
        holder.itemView.setOnClickListener(v -> listener.onItemClick(horario));
    }

    @Override
    public int getItemCount() {
        return horarios.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtTienda, txtDireccion, txtFecha, txtHora;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtTienda = itemView.findViewById(R.id.txtNombreTienda);
            txtDireccion = itemView.findViewById(R.id.txtDireccion);
            txtFecha = itemView.findViewById(R.id.txtFecha);
            txtHora = itemView.findViewById(R.id.txtHora);
        }
    }
}