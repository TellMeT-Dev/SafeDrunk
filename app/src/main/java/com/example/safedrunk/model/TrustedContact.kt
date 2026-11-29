package com.example.safedrunk.model

data class TrustedContact(
    val name: String,
    val phone: String
) {
    companion object {
        val SAMPLES = listOf(
            TrustedContact("María García", "+34 612 345 678"),
            TrustedContact("Carlos López", "+34 623 456 789"),
            TrustedContact("Ana Martínez", "+34 634 567 890"),
            TrustedContact("Roberto Sánchez", "+34 645 678 901"),
            TrustedContact("Laura Hernández", "+34 656 789 012"),
            TrustedContact("Diego Ramírez", "+34 667 890 123"),
            TrustedContact("Sofía Torres", "+34 678 901 234")
        )
        val DEFAULT = TrustedContact(name = "Michael Acuña", phone = "+57 317 551 5590")
    }
}
