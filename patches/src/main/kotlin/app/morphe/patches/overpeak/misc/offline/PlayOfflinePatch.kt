/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.overpeak.misc.offline

import app.morphe.patcher.patch.patch
import app.morphe.patches.overpeak.shared.disableAdBlockerCheckPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.arm64.Arm64
import app.morphe.patches.shared.misc.arm64.MaskedPattern
import app.morphe.patches.shared.misc.il2cpp.editIl2Cpp
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.requireArm64StandardInstall

private val STORE_CHECK_RESULT = MaskedPattern(
    "store the internet check result",
    """
        81 00 00 36
        28 00 80 52
        08 ?? 00 39
        c0 03 5f d6
    """,
)

private val READ_NETWORK_REACHABILITY = MaskedPattern(
    "read the network reachability",
    """
        e0 03 1f aa
        ?? ?? ?? 94
        ?? ?? ?? 34
    """,
)

private const val NO_NETWORK_BRANCH_INDEX = 2

@Suppress("unused")
val playOfflinePatch = patch(
    name = "Play offline",
    description = "Starts and plays the game without an internet connection.",
) {
    compatibleWith(AppCompatibilities.OVERPEAK)
    availability(requireArm64StandardInstall)
    dependsOn(removePairipProtectionPatch, disableAdBlockerCheckPatch)

    execute {
        editIl2Cpp {
            val internetChecker = topLevelType("InternetChecker")
            writeInstructions(instanceMethodOffset(internetChecker, 1, STORE_CHECK_RESULT), Arm64.NOP)

            val checkStep = methodOffset(nestedTypeWithField(internetChecker, "forceCheck"), "MoveNext")
            val readReachability = patternOffsetInMethod(checkStep, READ_NETWORK_REACHABILITY)
            writeInstructions(readReachability + NO_NETWORK_BRANCH_INDEX * Arm64.INSTRUCTION_BYTES, Arm64.NOP)

            val internetWait = nestedTypeWithField(topLevelType("SplashScreenManager"), "internet")
            writeInstructions(instanceMethodOffset(internetWait, 0), Arm64.moveWideZero(0, 1), Arm64.RETURN)
        }
    }
}
