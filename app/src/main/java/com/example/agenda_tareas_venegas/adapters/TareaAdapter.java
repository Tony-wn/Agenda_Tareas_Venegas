package com.example.agenda_tareas_venegas.adapters;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.agenda_tareas_venegas.R;
import com.example.agenda_tareas_venegas.database.DatabaseHelper;
import com.example.agenda_tareas_venegas.models.Estado;
import com.example.agenda_tareas_venegas.models.Tarea;
import java.util.List;

public class TareaAdapter extends RecyclerView.Adapter<TareaAdapter.TareaViewHolder> {
    private List<Tarea> listaTareas;
    private Context context;
    private OnEstadoCambiadoListener listener;

    public interface OnEstadoCambiadoListener {
        void onEstadoCambiado();
    }

    public TareaAdapter(Context context, List<Tarea> listaTareas, OnEstadoCambiadoListener listener) {
        this.context = context;
        this.listaTareas = listaTareas;
        this.listener = listener;
    }

    @NonNull
    @Override
    public TareaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_tarea, parent, false);
        return new TareaViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TareaViewHolder holder, int position) {
        Tarea tarea = listaTareas.get(position);

        holder.tvTitulo.setText(tarea.getTitulo());
        holder.tvFecha.setText("Fecha: " + tarea.getFecha());
        holder.tvLugar.setText("Lugar: " + tarea.getLugar());
        holder.tvDescripcion.setText(tarea.getDescripcion());
        holder.tvEstado.setText(tarea.getEstadoNombre());

        holder.btnCambiarEstado.setOnClickListener(v -> mostrarDialogoCambiarEstado(tarea));
    }

    private void mostrarDialogoCambiarEstado(Tarea tarea) {
        DatabaseHelper db = new DatabaseHelper(context);
        List<Estado> estados = db.obtenerTodosEstados();

        String[] nombresEstados = new String[estados.size()];
        for (int i = 0; i < estados.size(); i++) {
            nombresEstados[i] = estados.get(i).getNombre();
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("Cambiar Estado");
        builder.setItems(nombresEstados, (dialog, which) -> {
            int nuevoEstadoId = estados.get(which).getId();
            db.actualizarEstadoTarea(tarea.getId(), nuevoEstadoId);

            if (listener != null) {
                listener.onEstadoCambiado();
            }
        });
        builder.show();
    }

    @Override
    public int getItemCount() {
        return listaTareas.size();
    }

    public void actualizarLista(List<Tarea> nuevaLista) {
        this.listaTareas = nuevaLista;
        notifyDataSetChanged();
    }

    static class TareaViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitulo, tvFecha, tvLugar, tvDescripcion, tvEstado;
        Button btnCambiarEstado;

        public TareaViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitulo = itemView.findViewById(R.id.tvTitulo);
            tvFecha = itemView.findViewById(R.id.tvFecha);
            tvLugar = itemView.findViewById(R.id.tvLugar);
            tvDescripcion = itemView.findViewById(R.id.tvDescripcion);
            tvEstado = itemView.findViewById(R.id.tvEstado);
            btnCambiarEstado = itemView.findViewById(R.id.btnCambiarEstado);
        }
    }
}
