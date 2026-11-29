package com.example.tareainvefirebase;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class EmpleadoAdapter extends RecyclerView.Adapter<EmpleadoAdapter.EmpleadoViewHolder> {
    public interface Listener {
        void onEditar(Empleado empleado);

        void onEliminar(Empleado empleado);
    }

    private final List<Empleado> empleados = new ArrayList<>();
    private final Listener listener;

    public EmpleadoAdapter(Listener listener) {
        this.listener = listener;
    }

    @SuppressLint("NotifyDataSetChanged")
    public void setEmpleados(List<Empleado> nuevos) {
        empleados.clear();
        empleados.addAll(nuevos);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public EmpleadoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_empleado, parent, false);
        return new EmpleadoViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull EmpleadoViewHolder holder, int position) {
        Context contexto = holder.itemView.getContext();
        Empleado empleado = empleados.get(position);

        holder.tvInicial.setText(empleado.getIniciales());
        holder.tvNombre.setText(empleado.getNombreCompleto());
        holder.tvPuesto.setText(contexto.getString(R.string.puesto_departamento,
                valor(empleado.getPuesto()), valor(empleado.getDepartamento())));
        holder.tvContacto.setText(contexto.getString(R.string.puesto_departamento,
                valor(empleado.getCorreo()), valor(empleado.getTelefono())));

        String salario = String.format(Locale.US, "L %,.2f", empleado.getSalario());
        holder.tvDetalle.setText(contexto.getString(R.string.detalle_empleado,
                salario, valor(empleado.getFechaIngreso())));

        holder.itemView.setOnClickListener(v -> listener.onEditar(empleado));
        holder.btnEliminar.setOnClickListener(v -> listener.onEliminar(empleado));
    }

    @Override
    public int getItemCount() {
        return empleados.size();
    }

    private static String valor(String texto) {
        return texto == null || texto.isEmpty() ? "-" : texto;
    }

    static class EmpleadoViewHolder extends RecyclerView.ViewHolder {
        final TextView tvInicial;
        final TextView tvNombre;
        final TextView tvPuesto;
        final TextView tvContacto;
        final TextView tvDetalle;
        final ImageButton btnEliminar;

        EmpleadoViewHolder(@NonNull View itemView) {
            super(itemView);
            tvInicial = itemView.findViewById(R.id.tvInicial);
            tvNombre = itemView.findViewById(R.id.tvNombre);
            tvPuesto = itemView.findViewById(R.id.tvPuesto);
            tvContacto = itemView.findViewById(R.id.tvContacto);
            tvDetalle = itemView.findViewById(R.id.tvDetalle);
            btnEliminar = itemView.findViewById(R.id.btnEliminar);
        }
    }
}
