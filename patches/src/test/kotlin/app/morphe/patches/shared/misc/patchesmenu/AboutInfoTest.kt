/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.patchesmenu

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patches.shared.misc.smali.assembleDex
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.nio.ByteBuffer
import kotlin.test.Test
import kotlin.test.assertEquals

internal class AboutInfoTest {
    private val targets = listOf(
        AppTarget(version = "7.12.11", versionCode = 3),
        AppTarget(version = "7.13.0", versionCode = 4, isExperimental = true),
        AppTarget(version = "7.9.2", versionCode = 1),
    )

    @Test
    fun `stable target version is supported`() {
        // when
        val state = supportStateOf("7.9.2", targets)

        // then
        assertEquals("SUPPORTED", state)
    }

    @Test
    fun `experimental target version is experimental`() {
        // when
        val state = supportStateOf("7.13.0", targets)

        // then
        assertEquals("EXPERIMENTAL", state)
    }

    @Test
    fun `unlisted version is not supported`() {
        // when
        val state = supportStateOf("7.12.1", targets)

        // then
        assertEquals("NOT_SUPPORTED", state)
    }

    @Test
    fun `newest supported version compares numerically and skips experimental`() {
        // when
        val version = newestSupportedVersion(targets)

        // then
        assertEquals("7.12.11", version)
    }

    @Test
    fun `newest supported version is empty without a stable target`() {
        // when
        val version = newestSupportedVersion(listOf(AppTarget(version = "1.0", versionCode = 1, isExperimental = true)))

        // then
        assertEquals("", version)
    }

    @Test
    fun `catalog is sorted by name with tab and newline separators`() {
        // when
        val catalog = encodeCatalog(listOf("Zeta" to "Last.", "Alpha" to "First.", "Mid" to ""))

        // then
        assertEquals("Alpha\tFirst.\nMid\t\nZeta\tLast.", catalog)
    }

    @Test
    fun `catalog turns separators inside a name or description into spaces`() {
        // when
        val catalog = encodeCatalog(listOf("A\tB" to "one\r\ntwo"))

        // then
        assertEquals("A B\tone two", catalog)
    }

    @Test
    fun `family patch names add the patches menu to the catalog names`() {
        // when
        val names = familyPatchNames(listOf("AMOLED dark theme", "Accent color"))

        // then
        assertEquals(listOf("AMOLED dark theme", "Accent color", "Patches menu"), names)
    }

    @Test
    fun `family patch names keep a catalog patch named like the menu once`() {
        // when
        val names = familyPatchNames(listOf("Patches menu"))

        // then
        assertEquals(listOf("Patches menu"), names)
    }

    @Test
    fun `scopes are joined by newline with line breaks turned into spaces`() {
        // when
        val joined = encodeScopes(listOf("Shared", "Bad\nScope", "\n"))

        // then
        assertEquals("Shared\nBad Scope", joined)
    }

    @Test
    fun `every about stub calls the host method of the same name`() {
        // given
        val stubs = listOf("add", "addPatchStatusRow", "addNotApplied")
        val source = stubs.joinToString("\n", ".class public Lexample/Rows;\n.super Ljava/lang/Object;\n") {
            ".method static $it(Ljava/lang/Object;Ljava/util/List;)V\n.registers 2\nreturn-void\n.end method"
        }
        val rows = MutableClass(
            DexBackedDexFile(Opcodes.getDefault(), ByteBuffer.wrap(assembleDex(listOf(source)))).classes.single(),
        )

        // when
        rows.forwardAboutRows()

        // then
        val targets = rows.methods.associate { method ->
            val call = method.implementation!!.instructions.first() as ReferenceInstruction
            method.name to (call.reference as MethodReference).name
        }
        assertEquals(stubs.associateWith { it }, targets)
    }
}
