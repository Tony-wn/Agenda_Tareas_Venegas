package com.example.agenda_tareas_venegas;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.agenda_tareas_venegas.adapters.TareaAdapter;
import com.example.agenda_tareas_venegas.database.DatabaseHelper;
import com.example.agenda_tareas_venegas.models.Estado;
import com.example.agenda_tareas_venegas.models.Tarea;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements TareaAdapter.OnEstadoCambiadoListener {

    private RecyclerView recyclerView;
    private TareaAdapter adapter;
    private DatabaseHelper db;
    private Spinner spinnerEstados;
    private Button btnNuevaTarea;
    private List<Estado> listaEstados;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = new DatabaseHelper(this);

        recyclerView = findViewById(R.id.recyclerViewTareas);
        spinnerEstados = findViewById(R.id.spinnerEstados);
        btnNuevaTarea = findViewById(R.id.btnNuevaTarea);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TareaAdapter(this, new ArrayList<>(), this);
        recyclerView.setAdapter(adapter);

        configurarSpinner();

        btnNuevaTarea.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, NuevaTareaActivity.class);
            startActivity(intent);
        });
    }

    private void configurarSpinner() {
        listaEstados = db.obtenerTodosEstados();

        List<String> nombresEstados = new ArrayList<>();
        for (Estado estado : listaEstados) {
            nombresEstados.add(estado.getNombre());
        }

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                nombresEstados
        );
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerEstados.setAdapter(spinnerAdapter);

        spinnerEstados.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                cargarTareasPorEstado(listaEstados.get(position).getId());
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void cargarTareasPorEstado(int estadoId) {
        List<Tarea> tareas = db.obtenerTareasPorEstado(estadoId);
        adapter.actualizarLista(tareas);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (spinnerEstados.getSelectedItemPosition() >= 0) {
            int estadoId = listaEstados.get(spinnerEstados.getSelectedItemPosition()).getId();
            cargarTareasPorEstado(estadoId);
        }
    }

    @Override
    public void onEstadoCambiado() {
        if (spinnerEstados.getSelectedItemPosition() >= 0) {
            int estadoId = listaEstados.get(spinnerEstados.getSelectedItemPosition()).getId();
            cargarTareasPorEstado(estadoId);
        }
    }
}