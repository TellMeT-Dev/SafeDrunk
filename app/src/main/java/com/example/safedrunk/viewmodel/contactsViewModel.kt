package com.example.safedrunk.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.safedrunk.model.TrustedContact
import com.example.safedrunk.model.contactRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class contactsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = contactRepository.get(application)

    val uiState: StateFlow<contactUiState> = combine(
        repository.contacts,
        repository.selected
    ) { contacts, selected ->
        contactUiState(contacts, selected)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = contactUiState(repository.contacts.value, repository.selected.value)
    )

    fun selectContact(contact: TrustedContact) {
        repository.select(contact)
    }

    fun addContact(name: String, phone: String) {
        repository.addContact(TrustedContact(name.trim(), phone.trim()))
    }
}
