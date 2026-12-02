package com.example.safedrunk.model

import android.util.Log
import com.google.firebase.database.FirebaseDatabase

object FirebaseRepository {

    private const val TAG = "FirebaseRepository"

    private val db = FirebaseDatabase.getInstance()

    private val usersRef = db.getReference("users")
    private val sessionsRef = db.getReference("sessions")

    // ── Usuario ──────────────────────────────────────────────────────────────

    fun saveUser(uid: String, email: String) {
        val data = mapOf("email" to email)
        usersRef.child(uid).updateChildren(data)
            .addOnSuccessListener { Log.d(TAG, "Usuario guardado: $email") }
            .addOnFailureListener { Log.w(TAG, "Error al guardar usuario: ${it.message}") }
    }

    // ── Contacto de confianza ────────────────────────────────────────────────

    fun saveContact(uid: String, contact: TrustedContact) {
        val data = mapOf(
            "contactName" to contact.name,
            "contactPhone" to contact.phone
        )
        usersRef.child(uid).updateChildren(data)
            .addOnSuccessListener { Log.d(TAG, "Contacto guardado: ${contact.name}") }
            .addOnFailureListener { Log.w(TAG, "Error al guardar contacto: ${it.message}") }
    }

    // ── Sesión de bloqueo ────────────────────────────────────────────────────

    fun saveSessionActive(uid: String, startTime: Long, endTime: Long) {
        val data = mapOf(
            "active" to true,
            "startTime" to startTime,
            "endTime" to endTime
        )
        sessionsRef.child(uid).setValue(data)
            .addOnSuccessListener { Log.d(TAG, "Sesión activa guardada") }
            .addOnFailureListener { Log.w(TAG, "Error al guardar sesión: ${it.message}") }
    }

    fun saveSessionInactive(uid: String) {
        sessionsRef.child(uid).child("active").setValue(false)
            .addOnSuccessListener { Log.d(TAG, "Sesión marcada inactiva") }
            .addOnFailureListener { Log.w(TAG, "Error al marcar sesión inactiva: ${it.message}") }
    }

    // ── Ubicaciones del recorrido ─────────────────────────────────────────────

    fun saveRoutePoint(uid: String, point: RoutePoint) {
        val data = mapOf(
            "latitude" to point.latitude,
            "longitude" to point.longitude,
            "timeMillis" to point.timeMillis
        )
        db.getReference("routes").child(uid).push().setValue(data)
            .addOnSuccessListener { Log.d(TAG, "Ubicación guardada: ${point.latitude},${point.longitude}") }
            .addOnFailureListener { Log.w(TAG, "Error al guardar ubicación: ${it.message}") }
    }
}
