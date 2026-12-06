package com.ejemplo.empleadosfirebase;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class EmpleadoAdapter extends RecyclerView.Adapter<EmpleadoAdapter.EmpleadoViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(Empleado empleado);
    }

    private List<Empleado> lista = new ArrayList<>();
    private List<Empleado> listaFiltrada = new ArrayList<>();
    private OnItemClickListener listener;

    public EmpleadoAdapter(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void setLista(List<Empleado> nuevaLista) {
        lista = nuevaLista;
        listaFiltrada = new ArrayList<>(nuevaLista);
        notifyDataSetChanged();
    }

    public void filtrar(String texto) {
        listaFiltrada.clear();
        if (texto == null || texto.trim().isEmpty()) {
            listaFiltrada.addAll(lista);
        } else {
            String q = texto.toLowerCase();
            for (Empleado e : lista) {
                if ((e.getNombre() != null && e.getNombre().toLowerCase().contains(q)) ||
                    (e.getDepartamento() != null && e.getDepartamento().toLowerCase().contains(q)) ||
                    (e.getApellido() != null && e.getApellido().toLowerCase().contains(q))) {
                    listaFiltrada.add(e);
                }
            }
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public EmpleadoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_empleado, parent, false);
        return new EmpleadoViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull EmpleadoViewHolder holder, int position) {
        Empleado e = listaFiltrada.get(position);
        holder.tvNombre.setText(e.getNombre() + " " + e.getApellido());
        holder.tvPuesto.setText(e.getPuesto() + " - " + e.getDepartamento());
        holder.tvCorreo.setText(e.getCorreo());
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onItemClick(e);
        });
    }

    @Override
    public int getItemCount() {
        return listaFiltrada.size();
    }

    static class EmpleadoViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre, tvPuesto, tvCorreo;

        EmpleadoViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombre);
            tvPuesto = itemView.findViewById(R.id.tvPuesto);
            tvCorreo = itemView.findViewById(R.id.tvCorreo);
        }
    }
}