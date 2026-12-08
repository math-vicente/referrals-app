package dev.mathvicente.referrals.presentation.share

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class FirstNameTest {

    /** UI-002: o primeiro nome é o nome sem os espaços das pontas, até o primeiro espaço; sem nome, `null`. */
    @Test
    fun givenNames_whenExtractingFirstName_thenFirstWhitespaceToken() {
        assertEquals("Gabrielle", firstNameOf("Gabrielle V"))
        assertEquals("Ana", firstNameOf("  Ana \t Maria "))
        assertEquals("Joca", firstNameOf("Joca"))
        assertNull(firstNameOf(null))
        assertNull(firstNameOf("   "))
    }
}
