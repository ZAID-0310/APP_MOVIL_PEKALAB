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
    private boolean esHistorial = false; // Variable para controlar el modo de vista

    public interface OnItemClickListener {
        void onItemClick(HorarioResponse horario);
    }

    public HorarioAdapter(List<HorarioResponse> horarios, OnItemClickListener listener) {
        this.horarios = horarios;
        this.listener = listener;
    }

    // MÉTODO NUEVO: Para actualizar la lista y el modo (Historial o Próximos)
    public void setHorarios(List<HorarioResponse> nuevosHorarios, boolean esHistorial) {
        this.horarios = nuevosHorarios;
        this.esHistorial = esHistorial;
        notifyDataSetChanged();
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

        // LÓGICA DE CONTROL SEGÚN LA SECCIÓN
        if (esHistorial) {
            // En el historial, bajamos la opacidad para indicar que es pasado
            holder.itemView.setAlpha(0.6f);
            // Opcional: Podrías ocultar un icono de "play" o mostrar un check de "completado"
            holder.itemView.setOnClickListener(null); // Desactivar clics en historial si no quieres que entren
        } else {
            holder.itemView.setAlpha(1.0f);
            holder.itemView.setOnClickListener(v -> listener.onItemClick(horario));
        }
    }

    @Override
    public int getItemCount() {
        return horarios != null ? horarios.size() : 0;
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