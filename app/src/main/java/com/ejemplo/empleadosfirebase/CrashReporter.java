package com.ejemplo.empleadosfirebase;

import com.google.firebase.crashlytics.FirebaseCrashlytics;

/**
 * Punto único de acceso a Crashlytics.
 * Regla de privacidad: solo se registra el uid del usuario.
 * NUNCA se envía el correo ni la contraseña.
 */
public final class CrashReporter {

    private CrashReporter() { }

    public static void identificarUsuario(String uid) {
        if (uid != null) FirebaseCrashlytics.getInstance().setUserId(uid);
    }

    public static void limpiarUsuario() {
        FirebaseCrashlytics.getInstance().setUserId("");
    }

    public static void log(String mensaje) {
        FirebaseCrashlytics.getInstance().log(mensaje);
    }

    public static void registrarNoFatal(Throwable t) {
        if (t != null) FirebaseCrashlytics.getInstance().recordException(t);
    }

    /** Error no fatal controlado: aparece en Crashlytics como "No fatal". */
    public static void provocarErrorNoFatal() {
        try {
            Integer.parseInt("no-es-un-numero");
        } catch (NumberFormatException e) {
            log("Prueba: error no fatal provocado desde el menu");
            registrarNoFatal(e);
        }
    }

    /** Fallo fatal de prueba: cierra la app y se reporta al reabrirla. */
    public static void provocarFalloFatal() {
        log("Prueba: fallo fatal provocado desde el menu");
        throw new RuntimeException("Fallo de prueba de Crashlytics (Tarea 3.2)");
    }
}
