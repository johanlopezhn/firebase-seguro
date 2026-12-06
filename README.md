# Empleados Firebase

App Android (Java) con CRUD de empleados conectada a Firebase Realtime Database, protegida con Firebase Authentication, reglas de seguridad, Cloud Messaging y Crashlytics (Tarea 3.2).

## Configuración

1. Crear proyecto en Firebase Console y registrar la app con el paquete `com.ejemplo.empleadosfirebase`.
2. Descargar `google-services.json` y colocarlo en `app/`.
3. Crear Realtime Database y publicar las reglas de `database.rules.json`.
4. Abrir en Android Studio y ejecutar.

## Funcionalidades
- Crear empleado (push + setValue)
- Listar en tiempo real (addValueEventListener + RecyclerView)
- Editar (setValue/updateChildren)
- Eliminar con confirmación (removeValue)
- Búsqueda por nombre/departamento
- Validación de campos y mensajes de error

## Seguridad y monitoreo (Tarea 3.2)
- **Authentication:** registro, inicio y cierre de sesión con correo y contraseña; sin sesión no se entra al CRUD.
- **Dueño del registro:** cada empleado guarda el `uid` de quien lo creó.
- **Reglas** (`database.rules.json`): lectura con `auth != null`; solo el dueño modifica o elimina; `.validate` de nombre (1–60), correo válido y salario > 0; `usuarios/{uid}` solo accesible por su dueño.
- **FCM:** el token se guarda en `usuarios/{uid}/fcmToken`; `MyFirebaseMessagingService` muestra la notificación (permiso `POST_NOTIFICATIONS` en Android 13+).
- **Crashlytics:** se registra el uid (no el correo), logs y errores no fatales con `recordException()`; el menú ⋮ permite provocar pruebas.
- Pasos de configuración, casos del Rules Playground y guion del video: `docs/GUIA_TAREA_3_2.md`.

## Nota
No subir `google-services.json` real al repositorio.