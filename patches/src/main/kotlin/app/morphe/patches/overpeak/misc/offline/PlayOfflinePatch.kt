/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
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

            val internetWait = nestedTypeWithField(topLevelType("SplashScreenManager"), "internet")
            writeInstructions(instanceMethodOffset(internetWait, 0), Arm64.moveWideZero(0, 1), Arm64.RETURN)
        }
    }
}
