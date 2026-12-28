/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.il2cpp

import app.morphe.patcher.patch.PatchException
import app.morphe.patches.shared.misc.arm64.MaskedPattern
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class Il2CppAssemblyEditorTest {
    private fun editor(version: Int) = Il2CppAssemblyEditor(fixtureLibrary(), Il2CppMetadata(fixtureMetadata(version)), FIXTURE_ALPHA)

    private fun offsetOf(row: Int) = (fixtureFunctionAddressOf(ALPHA, row) - FIXTURE_BASE_ADDRESS).toInt()

    @Test
    fun `finds a nested type by a field it declares`() {
        listOf(31, 39).forEach { version ->
            val editor = editor(version)
            val closure = editor.nestedTypeWithField(editor.topLevelType("Helper", "Util"), "internet")

            assertEquals(offsetOf(7), editor.instanceMethodOffset(closure, 0))
        }
    }

    @Test
    fun `picks the only instance method with the parameter count, skipping constructors and static methods`() {
        listOf(31, 39).forEach { version ->
            val editor = editor(version)
            val closure = editor.nestedTypeWithField(editor.topLevelType("Helper", "Util"), "failureCount")

            assertEquals(offsetOf(5), editor.instanceMethodOffset(closure, 1))
        }
    }

    @Test
    fun `accepts a method only when its body has the expected shape`() {
        val editor = editor(39)
        val closure = editor.nestedTypeWithField(editor.topLevelType("Helper", "Util"), "failureCount")

        assertEquals(offsetOf(5), editor.instanceMethodOffset(closure, 1, MaskedPattern("row five", "05 10 00 00")))
        assertFailsWith<PatchException> { editor.instanceMethodOffset(closure, 1, MaskedPattern("row six", "06 10 00 00")) }
    }

    @Test
    fun `reports a method without a native body by name`() {
        val editor = editor(39)
        val closure = editor.nestedTypeWithField(editor.topLevelType("Helper", "Util"), "failureCount")

        val failure = assertFailsWith<PatchException> { editor.methodOffset(closure, "e", 1) }

        assertContains(failure.message.orEmpty(), "no native body")
    }

    @Test
    fun `fails when no nested type declares the field`() {
        val editor = editor(39)

        assertFailsWith<PatchException> { editor.nestedTypeWithField(editor.topLevelType("Helper", "Util"), "missing") }
    }

    @Test
    fun `fails for a top-level type the assembly does not hold`() {
        assertFailsWith<PatchException> { editor(39).topLevelType("Missing") }
    }

    @Test
    fun `finds a top-level type by the methods it declares and rejects ambiguity`() {
        val beta = Il2CppAssemblyEditor(fixtureLibrary(), Il2CppMetadata(fixtureMetadata(39)), FIXTURE_BETA)

        assertEquals(beta.topLevelType("Gate"), beta.topLevelTypeDeclaring("Other", "IsOn"))
        assertFailsWith<PatchException> { editor(39).topLevelTypeDeclaring("IsOn") }
    }

    @Test
    fun `finds a pattern inside a method body and fails when the body lacks it`() {
        val editor = editor(39)
        val method = offsetOf(5)
        editor.writeInstructions(method, 0x11223344, 0x55667788)

        assertEquals(method, editor.patternOffsetInMethod(method, MaskedPattern("pair", "44 33 22 11 ?? ?? 66 55")))
        assertFailsWith<PatchException> { editor.patternOffsetInMethod(method, MaskedPattern("absent", "de ad be ef")) }
    }

    @Test
    fun `ignores a pattern in the method that follows`() {
        val editor = editor(39)
        editor.writeInstructions(offsetOf(6), 0x11223344)

        assertFailsWith<PatchException> { editor.patternOffsetInMethod(offsetOf(5), MaskedPattern("next", "44 33 22 11")) }
    }

    @Test
    fun `finds the call to a method and fails when the caller never calls it`() {
        val editor = editor(39)
        val caller = offsetOf(5)
        val callee = offsetOf(7)
        editor.writeInstructions(caller + 4, editor.call(caller + 4, callee))

        assertEquals(caller + 4, editor.callOffsetInMethod(caller, callee))
        assertFailsWith<PatchException> { editor.callOffsetInMethod(caller, offsetOf(6)) }
    }

    @Test
    fun `accepts an unused method body only when the routine fits before the next method`() {
        val editor = editor(39)
        val closure = editor.nestedTypeWithField(editor.topLevelType("Helper", "Util"), "internet")

        assertEquals(offsetOf(7), editor.unusedMethodBody(closure, "d", 1))
        assertFailsWith<PatchException> { editor.unusedMethodBody(closure, "d", 1_000_000) }
    }

    @Test
    fun `tells overloads of an unused method apart by parameter count`() {
        val editor = editor(39)
        val gate = editor.topLevelType("Gate")

        assertEquals(offsetOf(1), editor.unusedMethodBody(gate, "IsOn", 1))
        assertEquals(offsetOf(2), editor.unusedMethodBody(gate, "IsOn", 1, parameterCount = 1))
    }
}
