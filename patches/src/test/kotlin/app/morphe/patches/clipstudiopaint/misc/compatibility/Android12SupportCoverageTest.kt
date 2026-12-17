/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.clipstudiopaint.misc.compatibility

import app.morphe.patches.BundlePatches
import app.morphe.patches.shared.compat.AppCompatibilities
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

internal class Android12SupportCoverageTest {
    private val packageName = AppCompatibilities.CLIP_STUDIO_PAINT.packageName

    private val appPatches = BundlePatches.declared.map { it.patch }
        .filter { patch -> patch.name != null && patch.compatibility.orEmpty().any { it.packageName == packageName } }

    private fun targetVersionsOf(patchName: String) = appPatches.single { it.name == patchName }
        .compatibility.orEmpty()
        .filter { it.packageName == packageName }
        .flatMap { it.targets }
        .map { it.version }
        .toSet()

    @Test
    fun `lower android requirement covers every clip studio paint version another patch supports`() {
        val lowerAndroidVersions = targetVersionsOf("Lower Android requirement")
        val otherPatchNames = appPatches.mapNotNull { it.name }.filter { it != "Lower Android requirement" }

        assertTrue(otherPatchNames.isNotEmpty())
        otherPatchNames.forEach { name ->
            assertEquals(targetVersionsOf(name), lowerAndroidVersions, name)
        }
    }

    @Test
    fun `every clip studio paint target is offered to android 12`() {
        AppCompatibilities.CLIP_STUDIO_PAINT.targets.forEach { target ->
            assertEquals(31, target.minSdk, target.version)
        }
    }
}
