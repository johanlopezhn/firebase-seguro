package com.ejemplo.empleadosfirebase;

import androidx.annotation.NonNull;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ServerValue;
import com.google.firebase.messaging.FirebaseMessaging;

import java.util.HashMap;
import java.util.Map;

/** Guarda el token FCM del dispositivo en usuarios/{uid}. */
public final class FcmTokenHelper {

    private FcmTokenHelper() { }

    /** Pide el token actual y lo guarda si hay sesión. */
    public static void guardarTokenActual() {
        if (FirebaseAuth.getInstance().getCurrentUser() == null) return;
        FirebaseMessaging.getInstance().getToken().addOnCompleteListener(task -> {
            if (!task.isSuccessful()) {
                CrashReporter.log("No se pudo obtener el token FCM");
                CrashReporter.registrarNoFatal(task.getException());
                return;
            }
            guardarToken(task.getResult());
        });
    }

    /** Guarda un token ya conocido (lo usa onNewToken del servicio). */
    public static void guardarToken(@NonNull String token) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return; // sin sesión no se puede escribir (reglas)

        Map<String, Object> datos = new HashMap<>();
        datos.put("fcmToken", token);
        datos.put("actualizado", ServerValue.TIMESTAMP);

        FirebaseDatabase.getInstance().getReference("usuarios")
                .child(user.getUid())
                .updateChildren(datos)
                .addOnFailureListener(CrashReporter::registrarNoFatal);
    }
}
