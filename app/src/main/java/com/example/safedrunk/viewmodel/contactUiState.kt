package com.example.safedrunk.viewmodel

import com.example.safedrunk.model.TrustedContact

data class contactUiState(val contacts: List<TrustedContact> = TrustedContact.SAMPLES,
    val selected: TrustedContact = TrustedContact.DEFAULT
)
