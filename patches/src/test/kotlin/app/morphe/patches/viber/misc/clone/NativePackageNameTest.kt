/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.viber.misc.clone

import app.morphe.patcher.patch.PatchException
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertFailsWith

class NativePackageNameTest {
    private val original = "com.viber.voip"
    private val libraryPath = "lib/arm64-v8a/libVoipEngineNative.so"

    private fun encoded(value: String) = (value.map { it.code xor 3 } + 0).map { it.toByte() }.toByteArray()

    private val neighbour = encoded("sffq")

    private fun rename(library: ByteArray, clone: String) =
        library.copyOf().also {
            val edit = locateNativePackageName(libraryPath, library, original, clone)
            edit.bytes.copyInto(it, edit.offset)
        }

    @Test
    fun `replaces the encoded name and keeps the terminator and neighbours`() {
        val result = rename(byteArrayOf(9, 9) + encoded(original) + neighbour, "com.viber.voi1")

        assertContentEquals(byteArrayOf(9, 9) + encoded("com.viber.voi1") + neighbour, result)
    }

    @Test
    fun `pads a shorter name with zero bytes inside the original region`() {
        val result = rename(encoded(original) + neighbour, "com.viber.v1")

        assertContentEquals(encoded("com.viber.v1") + byteArrayOf(0, 0) + neighbour, result)
    }

    @Test
    fun `fails when the encoded name is missing`() {
        assertFailsWith<PatchException> {
            rename(byteArrayOf(1, 2, 3), "com.viber.voi1")
        }
    }

    @Test
    fun `fails when the encoded name appears twice`() {
        assertFailsWith<PatchException> {
            rename(encoded(original) + encoded(original), "com.viber.voi1")
        }
    }

    @Test
    fun `fails when the clone name is longer than the original`() {
        assertFailsWith<PatchException> {
            rename(encoded(original), "com.viber.voip.clone1")
        }
    }
}
