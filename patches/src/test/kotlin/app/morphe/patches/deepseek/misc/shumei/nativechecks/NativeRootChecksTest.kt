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

private const val PROC_MOUNTS = "/proc/mounts"
private const val LIST_KEY = 0xbf
private val SU_DIRECTORY_PATHS = (1..SU_DIRECTORY_ENTRIES).map { "entry$it" }

private fun everyFamily(): ByteArray {
    val list = (listOf(RISK_LIST_ANCHOR + "],\"type\":\"file\",\"key\":\"maps2\",\"option\":\"regex\"}") +
        (ROOT_MARKER_ENTRIES.map { "/data/$it" to it } + SU_DIRECTORY_PATHS.map { "$SU_DIRECTORY_PATH$it" to it })
            .map { (path, key) -> "{\"path\":\"file://$path\",\"type\":\"file\",\"key\":\"$key\",\"option\":\"exists\"}" })
        .joinToString(",", postfix = "]")
    return libraryOf(
        suFileCheckFunction(),
        encrypted(PROC_MOUNTS, 0x9d),
        encrypted(PROC_MOUNTS, 0xb1),
        encrypted("ro.debuggable", 0x3e),
        encrypted("ro.debuggable", 0x24),
        encrypted("ro.secure", 0x19),
        encrypted("service.adb.root", 0x74),
        encrypted("init.svc.su_kpbs_daemon", 0x18),
        encrypted(list, LIST_KEY),
    )
}

internal class NativeRootChecksTest {
    @Test
    fun `applies every family`() {
        val image = everyFamily()

        val patched = image.withNativeRootChecksDisabled()

        assertContentEquals(image.withSuFileCheckReturningZero().withMountsReadFromEmptyFile()
            .withRootPropertiesRenamed().withRootMarkerPathsUnresolvable(), patched)
        assertEquals(true, changedOffsets(image, patched).isNotEmpty())
    }

    @Test
    fun `touches each byte range once whatever the order`() {
        val image = everyFamily()
        val forward = image.withSuFileCheckReturningZero().withMountsReadFromEmptyFile()
            .withRootPropertiesRenamed().withRootMarkerPathsUnresolvable()
        val reverse = image.withRootMarkerPathsUnresolvable().withRootPropertiesRenamed()
            .withMountsReadFromEmptyFile().withSuFileCheckReturningZero()

        assertContentEquals(forward, reverse)
    }

    @Test
    fun `changes only the bytes the families own`() {
        val image = everyFamily()

        val changed = changedOffsets(image, image.withNativeRootChecksDisabled())

        val perFamily = listOf(
            image.withSuFileCheckReturningZero(),
            image.withMountsReadFromEmptyFile(),
            image.withRootPropertiesRenamed(),
            image.withRootMarkerPathsUnresolvable(),
        ).flatMap { changedOffsets(image, it) }
        assertEquals(perFamily.sorted(), changed)
        assertEquals(perFamily.size, perFamily.toSet().size)
    }

    @Test
    fun `leaves the input untouched`() {
        val image = everyFamily()
        val original = image.copyOf()

        image.withNativeRootChecksDisabled()

        assertContentEquals(original, image)
    }

    @Test
    fun `fails instead of returning a partial result when one family has no target`() {
        val withoutMounts = libraryOf(suFileCheckFunction())

        assertFailsWith<PatchException> { withoutMounts.withNativeRootChecksDisabled() }
    }

    @Test
    fun `fails on a library that was already patched`() {
        val once = everyFamily().withNativeRootChecksDisabled()

        assertFailsWith<PatchException> { once.withNativeRootChecksDisabled() }
    }
}
