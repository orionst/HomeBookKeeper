package com.orionst.homebookkeeper.feature.family.domain

import com.orionst.homebookkeeper.core.domain.LibraryFailure
import com.orionst.homebookkeeper.core.domain.Problem
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class FamilyTest {
    private val family = Family("id", "Home", "owner", listOf(Member("owner", "Owner@example.org")))

    @Test
    fun invitationsRequireOwnerAndNewAddress() {
        val denied = assertFailsWith<LibraryFailure> {
            family.invitationAddress("guest", "a@example.org")
        }
        assertEquals(Problem.Access, denied.problem)
        val duplicate = assertFailsWith<LibraryFailure> {
            family.invitationAddress("owner", " owner@example.org ")
        }
        assertEquals(Problem.Invalid, duplicate.problem)
        assertEquals("a@example.org", family.invitationAddress("owner", " A@example.org "))
    }

    @Test
    fun familyNameIsTrimmedAndBounded() {
        assertEquals("Home", validatedFamilyName(" Home "))
        assertFailsWith<LibraryFailure> {
            validatedFamilyName("   ")
        }
        assertFailsWith<LibraryFailure> {
            validatedFamilyName("a".repeat(101))
        }
    }
}
