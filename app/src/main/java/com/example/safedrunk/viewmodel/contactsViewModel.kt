package com.example.safedrunk.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.safedrunk.model.TrustedContact
import com.example.safedrunk.model.contactRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class contactsViewModel(application: Application): AndroidViewModel(application) {
private val repository= contactRepository.get((application))

val uiState: StateFlow<contactUiState> = repository.selected
    .map { selected -> contactUiState(repository.contacts, selected) }
    .stateIn(scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = contactUiState(repository.contacts, repository.selected.value))

    fun selectContact (contact: TrustedContact){
        repository.select(contact)
    }
}