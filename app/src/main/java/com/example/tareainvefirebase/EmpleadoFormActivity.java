package com.example.tareainvefirebase;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.IntentCompat;

import com.google.android.gms.tasks.Task;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class EmpleadoFormActivity extends AppCompatActivity {
    public static final String EXTRA_EMPLEADO = "empleado";
    private static final String FORMATO_FECHA = "dd/MM/yyyy";

    private final EmpleadosRepositorio repositorio = new EmpleadosRepositorio();
    private Empleado empleadoEditado;

    private TextInputLayout tilNombre;
    private TextInputLayout tilApellido;
    private TextInputLayout tilPuesto;
    private TextInputLayout tilDepartamento;
    private TextInputLayout tilCorreo;
    private TextInputLayout tilTelefono;
    private TextInputLayout tilSalario;
    private TextInputLayout tilFecha;
    private TextInputEditText etNombre;
    private TextInputEditText etApellido;
    private TextInputEditText etPuesto;
    private TextInputEditText etDepartamento;
    private TextInputEditText etCorreo;
    private TextInputEditText etTelefono;
    private TextInputEditText etSalario;
    private TextInputEditText etFecha;
    private MaterialButton btnGuardar;
    private MaterialButton btnEliminar;
    private LinearProgressIndicator progreso;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_empleado_form);
        UiUtils.aplicarInsets(findViewById(R.id.root));

        vincularVistas();

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        empleadoEditado = IntentCompat.getSerializableExtra(
                getIntent(), EXTRA_EMPLEADO, Empleado.class);
        if (empleadoEditado != null) {
            toolbar.setTitle(R.string.titulo_editar);
            btnGuardar.setText(R.string.guardar_cambios);
            btnEliminar.setVisibility(View.VISIBLE);
            if (savedInstanceState == null) {
                llenarFormulario(empleadoEditado);
            }
        }

        UiUtils.alCambiarTexto(etNombre, () -> tilNombre.setError(null));
        UiUtils.alCambiarTexto(etApellido, () -> tilApellido.setError(null));
        UiUtils.alCambiarTexto(etPuesto, () -> tilPuesto.setError(null));
        UiUtils.alCambiarTexto(etDepartamento, () -> tilDepartamento.setError(null));
        UiUtils.alCambiarTexto(etCorreo, () -> tilCorreo.setError(null));
        UiUtils.alCambiarTexto(etTelefono, () -> tilTelefono.setError(null));
        UiUtils.alCambiarTexto(etSalario, () -> tilSalario.setError(null));
        UiUtils.alCambiarTexto(etFecha, () -> tilFecha.setError(null));

        etFecha.setOnClickListener(v -> mostrarSelectorFecha());
        tilFecha.setEndIconOnClickListener(v -> mostrarSelectorFecha());
        btnGuardar.setOnClickListener(v -> guardar());
        btnEliminar.setOnClickListener(v -> confirmarEliminar());
    }

    private void vincularVistas() {
        tilNombre = findViewById(R.id.tilNombre);
        tilApellido = findViewById(R.id.tilApellido);
        tilPuesto = findViewById(R.id.tilPuesto);
        tilDepartamento = findViewById(R.id.tilDepartamento);
        tilCorreo = findViewById(R.id.tilCorreo);
        tilTelefono = findViewById(R.id.tilTelefono);
        tilSalario = findViewById(R.id.tilSalario);
        tilFecha = findViewById(R.id.tilFecha);
        etNombre = findViewById(R.id.etNombre);
        etApellido = findViewById(R.id.etApellido);
        etPuesto = findViewById(R.id.etPuesto);
        etDepartamento = findViewById(R.id.etDepartamento);
        etCorreo = findViewById(R.id.etCorreo);
        etTelefono = findViewById(R.id.etTelefono);
        etSalario = findViewById(R.id.etSalario);
        etFecha = findViewById(R.id.etFecha);
        btnGuardar = findViewById(R.id.btnGuardar);
        btnEliminar = findViewById(R.id.btnEliminar);
        progreso = findViewById(R.id.progreso);
    }

    private void llenarFormulario(Empleado e) {
        etNombre.setText(e.getNombre());
        etApellido.setText(e.getApellido());
        etPuesto.setText(e.getPuesto());
        etDepartamento.setText(e.getDepartamento());
        etCorreo.setText(e.getCorreo());
        etTelefono.setText(e.getTelefono());
        etSalario.setText(formatearSalario(e.getSalario()));
        etFecha.setText(e.getFechaIngreso());
    }

    private static String formatearSalario(double salario) {
        if (salario == Math.rint(salario)) {
            return String.format(Locale.US, "%.0f", salario);
        }
        return String.valueOf(salario);
    }

    private void mostrarSelectorFecha() {
        Calendar calendario = Calendar.getInstance();
        String actual = texto(etFecha);
        if (!actual.isEmpty()) {
            try {
                SimpleDateFormat formato = new SimpleDateFormat(FORMATO_FECHA, Locale.US);
                formato.setLenient(false);
                Date fecha = formato.parse(actual);
                if (fecha != null) {
                    calendario.setTime(fecha);
                }
            } catch (ParseException ignorada) {
            }
        }
        DatePickerDialog dialogo = new DatePickerDialog(this,
                (vista, anio, mes, dia) -> etFecha.setText(
                        String.format(Locale.US, "%02d/%02d/%04d", dia, mes + 1, anio)),
                calendario.get(Calendar.YEAR),
                calendario.get(Calendar.MONTH),
                calendario.get(Calendar.DAY_OF_MONTH));
        dialogo.getDatePicker().setMaxDate(System.currentTimeMillis());
        dialogo.show();
    }

    private boolean validar() {
        List<View> invalidos = new ArrayList<>();

        vacio(tilNombre, etNombre, invalidos);
        vacio(tilApellido, etApellido, invalidos);
        vacio(tilPuesto, etPuesto, invalidos);
        vacio(tilDepartamento, etDepartamento, invalidos);

        if (!vacio(tilCorreo, etCorreo, invalidos)
                && !Patterns.EMAIL_ADDRESS.matcher(texto(etCorreo)).matches()) {
            tilCorreo.setError(getString(R.string.error_correo));
            invalidos.add(etCorreo);
        }

        if (!vacio(tilTelefono, etTelefono, invalidos)
                && (!Patterns.PHONE.matcher(texto(etTelefono)).matches()
                || contarDigitos(texto(etTelefono)) < 8)) {
            tilTelefono.setError(getString(R.string.error_telefono));
            invalidos.add(etTelefono);
        }

        if (!vacio(tilSalario, etSalario, invalidos) && !(leerSalario(texto(etSalario)) > 0)) {
            tilSalario.setError(getString(R.string.error_salario));
            invalidos.add(etSalario);
        }

        if (texto(etFecha).isEmpty()) {
            tilFecha.setError(getString(R.string.error_fecha));
            invalidos.add(etFecha);
        }

        if (!invalidos.isEmpty()) {
            invalidos.get(0).requestFocus();
            return false;
        }
        return true;
    }

    private boolean vacio(TextInputLayout til, TextInputEditText et, List<View> invalidos) {
        if (texto(et).isEmpty()) {
            til.setError(getString(R.string.error_obligatorio));
            invalidos.add(et);
            return true;
        }
        return false;
    }

    private static int contarDigitos(String texto) {
        int digitos = 0;
        for (int i = 0; i < texto.length(); i++) {
            if (Character.isDigit(texto.charAt(i))) {
                digitos++;
            }
        }
        return digitos;
    }

    private static double leerSalario(String texto) {
        try {
            return Double.parseDouble(texto.replace(',', '.'));
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static String texto(TextInputEditText campo) {
        return campo.getText() == null ? "" : campo.getText().toString().trim();
    }

    private Empleado leerFormulario() {
        Empleado e = new Empleado();
        e.setNombre(texto(etNombre));
        e.setApellido(texto(etApellido));
        e.setPuesto(texto(etPuesto));
        e.setDepartamento(texto(etDepartamento));
        e.setCorreo(texto(etCorreo));
        e.setTelefono(texto(etTelefono));
        e.setSalario(leerSalario(texto(etSalario)));
        e.setFechaIngreso(texto(etFecha));
        return e;
    }

    private void guardar() {
        if (!validar()) {
            return;
        }
        if (!UiUtils.hayInternet(this)) {
            mostrarMensaje(getString(R.string.error_sin_conexion));
            return;
        }

        Empleado empleado = leerFormulario();
        boolean esNuevo = empleadoEditado == null;
        setCargando(true);

        Task<Void> tarea;
        if (esNuevo) {
            tarea = repositorio.crear(empleado);
        } else {
            empleado.setId(empleadoEditado.getId());
            tarea = repositorio.actualizar(empleado);
        }

        tarea.addOnSuccessListener(v -> {
            Toast.makeText(this,
                    esNuevo ? R.string.empleado_creado : R.string.empleado_actualizado,
                    Toast.LENGTH_SHORT).show();
            finish();
        }).addOnFailureListener(e -> {
            setCargando(false);
            mostrarMensaje(getString(R.string.error_guardar, e.getMessage()));
        });
    }

    private void confirmarEliminar() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.eliminar_titulo)
                .setMessage(getString(R.string.eliminar_mensaje,
                        empleadoEditado.getNombreCompleto()))
                .setNegativeButton(R.string.cancelar, null)
                .setPositiveButton(R.string.eliminar, (dialogo, boton) -> eliminar())
                .show();
    }

    private void eliminar() {
        if (!UiUtils.hayInternet(this)) {
            mostrarMensaje(getString(R.string.error_sin_conexion));
            return;
        }
        setCargando(true);
        repositorio.eliminar(empleadoEditado.getId())
                .addOnSuccessListener(v -> {
                    Toast.makeText(this, R.string.empleado_eliminado, Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    setCargando(false);
                    mostrarMensaje(getString(R.string.error_eliminar, e.getMessage()));
                });
    }

    private void setCargando(boolean cargando) {
        progreso.setVisibility(cargando ? View.VISIBLE : View.INVISIBLE);
        btnGuardar.setEnabled(!cargando);
        btnEliminar.setEnabled(!cargando);
    }

    private void mostrarMensaje(String texto) {
        Snackbar.make(findViewById(R.id.root), texto, Snackbar.LENGTH_LONG).show();
    }
}
