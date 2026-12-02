package com.example.safedrunk.model

object contactSelection {
    // Devuelve el contacto guardado, o null si la lista está vacía o no hay coincidencia
    fun resolve(available: List<TrustedContact>, savedPhone: String?): TrustedContact? =
        available.find { it.phone == savedPhone } ?: available.firstOrNull()
}
