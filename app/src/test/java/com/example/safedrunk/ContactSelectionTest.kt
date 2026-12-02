package com.example.safedrunk

import com.example.safedrunk.model.contactSelection
import com.example.safedrunk.model.TrustedContact
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ContactSelectionTest {

    private val contacts = listOf(
        TrustedContact("Ana López", "+57 300 111 2222"),
        TrustedContact("Carlos Pérez", "+57 311 333 4444"),
        TrustedContact("María Torres", "+57 322 555 6666")
    )

    @Test
    fun `recupera el contacto guardado`() {
        val saved = contacts[2]
        assertEquals(saved, contactSelection.resolve(contacts, saved.phone))
    }

    @Test
    fun `sin contacto guardado devuelve el primero de la lista`() {
        assertEquals(contacts[0], contactSelection.resolve(contacts, null))
    }

    @Test
    fun `si el contacto guardado no existe devuelve el primero de la lista`() {
        assertEquals(contacts[0], contactSelection.resolve(contacts, "+00 000 000 000"))
    }

    @Test
    fun `con lista vacia devuelve null`() {
        assertNull(contactSelection.resolve(emptyList(), null))
    }
}
