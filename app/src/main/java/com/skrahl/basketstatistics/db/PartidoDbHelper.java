package com.skrahl.basketstatistics.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.skrahl.basketstatistics.model.Partido;

import java.util.ArrayList;
import java.util.List;

public class PartidoDbHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "basket_statistics_local.db";
    private static final int DB_VERSION = 1;

    public static final String TABLE_PARTIDOS = "partidos";
    public static final String COL_ID = "id";
    public static final String COL_RIVAL = "rival";
    public static final String COL_FECHA = "fecha";
    public static final String COL_PTS_FAVOR = "puntos_favor";
    public static final String COL_PTS_CONTRA = "puntos_contra";
    public static final String COL_CONDICION = "condicion";
    public static final String COL_OFICIAL = "es_oficial";
    public static final String COL_CALIFICACION = "calificacion";
    public static final String COL_CANCHA = "cancha";

    public PartidoDbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String sql = "CREATE TABLE " + TABLE_PARTIDOS + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_RIVAL + " TEXT NOT NULL, "
                + COL_FECHA + " TEXT NOT NULL, "
                + COL_PTS_FAVOR + " INTEGER NOT NULL, "
                + COL_PTS_CONTRA + " INTEGER NOT NULL, "
                + COL_CONDICION + " TEXT NOT NULL, "
                + COL_OFICIAL + " INTEGER NOT NULL, "
                + COL_CALIFICACION + " REAL NOT NULL, "
                + COL_CANCHA + " TEXT"
                + ")";
        db.execSQL(sql);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PARTIDOS);
        onCreate(db);
    }

    public long insertarPartido(Partido p) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = crearContentValues(p);
        return db.insert(TABLE_PARTIDOS, null, cv);
    }

    public List<Partido> obtenerTodos() {
        List<Partido> lista = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.query(
                TABLE_PARTIDOS,
                null,
                null,
                null,
                null,
                null,
                COL_ID + " DESC"
        )) {
            while (cursor.moveToNext()) {
                Partido p = new Partido(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_RIVAL)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_FECHA)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_PTS_FAVOR)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_PTS_CONTRA)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_CONDICION)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_OFICIAL)) == 1,
                        cursor.getFloat(cursor.getColumnIndexOrThrow(COL_CALIFICACION)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_CANCHA))
                );
                lista.add(p);
            }
        }
        return lista;
    }

    public int actualizarPartido(Partido p) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = crearContentValues(p);
        return db.update(TABLE_PARTIDOS, cv, COL_ID + " = ?", new String[]{String.valueOf(p.getId())});
    }

    public int eliminarPartido(int id) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(TABLE_PARTIDOS, COL_ID + " = ?", new String[]{String.valueOf(id)});
    }

    private ContentValues crearContentValues(Partido p) {
        ContentValues cv = new ContentValues();
        cv.put(COL_RIVAL, p.getRival());
        cv.put(COL_FECHA, p.getFecha());
        cv.put(COL_PTS_FAVOR, p.getPuntosFavor());
        cv.put(COL_PTS_CONTRA, p.getPuntosContra());
        cv.put(COL_CONDICION, p.getCondicion());
        cv.put(COL_OFICIAL, p.isEsOficial() ? 1 : 0);
        cv.put(COL_CALIFICACION, p.getCalificacion());
        cv.put(COL_CANCHA, p.getCancha());
        return cv;
    }
}