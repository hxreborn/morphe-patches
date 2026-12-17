/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.overpeak.misc.ads

import app.morphe.patcher.patch.patch
import app.morphe.patches.overpeak.shared.disableAdBlockerCheckPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.arm64.Arm64
import app.morphe.patches.shared.misc.arm64.MaskedPattern
import app.morphe.patches.shared.misc.il2cpp.editIl2Cpp
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.requireArm64StandardInstall

private val RESOLVE_PENDING_AD = MaskedPattern(
    "resolve the pending ad callback",
    """
        fe 5f bd a9
        f6 57 01 a9
        f4 4f 02 a9
        08 80 41 39
        f5 03 03 2a
        f6 03 02 2a
        f3 03 00 aa
        f4 03 01 2a
        68 00 00 35
        68 06 41 39
        ?? ?? ?? 34
        68 86 41 39
        7f 82 01 39
        ?? ?? ?? 34
        e0 03 1f 2a
        7f 86 01 39
        ?? ?? ?? 97
        68 06 41 39
        ?? ?? ?? 34
        7f 06 01 39
        ?? ?? ?? 97
        e0 03 13 aa
        e1 03 1f aa
        17 8c 45 f8
    """,
)

private const val LOAD_WORKING_FLAG_INDEX = 3
private const val LOAD_PENDING_CALLBACK_INDEX = 23
private const val GRANT_INSTRUCTIONS_BEFORE_BRANCH = 6

@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Removes interstitial and rewarded ads and the ad blocker notice. " +
        "Rewards that need an ad are granted at once.",
) {
    compatibleWith(AppCompatibilities.OVERPEAK)
    availability(requireArm64StandardInstall)
    dependsOn(removePairipProtectionPatch, disableAdBlockerCheckPatch)

    execute {
        editIl2Cpp {
            writeInstructions(methodOffset(topLevelType("AdsManager"), "get_AdsRemoved"), Arm64.moveWideZero(0, 1), Arm64.RETURN)

            val adUnit = topLevelType("UserAdUnit")
            listOf("get_IsReady", "get_IsAvailable").forEach {
                writeInstructions(methodOffset(adUnit, it), Arm64.moveWideZero(0, 1), Arm64.RETURN)
            }
            val show = methodOffset(adUnit, "Show", 2)
            val resolvePendingAd = instanceMethodOffset(adUnit, 3, RESOLVE_PENDING_AD)
            val workingField = Arm64.loadByteOffset(readInstruction(resolvePendingAd, LOAD_WORKING_FLAG_INDEX))
            val pendingCallbackField = Arm64.load64PreIndexOffset(readInstruction(resolvePendingAd, LOAD_PENDING_CALLBACK_INDEX))
            val branchAt = show + GRANT_INSTRUCTIONS_BEFORE_BRANCH * Arm64.INSTRUCTION_BYTES
            writeInstructions(
                show,
                Arm64.store64(2, 0, pendingCallbackField),
                Arm64.moveWideZero(8, 1),
                Arm64.storeByte(8, 0, workingField),
                Arm64.moveWideZero(1, 1),
                Arm64.clearW(2),
                Arm64.clearW(3),
                branch(branchAt, resolvePendingAd),
            )
        }
    }
}
