package com.ucsm.lab09

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

/**
 * PushNotificationService — Ejercicio 2: Firebase Cloud Messaging (FCM).
 *
 * Extiende FirebaseMessagingService para:
 *  - Recibir mensajes push cuando la app está en primer plano (onMessageReceived).
 *  - Gestionar la rotación del token FCM del dispositivo (onNewToken).
 *  - Crear y mostrar notificaciones en la bandeja del sistema.
 *
 * Registrado en AndroidManifest.xml con el intent-filter:
 *   com.google.firebase.MESSAGING_EVENT
 *
 * Tecnologías Móviles — Lab. 09
 * UCSM · EPIS
 */
class PushNotificationService : FirebaseMessagingService() {

    companion object {
        private const val TAG          = "FCM_Service"
        const val CHANNEL_ID           = "fcm_lab09_channel"
        private const val CHANNEL_NAME = "Notificaciones Lab09"
    }

    // ──────────────────────────────────────────────
    // Recepción de mensajes (app en primer plano)
    // ──────────────────────────────────────────────

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        Log.d(TAG, "Mensaje recibido de: ${remoteMessage.from}")

        // Datos del mensaje (puede venir como notification o como data payload)
        val title = remoteMessage.notification?.title
            ?: remoteMessage.data["title"]
            ?: "Nueva notificación"

        val body = remoteMessage.notification?.body
            ?: remoteMessage.data["body"]
            ?: ""

        Log.d(TAG, "Título: $title | Cuerpo: $body")

        // Mostrar notificación en la bandeja del sistema
        showNotification(title, body)
    }

    // ──────────────────────────────────────────────
    // Rotación / generación del token FCM
    // ──────────────────────────────────────────────

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d(TAG, "Token FCM actualizado: $token")
        // TODO: Enviar el nuevo token al servidor propio si se utiliza
        //       un backend personalizado para el envío de notificaciones.
        // sendTokenToServer(token)
    }

    // ──────────────────────────────────────────────
    // Construcción y visualización de la notificación
    // ──────────────────────────────────────────────

    private fun showNotification(title: String, body: String) {
        // Crear el canal de notificación (obligatorio en Android 8+)
        createNotificationChannel()

        // Intent que abre MainActivity al tocar la notificación
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE
        )

        // Construir la notificación
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        // Mostrar la notificación (ID único basado en timestamp)
        try {
            NotificationManagerCompat.from(this)
                .notify(System.currentTimeMillis().toInt(), notification)
        } catch (e: SecurityException) {
            // El usuario denegó el permiso POST_NOTIFICATIONS
            Log.w(TAG, "Permiso de notificaciones denegado: ${e.message}")
        }
    }

    // ──────────────────────────────────────────────
    // Canal de notificación (Android 8+ / API 26+)
    // ──────────────────────────────────────────────

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Canal de notificaciones push de Firebase Cloud Messaging"
                enableLights(true)
                enableVibration(true)
            }
            getSystemService(NotificationManager::class.java)
                ?.createNotificationChannel(channel)
        }
    }
}
