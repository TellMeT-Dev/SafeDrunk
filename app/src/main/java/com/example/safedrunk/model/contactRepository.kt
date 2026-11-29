package com.example.safedrunk.model

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class contactRepository private constructor(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    val contacts: List<TrustedContact> = TrustedContact.SAMPLES

    private val _selected = MutableStateFlow(
        contactSelection.resolve(contacts, prefs.getString(KEY_PHONE, null))
    )
    val selected: StateFlow<TrustedContact> = _selected.asStateFlow()

    fun select(contact: TrustedContact) {
        prefs.edit().putString(KEY_PHONE, contact.phone).apply()
        _selected.value = contact
    }

    companion object {
        private const val PREFS_NAME = "trusted_contact"
        private const val KEY_PHONE = "phone"

        @Volatile
        private var instance: contactRepository? = null

        fun get(context: Context): contactRepository =
            instance ?: synchronized(this) {
                instance ?: contactRepository(context.applicationContext).also { instance = it }
            }
    }
}
