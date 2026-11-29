package com.example.tareainvefirebase;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity implements EmpleadoAdapter.Listener {
    private static final String TAG = "EMPLEADOS";
    private static final long RETARDO_AVISO_SIN_CONEXION_MS = 2500;

    private final EmpleadosRepositorio repositorio = new EmpleadosRepositorio();
    private final List<Empleado> todos = new ArrayList<>();
    private final Handler handler = new Handler(Looper.getMainLooper());

    private EmpleadoAdapter adapter;
    private TextInputEditText etBuscar;
    private TextView tvSinConexion;
    private TextView tvVacio;
    private TextView tvConteo;
    private FloatingActionButton fabAgregar;

    private DatabaseReference conexionRef;
    private ValueEventListener empleadosListener;
    private ValueEventListener conexionListener;
    private boolean datosCargados = false;

    private final Runnable mostrarAvisoSinConexion =
            () -> tvSinConexion.setVisibility(View.VISIBLE);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        UiUtils.aplicarInsets(findViewById(R.id.root));

        etBuscar = findViewById(R.id.etBuscar);
        tvSinConexion = findViewById(R.id.tvSinConexion);
        tvVacio = findViewById(R.id.tvVacio);
        tvConteo = findViewById(R.id.tvConteo);
        fabAgregar = findViewById(R.id.fabAgregar);

        adapter = new EmpleadoAdapter(this);
        RecyclerView recycler = findViewById(R.id.recyclerEmpleados);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.setAdapter(adapter);

        fabAgregar.setOnClickListener(
                v -> startActivity(new Intent(this, EmpleadoFormActivity.class)));
        UiUtils.alCambiarTexto(etBuscar, this::aplicarFiltro);

        mostrarEstado(0, true);
    }

    @Override
    protected void onStart() {
        super.onStart();
        escucharEmpleados();
        escucharConexion();
    }

    @Override
    protected void onStop() {
        super.onStop();
        handler.removeCallbacks(mostrarAvisoSinConexion);
        if (empleadosListener != null) {
            repositorio.getReferencia().removeEventListener(empleadosListener);
            empleadosListener = null;
        }
        if (conexionListener != null && conexionRef != null) {
            conexionRef.removeEventListener(conexionListener);
            conexionListener = null;
        }
    }

    private void escucharEmpleados() {
        empleadosListener = repositorio.getReferencia().addValueEventListener(
                new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        todos.clear();
                        for (DataSnapshot hijo : snapshot.getChildren()) {
                            try {
                                Empleado empleado = hijo.getValue(Empleado.class);
                                if (empleado != null) {
                                    empleado.setId(hijo.getKey());
                                    todos.add(empleado);
                                }
                            } catch (Exception e) {
                                Log.w(TAG, "Registro con formato invalido: " + hijo.getKey(), e);
                            }
                        }
                        Collections.sort(todos, (a, b) ->
                                a.getNombreCompleto().compareToIgnoreCase(b.getNombreCompleto()));
                        datosCargados = true;
                        aplicarFiltro();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        mostrarMensaje(getString(R.string.error_leer, error.getMessage()));
                    }
                });
    }

    private void escucharConexion() {
        conexionRef = FirebaseDatabase.getInstance().getReference(".info/connected");
        conexionListener = conexionRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Boolean conectado = snapshot.getValue(Boolean.class);
                handler.removeCallbacks(mostrarAvisoSinConexion);
                if (Boolean.TRUE.equals(conectado)) {
                    tvSinConexion.setVisibility(View.GONE);
                } else {
                    handler.postDelayed(mostrarAvisoSinConexion, RETARDO_AVISO_SIN_CONEXION_MS);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.w(TAG, "No se pudo vigilar la conexion: " + error.getMessage());
            }
        });
    }

    private void aplicarFiltro() {
        String consulta = normalizar(
                etBuscar.getText() == null ? "" : etBuscar.getText().toString());
        List<Empleado> filtrados = new ArrayList<>();
        for (Empleado empleado : todos) {
            if (consulta.isEmpty()
                    || normalizar(empleado.getNombreCompleto()).contains(consulta)
                    || normalizar(empleado.getDepartamento()).contains(consulta)) {
                filtrados.add(empleado);
            }
        }
        adapter.setEmpleados(filtrados);
        mostrarEstado(filtrados.size(), consulta.isEmpty());
    }

    private void mostrarEstado(int mostrados, boolean sinFiltro) {
        if (!datosCargados) {
            tvVacio.setText(R.string.cargando);
            tvVacio.setVisibility(View.VISIBLE);
            tvConteo.setText("");
            return;
        }
        if (mostrados == 0) {
            tvVacio.setText(todos.isEmpty() ? R.string.lista_vacia : R.string.sin_resultados);
            tvVacio.setVisibility(View.VISIBLE);
        } else {
            tvVacio.setVisibility(View.GONE);
        }
        if (todos.isEmpty()) {
            tvConteo.setText("");
        } else if (sinFiltro) {
            tvConteo.setText(getResources().getQuantityString(
                    R.plurals.conteo_empleados, todos.size(), todos.size()));
        } else {
            tvConteo.setText(getString(R.string.conteo_filtrado, mostrados, todos.size()));
        }
    }

    private static String normalizar(String texto) {
        if (texto == null) {
            return "";
        }
        String sinAcentos = Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return sinAcentos.toLowerCase(Locale.ROOT).trim();
    }

    @Override
    public void onEditar(Empleado empleado) {
        Intent intent = new Intent(this, EmpleadoFormActivity.class);
        intent.putExtra(EmpleadoFormActivity.EXTRA_EMPLEADO, empleado);
        startActivity(intent);
    }

    @Override
    public void onEliminar(Empleado empleado) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.eliminar_titulo)
                .setMessage(getString(R.string.eliminar_mensaje, empleado.getNombreCompleto()))
                .setNegativeButton(R.string.cancelar, null)
                .setPositiveButton(R.string.eliminar, (dialogo, boton) -> eliminar(empleado))
                .show();
    }

    private void eliminar(Empleado empleado) {
        if (!UiUtils.hayInternet(this)) {
            mostrarMensaje(getString(R.string.error_sin_conexion));
            return;
        }
        repositorio.eliminar(empleado.getId())
                .addOnSuccessListener(v -> mostrarMensaje(getString(R.string.empleado_eliminado)))
                .addOnFailureListener(e ->
                        mostrarMensaje(getString(R.string.error_eliminar, e.getMessage())));
    }

    private void mostrarMensaje(String texto) {
        Snackbar.make(findViewById(R.id.root), texto, Snackbar.LENGTH_LONG)
                .setAnchorView(fabAgregar)
                .show();
    }
}
