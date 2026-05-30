package com.oscar.mintory.data;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import com.oscar.mintory.model.Articulo;

// Clase principal que configura la base de datos local usando la librería Room
@Database(entities = {Articulo.class}, version = 4, exportSchema = false)
public abstract class BaseDatosApp extends RoomDatabase {

    // Expone el DAO para que el repositorio pueda interactuar con los datos
    public abstract ArticuloDao articuloDao();

    private static volatile BaseDatosApp INSTANCIA;

    // Devuelve la instancia Singleton de la base de datos para no abrir múltiples conexiones
    public static BaseDatosApp obtenerInstancia(final Context context) {
        if (INSTANCIA == null) {
            synchronized (BaseDatosApp.class) {
                if (INSTANCIA == null) {
                    INSTANCIA = Room.databaseBuilder(context.getApplicationContext(),
                                    BaseDatosApp.class, "mintory_database")
                            .fallbackToDestructiveMigration() // Recrea la base de datos si cambia la versión
                            .build();
                }
            }
        }
        return INSTANCIA;
    }
}