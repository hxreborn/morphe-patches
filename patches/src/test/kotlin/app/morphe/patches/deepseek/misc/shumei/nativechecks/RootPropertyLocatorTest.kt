/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.misc.shumei.nativechecks

import app.morphe.patcher.patch.PatchException
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

private val ROOT_PROPERTIES = listOf(
    "ro.debuggable" to 0x3e,
    "ro.debuggable" to 0x24,
    "ro.secure" to 0x19,
    "service.adb.root" to 0x74,
    "init.svc.su_kpbs_daemon" to 0x18,
)

private fun propertyImage(vararg extra: ByteArray) =
    libraryOf(*ROOT_PROPERTIES.map { (name, key) -> encrypted(name, key) }.toTypedArray(), *extra)

internal class RootPropertyLocatorTest {
    @Test
    fun `renames the first character of every root property`() {
        val image = propertyImage()

        val patched = image.withRootPropertiesRenamed()

        ROOT_PROPERTIES.map { it.first }.distinct().forEach { name ->
            image.encryptedStrings(name).forEach { copy ->
                assertEquals("x" + name.drop(1), patched.decrypted(copy.start, name.length, copy.key))
            }
        }
    }

    @Test
    fun `changes one byte per copy and nothing else`() {
        val image = propertyImage()
        val starts = ROOT_PROPERTIES.flatMap { (name, _) -> image.encryptedStrings(name).map { it.start } }

        val changed = changedOffsets(image, image.withRootPropertiesRenamed())

        assertEquals(starts.toSet(), changed.toSet())
        assertEquals(ROOT_PROPERTIES.size, changed.size)
    }

    @Test
    fun `leaves a longer name that only starts with a root property`() {
        val image = propertyImage(encrypted("ro.secure.extra", 0x33))

        val patched = image.withRootPropertiesRenamed()

        val decoy = image.encryptedStrings("ro.secure.extra").single()
        assertEquals("ro.secure.extra", patched.decrypted(decoy.start, "ro.secure.extra".length, decoy.key))
    }

    @Test
    fun `leaves the input untouched`() {
        val image = propertyImage()
        val original = image.copyOf()

        image.withRootPropertiesRenamed()

        assertContentEquals(original, image)
    }

    @Test
    fun `fails when a name has fewer copies than expected`() {
        val image = libraryOf(*ROOT_PROPERTIES.drop(1).map { (name, key) -> encrypted(name, key) }.toTypedArray())

        assertFailsWith<PatchException> { image.withRootPropertiesRenamed() }
    }

    @Test
    fun `fails when a longer name ends with a root property`() {
        val image = propertyImage(encrypted("persist.ro.secure", 0x33))

        assertFailsWith<PatchException> { image.withRootPropertiesRenamed() }
    }
}
