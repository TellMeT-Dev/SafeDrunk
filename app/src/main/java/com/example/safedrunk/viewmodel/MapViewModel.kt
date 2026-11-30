package com.example.safedrunk.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.safedrunk.model.Route
import com.example.safedrunk.model.RouteRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class MapViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = RouteRepository.get(application)

    val uiState: StateFlow<mapUiState> = repository.route
        .map { mapUiState(it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = mapUiState(repository.route.value)
        )

    fun loadSampleRoute() {
        repository.replace(Route.sample(System.currentTimeMillis()))
    }
}
