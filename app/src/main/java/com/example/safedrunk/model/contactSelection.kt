package com.example.safedrunk.model

object contactSelection {
    fun resolve(available: List<TrustedContact>, savedPhone: String?): TrustedContact =
        available.find { it.phone == savedPhone } ?: TrustedContact.DEFAULT

}