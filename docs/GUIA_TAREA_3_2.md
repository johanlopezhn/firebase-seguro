# Guía de la Tarea 3.2 – App de empleados segura

## 1. Configuración en Firebase Console (una sola vez)
1. **Authentication → Sign-in method → Correo electrónico/contraseña → Habilitar.**
2. **Realtime Database → Reglas:** pegar el contenido de `database.rules.json` y **Publicar**.
   (Alternativa: `firebase deploy --only database`, ya existe `firebase.json`).
3. **Crashlytics → Habilitar** (el botón aparece al abrir la sección por primera vez).
4. Descargar de nuevo `google-services.json` si cambió algo y colocarlo en `app/` (no se sube al repo).
5. Registros antiguos de la Tarea 3.1 no tienen `uid`: nadie podrá editarlos ni borrarlos. Bórrelos desde la consola y cree datos nuevos desde la app.

## 2. Pruebas en el Rules Playground (Realtime Database → Reglas → Rules Playground)
Prepare antes: cree 2 cuentas en la app (Usuario A y Usuario B), con A cree un empleado y copie su
`uid` y el `id` del empleado desde **Authentication** y **Realtime Database**.
En el Playground: *Simulation type* (get/set/delete), *Location*, *Authenticated* (con el uid) y *Data*.

| # | Regla | Caso | Tipo / ubicación | Auth | Resultado esperado |
|---|-------|------|------------------|------|--------------------|
| 1 | Lectura con sesión | Permitido | get `/empleados` | Sí (uid de A) | Allowed |
| 1 | Lectura con sesión | Denegado | get `/empleados` | No autenticado | Denied |
| 2 | Solo el dueño modifica | Permitido | set `/empleados/{id}` con datos válidos y `uid` = uid de A | A | Allowed |
| 2 | Solo el dueño modifica | Denegado | set `/empleados/{id}` (mismos datos) | B | Denied |
| 2b | Solo el dueño elimina | Permitido | delete `/empleados/{id}` | A | Allowed |
| 2b | Solo el dueño elimina | Denegado | delete `/empleados/{id}` | B | Denied |
| 3 | Validar nombre | Permitido | set con `"nombre":"Ana Pérez"` | A (nuevo id) | Allowed |
| 3 | Validar nombre | Denegado | `"nombre":""` (y otro con 61 caracteres) | A | Denied |
| 4 | Validar correo | Permitido | `"correo":"ana@uth.hn"` | A | Allowed |
| 4 | Validar correo | Denegado | `"correo":"correo-malo"` | A | Denied |
| 5 | Validar salario | Permitido | `"salario":12000` | A | Allowed |
| 5 | Validar salario | Denegado | `"salario":0` (o `"12000"` como texto) | A | Denied |
| 6 | Token en usuarios/{uid} | Permitido | set `/usuarios/{uid de A}` `{"fcmToken":"abc"}` | A | Allowed |
| 6 | Token en usuarios/{uid} | Denegado | set `/usuarios/{uid de A}` | B | Denied |
| 7 | Raíz cerrada | Denegado | set `/` | A | Denied |

JSON base para los casos de escritura (cambie solo el campo que prueba):
```json
{
  "id": "ID_DEL_EMPLEADO",
  "nombre": "Ana Pérez",
  "apellido": "López",
  "puesto": "Analista",
  "departamento": "TI",
  "correo": "ana@uth.hn",
  "telefono": "99999999",
  "salario": 12000,
  "fechaIngreso": "01/12/2026",
  "uid": "UID_DE_A"
}
```
Tome una captura de cada resultado (verde = permitido, rojo = denegado).

## 3. Notificación de prueba (FCM)
1. Ejecute la app en un dispositivo/emulador con Google Play, inicie sesión y **acepte el permiso de notificaciones** (Android 13+).
2. Verifique que aparece `usuarios/{uid}/fcmToken` en Realtime Database.
3. Consola → **Messaging → Nueva campaña → Notificaciones → Enviar mensaje de prueba**, pegue el token y envíe.
4. Pruebe con la app en segundo plano (la muestra el sistema) y en primer plano (la muestra `MyFirebaseMessagingService`).

## 4. Crashlytics
1. Inicie sesión (se registra el **uid**, nunca el correo).
2. Menú ⋮ → **Probar error no fatal** (usa `recordException()`).
3. Menú ⋮ → **Provocar fallo de prueba** → confirmar (la app se cierra).
4. **Vuelva a abrir la app** (el reporte se envía al reiniciar) y espere unos minutos.
5. Consola → Crashlytics → Problemas: muestre el fallo fatal y el no fatal; en el detalle se ven el **log** y el **ID de usuario**.
6. Si no aparece: ejecute fuera de Android Studio (abra la app desde el launcher) y verifique que no hay depurador conectado.

## 5. Subir al repositorio
```bash
git add .
git commit -m "Tarea 3.2: Auth, reglas de seguridad, FCM y Crashlytics"
git push
```
Verifique que `database.rules.json` está en la raíz y que `google-services.json` real NO se subió.

## 6. Guion del video (máx. 4 min)
1. (0:00–0:40) Mostrar `database.rules.json` y la pantalla de inicio de sesión; iniciar sesión con la cuenta A.
2. (0:40–1:30) Crear un empleado; mostrar que en la base aparece con su `uid`.
3. (1:30–2:20) Cerrar sesión, entrar con la cuenta B, abrir el registro de A, intentar guardar/eliminar → mensaje **“Permiso denegado”**.
4. (2:20–3:10) Enviar la notificación de prueba desde la consola y mostrarla en el teléfono.
5. (3:10–4:00) Menú: error no fatal + fallo de prueba, reabrir la app y mostrar el reporte en Crashlytics.
