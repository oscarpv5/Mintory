package com.oscar.mintory.data;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import com.oscar.mintory.model.Articulo;

@Database(entities = {Articulo.class}, version = 4, exportSchema = false)
public abstract class BaseDatosApp extends RoomDatabase {

    public abstract ArticuloDao articuloDao();

    private static volatile BaseDatosApp INSTANCIA;

    public static BaseDatosApp obtenerInstancia(final Context context) {
        if (INSTANCIA == null) {
            synchronized (BaseDatosApp.class) {
                if (INSTANCIA == null) {
                    INSTANCIA = Room.databaseBuilder(context.getApplicationContext(),
                                    BaseDatosApp.class, "mintory_database")
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCIA;
    }
}