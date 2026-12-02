package com.example.safedrunk.model

import android.content.Context
import android.content.SharedPreferences
import com.google.firebase.auth.FirebaseAuth

class UserSession(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val auth: FirebaseAuth get() = FirebaseAuth.getInstance()

    val isLoggedIn: Boolean
        get() = auth.currentUser != null

    val uid: String?
        get() = auth.currentUser?.uid

    val userEmail: String?
        get() = auth.currentUser?.email

    // Llamar después de un login exitoso para registrar el usuario en la DB
    fun onLoginSuccess() {
        val currentUid = uid ?: return
        val email = userEmail ?: return
        FirebaseRepository.saveUser(currentUid, email)
    }

    fun logout() {
        auth.signOut()
    }

    companion object {
        private const val PREFS_NAME = "safedrunk_session"

        @Volatile
        private var instance: UserSession? = null

        fun get(context: Context): UserSession =
            instance ?: synchronized(this) {
                instance ?: UserSession(context.applicationContext).also { instance = it }
            }
    }
}
