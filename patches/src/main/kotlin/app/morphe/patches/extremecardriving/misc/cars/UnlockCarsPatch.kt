/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.extremecardriving.misc.cars

import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.arm64.Arm64
import app.morphe.patches.shared.misc.arm64.MaskedPattern
import app.morphe.patches.shared.misc.il2cpp.editIl2Cpp
import app.morphe.patches.shared.misc.requireArm64StandardInstall

private val CHECK_REQUIRED_LEVEL = MaskedPattern(
    "check that the car has a required level",
    """
        1f 04 00 71
        ?? ?? ?? 54
    """,
)

private val MARK_READY_TO_CLAIM = MaskedPattern(
    "mark the car as ready to claim",
    """
        60 ?? ?? f9
        ?? ?? ?? b4
        21 00 80 52
        e2 03 1f 2a
        e3 03 1f aa
    """,
)

private val SAVE_PLAY_INSTALL_CHECK = MaskedPattern(
    "save the Play install check",
    """
        08 00 00 12
        ?? ?? ?? f9
        21 00 80 52
        e2 03 1f aa
        ?? ?? ?? 39
    """,
)

private const val PLAY_INSTALL_RESULT_REGISTER = 8

@Suppress("unused")
val unlockCarsPatch = patch(
    name = "Unlock all cars",
    description = "Makes every car in the garage free to claim at any level. Cars missing from the APK download from the game server.",
) {
    compatibleWith(AppCompatibilities.EXTREME_CAR_DRIVING)
    availability(requireArm64StandardInstall)

    execute {
        editIl2Cpp {
            val checkUnlock = methodOffset(topLevelType("CarInfo"), "CheckUnlockingCondition", 1)
            val checkLevel = patternOffsetInMethod(checkUnlock, CHECK_REQUIRED_LEVEL)
            writeInstructions(checkLevel, branch(checkLevel, patternOffsetInMethod(checkUnlock, MARK_READY_TO_CLAIM)))

            val startDownloads = methodOffset(topLevelType("ManagerBundles"), "Awake")
            writeInstructions(
                patternOffsetInMethod(startDownloads, SAVE_PLAY_INSTALL_CHECK),
                Arm64.moveWideZero(PLAY_INSTALL_RESULT_REGISTER, 1),
            )
        }
    }
}
