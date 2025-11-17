package com.example.agenda_tareas_venegas.database;


import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import com.example.agenda_tareas_venegas.models.Estado;
import com.example.agenda_tareas_venegas.models.Tarea;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "gestor_tareas.db";
    private static final int DATABASE_VERSION = 1;

    // Tabla Estados
    private static final String TABLE_ESTADOS = "estados";
    private static final String COLUMN_ESTADO_ID = "id";
    private static final String COLUMN_ESTADO_NOMBRE = "nombre";

    // Tabla Tareas
    private static final String TABLE_TAREAS = "tareas";
    private static final String COLUMN_TAREA_ID = "id";
    private static final String COLUMN_TAREA_FECHA = "fecha";
    private static final String COLUMN_TAREA_TITULO = "titulo";
    private static final String COLUMN_TAREA_DESCRIPCION = "descripcion";
    private static final String COLUMN_TAREA_LUGAR = "lugar";
    private static final String COLUMN_TAREA_ESTADO_ID = "estado_id";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Crear tabla Estados
        String createEstados = "CREATE TABLE " + TABLE_ESTADOS + "("
                + COLUMN_ESTADO_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_ESTADO_NOMBRE + " TEXT NOT NULL"
                + ")";
        db.execSQL(createEstados);

        // Crear tabla Tareas
        String createTareas = "CREATE TABLE " + TABLE_TAREAS + "("
                + COLUMN_TAREA_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_TAREA_FECHA + " TEXT NOT NULL,"
                + COLUMN_TAREA_TITULO + " TEXT NOT NULL,"
                + COLUMN_TAREA_DESCRIPCION + " TEXT,"
                + COLUMN_TAREA_LUGAR + " TEXT,"
                + COLUMN_TAREA_ESTADO_ID + " INTEGER,"
                + "FOREIGN KEY(" + COLUMN_TAREA_ESTADO_ID + ") REFERENCES "
                + TABLE_ESTADOS + "(" + COLUMN_ESTADO_ID + ")"
                + ")";
        db.execSQL(createTareas);

        // Insertar estados por defecto
        insertarEstadosIniciales(db);
    }

    private void insertarEstadosIniciales(SQLiteDatabase db) {
        ContentValues values = new ContentValues();

        values.put(COLUMN_ESTADO_NOMBRE, "Pendiente");
        db.insert(TABLE_ESTADOS, null, values);

        values.put(COLUMN_ESTADO_NOMBRE, "En Ejecución");
        db.insert(TABLE_ESTADOS, null, values);

        values.put(COLUMN_ESTADO_NOMBRE, "Realizado");
        db.insert(TABLE_ESTADOS, null, values);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TAREAS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ESTADOS);
        onCreate(db);
    }

    // Método para insertar una tarea
    public long insertarTarea(Tarea tarea) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TAREA_FECHA, tarea.getFecha());
        values.put(COLUMN_TAREA_TITULO, tarea.getTitulo());
        values.put(COLUMN_TAREA_DESCRIPCION, tarea.getDescripcion());
        values.put(COLUMN_TAREA_LUGAR, tarea.getLugar());
        values.put(COLUMN_TAREA_ESTADO_ID, tarea.getEstadoId());

        long id = db.insert(TABLE_TAREAS, null, values);
        db.close();
        return id;
    }

    // Método para actualizar el estado de una tarea
    public int actualizarEstadoTarea(int tareaId, int nuevoEstadoId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TAREA_ESTADO_ID, nuevoEstadoId);

        int result = db.update(TABLE_TAREAS, values,
                COLUMN_TAREA_ID + " = ?",
                new String[]{String.valueOf(tareaId)});
        db.close();
        return result;
    }

    // Método para obtener todas las tareas por estado
    public List<Tarea> obtenerTareasPorEstado(int estadoId) {
        List<Tarea> listaTareas = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT t.*, e." + COLUMN_ESTADO_NOMBRE +
                " FROM " + TABLE_TAREAS + " t " +
                " INNER JOIN " + TABLE_ESTADOS + " e ON t." + COLUMN_TAREA_ESTADO_ID +
                " = e." + COLUMN_ESTADO_ID +
                " WHERE t." + COLUMN_TAREA_ESTADO_ID + " = ?";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(estadoId)});

        if (cursor.moveToFirst()) {
            do {
                Tarea tarea = new Tarea();
                tarea.setId(cursor.getInt(0));
                tarea.setFecha(cursor.getString(1));
                tarea.setTitulo(cursor.getString(2));
                tarea.setDescripcion(cursor.getString(3));
                tarea.setLugar(cursor.getString(4));
                tarea.setEstadoId(cursor.getInt(5));
                tarea.setEstadoNombre(cursor.getString(6));
                listaTareas.add(tarea);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return listaTareas;
    }

    // Método para obtener todos los estados
    public List<Estado> obtenerTodosEstados() {
        List<Estado> listaEstados = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_ESTADOS, null, null, null, null, null, null);

        if (cursor.moveToFirst()) {
            do {
                Estado estado = new Estado(
                        cursor.getInt(0),
                        cursor.getString(1)
                );
                listaEstados.add(estado);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return listaEstados;
    }

    // Método para obtener una tarea por ID
    public Tarea obtenerTareaPorId(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Tarea tarea = null;

        String query = "SELECT t.*, e." + COLUMN_ESTADO_NOMBRE +
                " FROM " + TABLE_TAREAS + " t " +
                " INNER JOIN " + TABLE_ESTADOS + " e ON t." + COLUMN_TAREA_ESTADO_ID +
                " = e." + COLUMN_ESTADO_ID +
                " WHERE t." + COLUMN_TAREA_ID + " = ?";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(id)});

        if (cursor.moveToFirst()) {
            tarea = new Tarea();
            tarea.setId(cursor.getInt(0));
            tarea.setFecha(cursor.getString(1));
            tarea.setTitulo(cursor.getString(2));
            tarea.setDescripcion(cursor.getString(3));
            tarea.setLugar(cursor.getString(4));
            tarea.setEstadoId(cursor.getInt(5));
            tarea.setEstadoNombre(cursor.getString(6));
        }

        cursor.close();
        db.close();
        return tarea;
    }
}
