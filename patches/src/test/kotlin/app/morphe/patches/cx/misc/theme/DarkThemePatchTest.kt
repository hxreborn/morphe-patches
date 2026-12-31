/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.cx.misc.theme

import app.morphe.patches.shared.misc.smali.assembleDex
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import java.io.ByteArrayInputStream
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

private const val FIXTURE_CLASS = "Lfixture/Theme;"

private val FIXTURE = """
    .class public $FIXTURE_CLASS
    .super Ljava/lang/Object;

    .method public static patched(Landroid/content/Context;)I
        .registers 1
        invoke-static { p0 }, Lapp/hxreborn/extension/cx/theme/DarkTheme;->nightMode(Landroid/content/Context;)I
        move-result p0
        return p0
    .end method

    .method public static original(Landroid/content/Context;)I
        .registers 1
        invoke-static { p0 }, Lfixture/Original;->nightMode(Landroid/content/Context;)I
        move-result p0
        return p0
    .end method

    .method public static wrongReturn(Landroid/content/Context;)V
        .registers 1
        invoke-static { p0 }, Lapp/hxreborn/extension/cx/theme/DarkTheme;->nightMode(Landroid/content/Context;)V
        return-void
    .end method

    .method public static noCall()V
        .registers 0
        return-void
    .end method
""".trimIndent()

internal class DarkThemePatchTest {

    private fun instructionsOf(name: String) = DexBackedDexFile
        .fromInputStream(Opcodes.getDefault(), ByteArrayInputStream(assembleDex(listOf(FIXTURE))))
        .classes
        .single { it.type == FIXTURE_CLASS }
        .methods
        .single { it.name == name }
        .implementation!!
        .instructions

    @Test
    fun `detects the injected extension call`() {
        assertTrue(instructionsOf("patched").hasExtensionNightModeCall())
    }

    @Test
    fun `ignores a call to the original app method`() {
        assertFalse(instructionsOf("original").hasExtensionNightModeCall())
    }

    @Test
    fun `ignores the same method name with a different signature`() {
        assertFalse(instructionsOf("wrongReturn").hasExtensionNightModeCall())
    }

    @Test
    fun `ignores a method without any night mode call`() {
        assertFalse(instructionsOf("noCall").hasExtensionNightModeCall())
    }
}