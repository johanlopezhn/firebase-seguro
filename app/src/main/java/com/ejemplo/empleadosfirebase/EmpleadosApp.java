package com.ejemplo.empleadosfirebase;

import android.app.Application;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.os.Build;

public class EmpleadosApp extends Application {

    public static final String CANAL_ID = "empleados_general";

    @Override
    public void onCreate() {
        super.onCreate();
        crearCanalNotificaciones();
    }

    /** El canal debe existir antes de que llegue cualquier notificación (Android 8+). */
    private void crearCanalNotificaciones() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel canal = new NotificationChannel(
                    CANAL_ID,
                    getString(R.string.canal_nombre),
                    NotificationManager.IMPORTANCE_DEFAULT);
            canal.setDescription(getString(R.string.canal_descripcion));
            NotificationManager nm = getSystemService(NotificationManager.class);
            if (nm != null) nm.createNotificationChannel(canal);
        }
    }
}
