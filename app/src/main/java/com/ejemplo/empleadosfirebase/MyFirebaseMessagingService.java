package com.ejemplo.empleadosfirebase;

import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

public class MyFirebaseMessagingService extends FirebaseMessagingService {

    /** FCM puede renovar el token en cualquier momento: se vuelve a guardar. */
    @Override
    public void onNewToken(@NonNull String token) {
        super.onNewToken(token);
        FcmTokenHelper.guardarToken(token);
    }

    /** Se llama con la app en primer plano (en segundo plano la muestra el sistema). */
    @Override
    public void onMessageReceived(@NonNull RemoteMessage message) {
        super.onMessageReceived(message);

        String titulo = getString(R.string.app_name);
        String cuerpo = "";

        if (message.getNotification() != null) {
            if (message.getNotification().getTitle() != null) titulo = message.getNotification().getTitle();
            if (message.getNotification().getBody() != null) cuerpo = message.getNotification().getBody();
        } else if (!message.getData().isEmpty()) {
            if (message.getData().get("titulo") != null) titulo = message.getData().get("titulo");
            if (message.getData().get("mensaje") != null) cuerpo = message.getData().get("mensaje");
        }
        mostrarNotificacion(titulo, cuerpo);
    }

    private void mostrarNotificacion(String titulo, String cuerpo) {
        // Android 13+: sin el permiso concedido no se puede publicar.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent pi = PendingIntent.getActivity(this, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, EmpleadosApp.CANAL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(titulo)
                .setContentText(cuerpo)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(cuerpo))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .setContentIntent(pi);

        NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (nm != null) nm.notify((int) System.currentTimeMillis(), builder.build());
    }
}
