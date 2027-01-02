/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.clone

import app.morphe.patcher.patch.OptionException
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.aliexpress.misc.clone.cloneAppPatch as aliexpressCloneAppPatch
import app.morphe.patches.musclewiki.misc.clone.cloneAppPatch as musclewikiCloneAppPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.terabox.misc.clone.cloneAppPatch as teraboxCloneAppPatch
import app.morphe.patches.viber.misc.clone.cloneAppPatch as viberCloneAppPatch
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

private const val OPTION = "packageName"

internal class CloneOptionsTest {
    private fun Patch.offeredPackageName(choice: String) = options[OPTION].values?.get(choice)

    private fun assertCloneNames(patch: Patch, first: String, second: String, oldFirst: String) {
        assertEquals(first, patch.options[OPTION].default)
        assertEquals(first, patch.offeredPackageName("Clone 1"))
        assertEquals(second, patch.offeredPackageName("Clone 2"))
        assertEquals(oldFirst, patch.offeredPackageName("Clone 1 (old name)"))
    }

    @Test
    fun `append hx to the original package name`() {
        assertCloneNames(
            aliexpressCloneAppPatch,
            "com.alibaba.aliexpresshd.hx",
            "com.alibaba.aliexpresshd.hx2",
            "com.alibaba.aliexpresshd.clone1",
        )
        assertCloneNames(teraboxCloneAppPatch, "com.dubox.drive.hx", "com.dubox.drive.hx2", "com.dubox.drive.clone1")
        assertCloneNames(
            musclewikiCloneAppPatch,
            "com.musclewiki.macro.hx",
            "com.musclewiki.macro.hx2",
            "com.musclewiki.macro.clone1",
        )
    }

    @Test
    fun `keep the original length of the Viber package name`() {
        assertCloneNames(viberCloneAppPatch, "com.viber.vohx", "com.viber.vhx2", "com.viber.voi1")
    }

    @Test
    fun `accept every offered name and build the clone from it`() {
        listOf(false, true).forEach { fitOriginalLength ->
            lateinit var clone: CloneOptions
            val patch = patch(name = "Clone app") { clone = cloneOptions(AppCompatibilities.VIBER, fitOriginalLength) }

            patch.options[OPTION].values!!.values.forEach { name ->
                patch.options[OPTION] = name as String

                assertEquals(name, clone.clonePackageName)
                assertEquals("$name.provider.file", clone.cloneName("com.viber.voip.provider.file"))
            }
        }
    }

    @Test
    fun `refuse a name longer than the original when the length is fixed`() {
        val patch = patch(name = "Clone app") { cloneOptions(AppCompatibilities.VIBER, fitOriginalLength = true) }

        assertFailsWith<OptionException> { patch.options[OPTION] = "com.viber.voip.hx" }
    }
}
