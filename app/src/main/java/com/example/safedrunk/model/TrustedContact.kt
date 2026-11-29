package com.example.safedrunk.model

data class TrustedContact(
    val name: String,
    val phone: String
) {
    companion object {
        val DEFAULT = TrustedContact(name = "Michael Acuña", phone = "+57 317 551 5590")
    }
}
