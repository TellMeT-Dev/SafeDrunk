package com.example.safedrunk

import com.example.safedrunk.model.contactSelection
import com.example.safedrunk.model.TrustedContact
import org.junit.Assert.assertEquals
import org.junit.Test

class ContactSelectionTest {

    private val contacts = TrustedContact.SAMPLES

    @Test
    fun `recupera el contacto guardado`() {
        val saved = contacts[2]
        assertEquals(saved, contactSelection.resolve(contacts, saved.phone))
    }

    @Test
    fun `sin contacto guardado usa el predeterminado`() {
        assertEquals(TrustedContact.DEFAULT, contactSelection.resolve(contacts, null))
    }

    @Test
    fun `si el contacto guardado ya no existe usa el predeterminado`() {
        assertEquals(TrustedContact.DEFAULT, contactSelection.resolve(contacts, "+00 000 000 000"))
    }
}
