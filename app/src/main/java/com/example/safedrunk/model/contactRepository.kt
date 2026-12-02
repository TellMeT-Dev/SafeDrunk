package com.example.safedrunk.model

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class contactRepository private constructor(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _contacts = MutableStateFlow(loadContacts())
    val contacts: StateFlow<List<TrustedContact>> = _contacts.asStateFlow()

    private val _selected = MutableStateFlow(
        contactSelection.resolve(_contacts.value, prefs.getString(KEY_PHONE, null))
    )
    val selected: StateFlow<TrustedContact?> = _selected.asStateFlow()

    fun select(contact: TrustedContact) {
        prefs.edit().putString(KEY_PHONE, contact.phone).apply()
        _selected.value = contact

        // Subir el contacto seleccionado a Firebase
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (uid != null) {
            FirebaseRepository.saveContact(uid, contact)
        }
    }

    fun addContact(contact: TrustedContact) {
        val updated = _contacts.value + contact
        _contacts.value = updated
        saveContacts(updated)
        // Si no había ninguno seleccionado, seleccionar el primero añadido
        if (_selected.value == null) {
            select(contact)
        }
    }

    private fun loadContacts(): List<TrustedContact> {
        val saved = prefs.getStringSet(KEY_CONTACTS, emptySet()) ?: emptySet()
        return saved.mapNotNull { entry ->
            val parts = entry.split(SEPARATOR)
            if (parts.size == 2) TrustedContact(parts[0], parts[1]) else null
        }.sortedBy { it.name }
    }

    private fun saveContacts(contacts: List<TrustedContact>) {
        val encoded = contacts.map { "${it.name}${SEPARATOR}${it.phone}" }.toSet()
        prefs.edit().putStringSet(KEY_CONTACTS, encoded).apply()
    }

    companion object {
        private const val PREFS_NAME = "trusted_contact"
        private const val KEY_PHONE = "phone"
        private const val KEY_CONTACTS = "user_contacts"
        private const val SEPARATOR = "||"

        @Volatile
        private var instance: contactRepository? = null

        fun get(context: Context): contactRepository =
            instance ?: synchronized(this) {
                instance ?: contactRepository(context.applicationContext).also { instance = it }
            }
    }
}
