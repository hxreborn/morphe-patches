/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.il2cpp

import app.morphe.patcher.patch.PatchException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

private const val WRITTEN_INSTRUCTION = 0x52800020

class Il2CppLibraryTest {
    @Test
    fun `resolves a method in the image that was asked for`() {
        val library = Il2CppLibrary(fixtureLibrary(), Il2CppMetadata(fixtureMetadata()))

        val alpha = library.methodAddress(FIXTURE_ALPHA, "Gate", "IsOn")
        val beta = library.methodAddress(FIXTURE_BETA, "Gate", "IsOn")

        assertEquals(fixtureFunctionAddressOf(ALPHA, 1), alpha)
        assertEquals(fixtureFunctionAddressOf(BETA, 2), beta)
    }

    @Test
    fun `resolves methods through the variable-width layout of metadata version 39`() {
        val library = Il2CppLibrary(fixtureLibrary(), Il2CppMetadata(fixtureMetadata(version = 39)))

        assertEquals(fixtureFunctionAddressOf(ALPHA, 1), library.methodAddress(FIXTURE_ALPHA, "Gate", "IsOn"))
        assertEquals(fixtureFunctionAddressOf(ALPHA, 2), library.methodAddress(FIXTURE_ALPHA, "Gate", "IsOn", 1))
        assertEquals(fixtureFunctionAddressOf(ALPHA, 3), library.methodAddress(FIXTURE_ALPHA, "Helper", "IsOn", namespace = "Util"))
        assertEquals(fixtureFunctionAddressOf(BETA, 2), library.methodAddress(FIXTURE_BETA, "Gate", "IsOn"))
    }

    @Test
    fun `selects an overload by parameter count`() {
        val library = Il2CppLibrary(fixtureLibrary(), Il2CppMetadata(fixtureMetadata()))

        val address = library.methodAddress(FIXTURE_ALPHA, "Gate", "IsOn", parameterCount = 1)

        assertEquals(fixtureFunctionAddressOf(ALPHA, 2), address)
    }

    @Test
    fun `resolves a type through its namespace`() {
        val library = Il2CppLibrary(fixtureLibrary(), Il2CppMetadata(fixtureMetadata()))

        val address = library.methodAddress(FIXTURE_ALPHA, "Helper", "IsOn", namespace = "Util")

        assertEquals(fixtureFunctionAddressOf(ALPHA, 3), address)
    }

    @Test
    fun `ignores a nested type with the same name`() {
        val library = Il2CppLibrary(fixtureLibrary(), Il2CppMetadata(fixtureMetadata()))

        val address = library.methodAddress(FIXTURE_ALPHA, "Gate", "IsOn")

        assertEquals(fixtureFunctionAddressOf(ALPHA, 1), address)
    }

    @Test
    fun `writes an instruction at the resolved address`() {
        val library = Il2CppLibrary(fixtureLibrary(), Il2CppMetadata(fixtureMetadata()))
        val address = library.methodAddress(FIXTURE_BETA, "Gate", "Other")

        library.writeInstruction(address, WRITTEN_INSTRUCTION)

        assertEquals(WRITTEN_INSTRUCTION, library.readInstruction(address))
    }

    @Test
    fun `fails for an assembly the metadata does not list`() {
        val library = Il2CppLibrary(fixtureLibrary(), Il2CppMetadata(fixtureMetadata()))

        assertFailsWith<PatchException> { library.methodAddress("Gamma.dll", "Gate", "IsOn") }
    }

    @Test
    fun `fails for a method the type does not declare`() {
        val library = Il2CppLibrary(fixtureLibrary(), Il2CppMetadata(fixtureMetadata()))

        assertFailsWith<PatchException> { library.methodAddress(FIXTURE_BETA, "Gate", "Missing") }
    }

    @Test
    fun `fails for a metadata version it was not written for`() {
        assertFailsWith<PatchException> { Il2CppMetadata(fixtureMetadata(version = 24)) }
    }

    @Test
    fun `fails for a library that is not arm64`() {
        val library = fixtureLibrary().also { it[0x12] = 0x3e }

        assertFailsWith<PatchException> { Il2CppLibrary(library, Il2CppMetadata(fixtureMetadata())) }
    }
}
