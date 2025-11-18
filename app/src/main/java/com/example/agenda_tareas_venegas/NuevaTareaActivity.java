package com.example.agenda_tareas_venegas;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.agenda_tareas_venegas.database.DatabaseHelper;
import com.example.agenda_tareas_venegas.models.Estado;
import com.example.agenda_tareas_venegas.models.Tarea;
import com.google.android.material.textfield.TextInputEditText;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class NuevaTareaActivity extends AppCompatActivity {

    private TextInputEditText etTitulo, etFecha, etDescripcion, etLugar;
    private Spinner spinnerEstado;
    private Button btnGuardar;
    private DatabaseHelper db;
    private List<Estado> listaEstados;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_nueva_tarea);

        db = new DatabaseHelper(this);

        etTitulo = findViewById(R.id.etTitulo);
        etFecha = findViewById(R.id.etFecha);
        etDescripcion = findViewById(R.id.etDescripcion);
        etLugar = findViewById(R.id.etLugar);
        spinnerEstado = findViewById(R.id.spinnerEstado);
        btnGuardar = findViewById(R.id.btnGuardar);

        configurarSpinnerEstados();
        configurarDatePicker();

        btnGuardar.setOnClickListener(v -> guardarTarea());
    }

    private void configurarSpinnerEstados() {
        listaEstados = db.obtenerTodosEstados();
        List<String> nombresEstados = new ArrayList<>();
        for (Estado estado : listaEstados) {
            nombresEstados.add(estado.getNombre());
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                nombresEstados
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerEstado.setAdapter(adapter);
    }

    private void configurarDatePicker() {
        etFecha.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    NuevaTareaActivity.this,
                    (view, year1, month1, dayOfMonth) -> {
                        String fecha = String.format("%02d/%02d/%d", dayOfMonth, month1 + 1, year1);
                        etFecha.setText(fecha);
                    },
                    year, month, day
            );
            datePickerDialog.show();
        });
    }

    private void guardarTarea() {
        String titulo = etTitulo.getText().toString().trim();
        String fecha = etFecha.getText().toString().trim();
        String descripcion = etDescripcion.getText().toString().trim();
        String lugar = etLugar.getText().toString().trim();

        if (titulo.isEmpty()) {
            Toast.makeText(this, "Por favor ingrese un título", Toast.LENGTH_SHORT).show();
            return;
        }

        if (fecha.isEmpty()) {
            Toast.makeText(this, "Por favor seleccione una fecha", Toast.LENGTH_SHORT).show();
            return;
        }

        int estadoId = listaEstados.get(spinnerEstado.getSelectedItemPosition()).getId();

        Tarea nuevaTarea = new Tarea();
        nuevaTarea.setTitulo(titulo);
        nuevaTarea.setFecha(fecha);
        nuevaTarea.setDescripcion(descripcion);
        nuevaTarea.setLugar(lugar);
        nuevaTarea.setEstadoId(estadoId);

        long resultado = db.insertarTarea(nuevaTarea);

        if (resultado != -1) {
            Toast.makeText(this, "Tarea guardada exitosamente", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Error al guardar la tarea", Toast.LENGTH_SHORT).show();
        }
    }
}