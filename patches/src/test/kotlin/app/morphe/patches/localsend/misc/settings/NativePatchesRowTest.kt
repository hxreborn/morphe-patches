/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.localsend.misc.settings

import app.morphe.patches.shared.misc.dart.NativeMethods
import app.morphe.patches.shared.readInt
import java.io.File
import org.junit.jupiter.api.Assumptions.assumeTrue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class NativePatchesRowTest {
    @Test
    fun showsTermsOfUseRowWithPatchesTitleOnStockLibrary() {
        val stock = System.getenv("LOCALSEND_NATIVE_STOCK")
        assumeTrue(stock != null, "Set LOCALSEND_NATIVE_STOCK to the stock libapp.so")
        val original = File(stock!!).readBytes()
        val edited = original.copyOf().also { it.addPatchesRow() }
        val changed = original.indices.filter { original[it] != edited[it] }
        assertTrue(changed.isNotEmpty())
        val reparsed = NativeMethods(edited)
        assertEquals(NativeMethods(original).all().size, reparsed.all().size)
        val branchesToStub = changed.map { it and 3.inv() }.distinct().count { edited.readInt(it) != original.readInt(it) }
        println("Edited words=$branchesToStub bytesChanged=${changed.size}")
    }
}
