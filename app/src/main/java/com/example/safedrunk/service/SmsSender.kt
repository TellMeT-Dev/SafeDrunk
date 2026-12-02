package com.example.safedrunk.service

import android.Manifest
import android.app.Activity
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.telephony.SmsManager
import android.util.Log
import androidx.core.content.ContextCompat
import com.example.safedrunk.R
import com.example.safedrunk.model.TrustedContact
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object SmsSender {

    private const val TAG = "SmsSender"
    private const val ACTION_SMS_SENT = "com.example.safedrunk.SMS_SENT"

    fun hasPermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(
            context, Manifest.permission.SEND_SMS
        ) == PackageManager.PERMISSION_GRANTED

    fun send(
        context: Context,
        contact: TrustedContact,
        startTimeMillis: Long,
        userEmail: String?
    ) {
        val timeFormatted = SimpleDateFormat("HH:mm", Locale.getDefault())
            .format(Date(startTimeMillis))

        val senderName = userEmail ?: context.getString(R.string.sms_default_user)
        val message = context.getString(
            R.string.sms_drunk_mode_activated,
            senderName,
            timeFormatted
        )

        // Limpiar el número: quitar espacios, guiones y paréntesis
        val cleanPhone = contact.phone.replace(Regex("[\\s\\-().]+"), "")
        Log.d(TAG, "Enviando SMS a número limpio: $cleanPhone")
        Log.d(TAG, "Mensaje: $message (${message.length} chars)")

        val sentIntent = PendingIntent.getBroadcast(
            context,
            System.currentTimeMillis().toInt(),
            Intent(ACTION_SMS_SENT),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val sentReceiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context, intent: Intent) {
                when (resultCode) {
                    Activity.RESULT_OK ->
                        Log.d(TAG, "SMS enviado correctamente a ${contact.name}")
                    SmsManager.RESULT_ERROR_GENERIC_FAILURE ->
                        Log.w(TAG, "SMS fallido: error genérico (el operador rechazó el mensaje)")
                    SmsManager.RESULT_ERROR_NO_SERVICE ->
                        Log.w(TAG, "SMS fallido: sin servicio de red")
                    SmsManager.RESULT_ERROR_RADIO_OFF ->
                        Log.w(TAG, "SMS fallido: radio apagada / modo avión")
                    SmsManager.RESULT_ERROR_NULL_PDU ->
                        Log.w(TAG, "SMS fallido: PDU nulo")
                    else ->
                        Log.w(TAG, "SMS fallido con código desconocido: $resultCode")
                }
                try { ctx.unregisterReceiver(this) } catch (_: Exception) {}
            }
        }

        context.registerReceiver(
            sentReceiver,
            IntentFilter(ACTION_SMS_SENT),
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
                Context.RECEIVER_NOT_EXPORTED else 0
        )

        try {
            // getDefault() funciona correctamente en Xiaomi/MIUI con dual SIM
            @Suppress("DEPRECATION")
            val smsManager = SmsManager.getDefault()

            // Dividir en partes si el mensaje supera 160 caracteres
            val parts = smsManager.divideMessage(message)
            Log.d(TAG, "Mensaje dividido en ${parts.size} parte(s)")

            if (parts.size == 1) {
                smsManager.sendTextMessage(cleanPhone, null, message, sentIntent, null)
            } else {
                val sentIntents = ArrayList<PendingIntent>(parts.size).apply {
                    repeat(parts.size) { add(sentIntent) }
                }
                smsManager.sendMultipartTextMessage(cleanPhone, null, parts, sentIntents, null)
            }

            Log.d(TAG, "SMS entregado al sistema para $cleanPhone")
        } catch (e: Exception) {
            Log.w(TAG, "Excepción al enviar SMS: ${e.message}")
            try { context.unregisterReceiver(sentReceiver) } catch (_: Exception) {}
        }
    }
}
