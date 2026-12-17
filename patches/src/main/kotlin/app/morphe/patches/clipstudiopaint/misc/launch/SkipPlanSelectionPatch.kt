/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.clipstudiopaint.misc.launch

import app.morphe.patcher.patch.patch
import app.morphe.patches.clipstudiopaint.misc.PatchSite
import app.morphe.patches.clipstudiopaint.misc.WORD_SIZE
import app.morphe.patches.clipstudiopaint.misc.rewriteNativeLibrary
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.requireArm64
import java.nio.ByteBuffer

private const val LDR_X9_LAUNCH_SETTINGS = 0xf9401d29u
private const val MOV_W10_DOODLE_MODE_CHOICE = 0x5280004a
private const val STR_W10_LAUNCH_CHOICE = 0xb900212au
private const val B_EXIT_STATE_FACTORY = 0x14000eab
private const val CLEAR_REFERENCE_RELEASED_BY_FINISH_BLOCK = 0xf900efffu
private const val B_POST_FINISH_EVENT = 0x17ffffa9

private val exitStateFactoryEntry = intArrayOf(
    0xd10283ffu.toInt(),
    0xa9047bfdu.toInt(),
    0xf9002bfbu.toInt(),
    0xa90667fau.toInt(),
    0xa9075ff8u.toInt(),
    0xa90857f6u.toInt(),
    0xa9094ff4u.toInt(),
    0x910103fdu.toInt(),
    0xd53bd058u.toInt(),
    0xaa0803f3u.toInt(),
    0xf9401708u.toInt(),
    0xaa0003f5u.toInt(),
)

private val finishBlockTail = intArrayOf(
    0xd2c00108u.toInt(),
    0x781e03bfu.toInt(),
    0x7903e3ffu.toInt(),
    0xa93c7fb8u.toInt(),
    0xa93d23bfu.toInt(),
    0xa91d7ff8u.toInt(),
)

private fun writeDoodleModeChoice(
    appContextPage: UInt,
    loadAppContext: UInt,
    vararg exitWords: Int,
): (ByteBuffer, Int) -> Unit {
    val words = intArrayOf(
        appContextPage.toInt(),
        loadAppContext.toInt(),
        LDR_X9_LAUNCH_SETTINGS.toInt(),
        MOV_W10_DOODLE_MODE_CHOICE,
        STR_W10_LAUNCH_CHOICE.toInt(),
    ) + exitWords
    return { buffer, start -> words.forEachIndexed { index, word -> buffer.putInt(start + index * WORD_SIZE, word) } }
}

private fun planSelectionSites(
    appContextPageFromExit: UInt,
    appContextPageFromFinish: UInt,
    loadAppContext: UInt,
    finishBlockHead: IntArray,
) = listOf(
    PatchSite(
        exitStateFactoryEntry,
        writeDoodleModeChoice(appContextPageFromExit, loadAppContext, B_EXIT_STATE_FACTORY),
    ),
    PatchSite(
        finishBlockHead + finishBlockTail,
        writeDoodleModeChoice(
            appContextPageFromFinish,
            loadAppContext,
            CLEAR_REFERENCE_RELEASED_BY_FINISH_BLOCK.toInt(),
            B_POST_FINISH_EVENT,
        ),
    ),
)

private val patchSites514 = planSelectionSites(
    appContextPageFromExit = 0xb0003529u,
    appContextPageFromFinish = 0xb0003429u,
    loadAppContext = 0xf9400529u,
    finishBlockHead = intArrayOf(0xb0001b38u.toInt(), 0x910c0318u.toInt()),
)

private val patchSites520 = planSelectionSites(
    appContextPageFromExit = 0xf00035e9u,
    appContextPageFromFinish = 0xd00034e9u,
    loadAppContext = 0xf9451d29u,
    finishBlockHead = intArrayOf(0xb0001bb8u.toInt(), 0x91286318u.toInt()),
)

private val patchSites521 = planSelectionSites(
    appContextPageFromExit = 0xf00035e9u,
    appContextPageFromFinish = 0xd00034e9u,
    loadAppContext = 0xf9453d29u,
    finishBlockHead = intArrayOf(0xb0001bb8u.toInt(), 0x912a4318u.toInt()),
)

@Suppress("unused")
val skipPlanSelectionPatch = patch(
    name = "Skip plan selection",
    description = "Opens the app in doodle mode without showing the plan selection screen. " +
        "Log in from the home screen to use a plan.",
) {
    compatibleWith(AppCompatibilities.CLIP_STUDIO_PAINT)
    availability(requireArm64)

    execute {
        rewriteNativeLibrary(patchSites521, patchSites520, patchSites514)
    }
}
