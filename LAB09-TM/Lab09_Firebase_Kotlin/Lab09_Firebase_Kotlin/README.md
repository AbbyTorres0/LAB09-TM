# Lab09 — Firebase Authentication & Cloud Messaging (Kotlin)

**Tecnologías Móviles · UCSM · EPIS**  
Ing. Norbel Villaverde

---

## Estructura del proyecto

```
Lab09_Firebase_Kotlin/
├── app/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/ucsm/lab09/
│       │   ├── LoginActivity.kt          ← Ejercicio 1: Auth
│       │   ├── MainActivity.kt           ← Token FCM + logout
│       │   └── PushNotificationService.kt ← Ejercicio 2: FCM
│       └── res/
│           ├── layout/
│           │   ├── activity_login.xml
│           │   └── activity_main.xml
│           └── values/
│               ├── strings.xml
│               ├── colors.xml
│               └── themes.xml
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

---

## ⚠️ Paso obligatorio antes de compilar

Este proyecto **requiere el archivo `google-services.json`** de tu propio proyecto Firebase.  
El archivo NO está incluido porque contiene claves privadas.

### Cómo obtenerlo:

1. Ve a [console.firebase.google.com](https://console.firebase.google.com)
2. Abre (o crea) tu proyecto Firebase.
3. Ve a **Configuración del proyecto** (⚙️) → pestaña **Tus apps**.
4. Si no hay app Android registrada:
   - Presiona **+ Agregar app** → ícono Android.
   - Nombre del paquete: `com.ucsm.lab09`
   - Presiona **Registrar app**.
5. Descarga `google-services.json`.
6. Cópialo a la carpeta **`app/`** del proyecto.

---

## Habilitación de servicios en Firebase Console

### Firebase Authentication
1. Firebase Console → **Authentication** → **Método de acceso**.
2. Habilitar **Correo electrónico/Contraseña** → Guardar.

### Firebase Cloud Messaging
- FCM se habilita automáticamente al agregar la app a Firebase.
- Para enviar una notificación de prueba:
  1. Firebase Console → **Messaging** → **Crear la primera campaña**.
  2. Tipo: **Mensajes de Firebase Notifications**.
  3. Escribe título y cuerpo.
  4. En **Enviar mensaje de prueba**, pega el token FCM mostrado en la app.
  5. Enviar y observar la notificación en el dispositivo.

---

## Ejercicios implementados

| Ejercicio | Clase | Descripción |
|-----------|-------|-------------|
| 1 | `LoginActivity.kt` | Registro e inicio de sesión con Firebase Auth (Kotlin) |
| 2 | `PushNotificationService.kt` | Recepción de notificaciones FCM con canal de notificación |

---

## Compilar y ejecutar

```bash
# Desde la raíz del proyecto (requiere Android Studio o JDK + SDK)
./gradlew assembleDebug
```

O abrir el proyecto directamente en **Android Studio** y ejecutar con ▶️.
