/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.clipstudiopaint.misc.premium

import app.morphe.patcher.patch.patch
import app.morphe.patches.clipstudiopaint.misc.PatchSite
import app.morphe.patches.clipstudiopaint.misc.WORD_SIZE
import app.morphe.patches.clipstudiopaint.misc.rewriteNativeLibrary
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.arm64.Arm64
import app.morphe.patches.shared.misc.requireArm64
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch
import java.nio.ByteBuffer

private const val ZERO_REGISTER = 0x1f

private const val ADRP_X8_REDIRECT_PAGE = 0xf0025468u
private const val ADD_X8_REDIRECT_OFFSET = 0x912fc108u

private const val LICENSED_TIMER_FLAG_STORE_WORDS = 3

private const val MOV_W0_ALL_PRODUCT_PLAN = 0x52800040
private const val RET = 0xd65f03c0u

private val clearDoodleFlagStore: (ByteBuffer, Int) -> Unit = { buffer, start ->
    val store = start + WORD_SIZE
    buffer.putInt(store, buffer.getInt(store) or ZERO_REGISTER)
}

private val clearDrawingTimeLimitFlagStore: (ByteBuffer, Int) -> Unit = clearDoodleFlagStore

private val redirectDoodleFlagStore: (ByteBuffer, Int) -> Unit = { buffer, start ->
    buffer.putInt(start + WORD_SIZE, ADRP_X8_REDIRECT_PAGE.toInt())
    buffer.putInt(start + 2 * WORD_SIZE, ADD_X8_REDIRECT_OFFSET.toInt())
}

private fun retargetFinalBranch(pattern: IntArray, retarget: (Int) -> Int) = PatchSite(pattern) { buffer, start ->
    val branch = start + (pattern.size - 1) * WORD_SIZE
    buffer.putInt(branch, retarget(buffer.getInt(branch)))
}

private fun skipDoodleFlagWrite(pattern: IntArray) =
    retargetFinalBranch(pattern) { Arm64.branch(Arm64.conditionalBranchOffsetWords(it)) }

private fun branchIntoLicensedTimerFlagStore(pattern: IntArray) =
    retargetFinalBranch(pattern) { Arm64.branch(Arm64.branchOffsetWords(it) - LICENSED_TIMER_FLAG_STORE_WORDS) }

private val returnAllProductPlan: (ByteBuffer, Int) -> Unit = { buffer, start ->
    buffer.putInt(start, MOV_W0_ALL_PRODUCT_PLAN)
    buffer.putInt(start + WORD_SIZE, RET.toInt())
}

private val allProductPlanSite = PatchSite(
    intArrayOf(
        0xd102c3ffu.toInt(),
        0xa9067bfdu.toInt(),
        0xf9003bf9u.toInt(),
        0xa9085ff8u.toInt(),
        0xa90957f6u.toInt(),
        0xa90a4ff4u.toInt(),
        0x910183fdu.toInt(),
        0xd53bd054u.toInt(),
        0xf9401688u.toInt(),
        0xf81f83a8u.toInt(),
    ),
    returnAllProductPlan,
)

private val patchSites514 = listOf(
    PatchSite(intArrayOf(0x90039108u.toInt(), 0xb90b0913u.toInt(), 0x14000005), clearDoodleFlagStore),
    PatchSite(intArrayOf(0xf00390e8u.toInt(), 0xb90b0913u.toInt(), 0xb9069533u.toInt()), clearDoodleFlagStore),
    PatchSite(intArrayOf(0x52800029, 0xb90b0909u.toInt(), 0xf00376c0u.toInt()), clearDoodleFlagStore),
    PatchSite(intArrayOf(0xb00380abu.toInt(), 0xb90b0968u.toInt(), 0x7100055f), clearDoodleFlagStore),
    PatchSite(intArrayOf(0xb00380a9u.toInt(), 0xb90b0935u.toInt(), 0x350001c8), clearDoodleFlagStore),
    PatchSite(
        intArrayOf(0x54000081, 0x90025528u.toInt(), 0x912c2108u.toInt(), 0x14000018),
        redirectDoodleFlagStore,
    ),
    PatchSite(intArrayOf(0x52800c00, 0xb90be302u.toInt(), 0xa90423eau.toInt()), clearDrawingTimeLimitFlagStore),
    PatchSite(intArrayOf(0x5280002a, 0xb90be12au.toInt(), 0x34000288), clearDrawingTimeLimitFlagStore),
    allProductPlanSite,
)

private fun premiumGateSites(
    loadDoodleFlag: UInt,
    firstLicensedTimerCall: UInt,
    secondLicensedTimerCall: UInt,
    firstTimeLimitFlagStore: UInt,
    secondTimeLimitFlagStore: UInt,
) = listOf(
    skipDoodleFlagWrite(
        intArrayOf(
            loadDoodleFlag.toInt(),
            0x2a000149,
            0x7100013f,
            0x1a9f07e9,
            0x7100001f,
            0x7a401944,
            0x54000621,
        ),
    ),
    branchIntoLicensedTimerFlagStore(
        intArrayOf(0x7100081f, 0x54000081, 0x52800020, firstLicensedTimerCall.toInt(), 0x1400001b),
    ),
    branchIntoLicensedTimerFlagStore(intArrayOf(0x350000d4, 0x52800020, secondLicensedTimerCall.toInt(), 0x14000006)),
    PatchSite(
        intArrayOf(0x52800c00, firstTimeLimitFlagStore.toInt(), 0xa903a3eau.toInt()),
        clearDrawingTimeLimitFlagStore,
    ),
    PatchSite(intArrayOf(0x5280002a, secondTimeLimitFlagStore.toInt(), 0x34000288), clearDrawingTimeLimitFlagStore),
    allProductPlanSite,
)

private val patchSites520 = premiumGateSites(
    loadDoodleFlag = 0xb944a10au,
    firstLicensedTimerCall = 0x94afab95u,
    secondLicensedTimerCall = 0x94afab80u,
    firstTimeLimitFlagStore = 0xb9030b02u,
    secondTimeLimitFlagStore = 0xb903092au,
)

private val patchSites521 = premiumGateSites(
    loadDoodleFlag = 0xb944e10au,
    firstLicensedTimerCall = 0x94afa91au,
    secondLicensedTimerCall = 0x94afa905u,
    firstTimeLimitFlagStore = 0xb9034b02u,
    secondTimeLimitFlagStore = 0xb903492au,
)

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Removes the monthly drawing time limit. " +
        "Unlocks saving and exporting in doodle mode and full-length timelapse export with an optional logo.",
) {
    dependsOn(spoofCertificateHeaderPatch)
    compatibleWith(AppCompatibilities.CLIP_STUDIO_PAINT)
    availability(requireArm64)

    execute {
        rewriteNativeLibrary(patchSites521, patchSites520, patchSites514)
    }
}
