package com.lumora.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ProviderRoutingTest {
    private val jio = ProviderRouting.Provider("jio", listOf("Jio TV"), true)
    private val crown = ProviderRouting.Provider("crown", listOf("Crown TV"), true)

    @Test fun providerAlias() {
        assertEquals(ProviderRouting.Query("Zee Talkies", "jio"), ProviderRouting.parse("Play Zee Talkies from JioTV", listOf(jio, crown)))
    }
    @Test fun disabledExplicitProviderDoesNotBecomeAnotherProvider() {
        assertEquals("jio", ProviderRouting.parse("Play Zee Talkies from JioTV", listOf(jio.copy(enabled = false), crown)).providerKey)
        assertEquals(listOf(crown), ProviderRouting.ordered(listOf(jio.copy(enabled = false), crown), listOf("jio")))
    }
    @Test fun duplicateProviderNameIsAmbiguous() {
        assertTrue(ProviderRouting.parse("Play Zee Talkies from JioTV", listOf(jio, jio.copy(key = "other"))).ambiguousProvider)
    }
    @Test fun priorityIsStableAndDeduplicated() {
        assertEquals(listOf(crown, jio), ProviderRouting.ordered(listOf(jio, crown, jio), listOf("crown")))
    }
    @Test fun preservesIndicCombiningMarks() {
        assertEquals("झीटॉकीज", ProviderRouting.normalize("झी टॉकीज"))
    }
}
