package com.example.tareainvefirebase;

import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;

public class EmpleadosRepositorio {
    public static final String NODO_RAIZ = "empleados";

    private final DatabaseReference raiz =
            FirebaseDatabase.getInstance().getReference(NODO_RAIZ);

    public DatabaseReference getReferencia() {
        return raiz;
    }

    public Task<Void> crear(Empleado empleado) {
        DatabaseReference nuevo = raiz.push();
        empleado.setId(nuevo.getKey());
        return nuevo.setValue(empleado);
    }

    public Task<Void> actualizar(Empleado empleado) {
        Map<String, Object> cambios = new HashMap<>();
        cambios.put("nombre", empleado.getNombre());
        cambios.put("apellido", empleado.getApellido());
        cambios.put("puesto", empleado.getPuesto());
        cambios.put("departamento", empleado.getDepartamento());
        cambios.put("correo", empleado.getCorreo());
        cambios.put("telefono", empleado.getTelefono());
        cambios.put("salario", empleado.getSalario());
        cambios.put("fechaIngreso", empleado.getFechaIngreso());
        return raiz.child(empleado.getId()).updateChildren(cambios);
    }

    public Task<Void> eliminar(String id) {
        return raiz.child(id).removeValue();
    }
}
