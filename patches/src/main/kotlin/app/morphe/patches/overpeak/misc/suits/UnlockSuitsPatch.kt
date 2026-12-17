/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.overpeak.misc.suits

import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.arm64.Arm64
import app.morphe.patches.shared.misc.il2cpp.editIl2Cpp
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.requireArm64StandardInstall

@Suppress("unused")
val unlockSuitsPatch = patch(
    name = "Unlock suits",
    description = "Unlocks every suit without spending credits.",
) {
    compatibleWith(AppCompatibilities.OVERPEAK)
    availability(requireArm64StandardInstall)
    dependsOn(removePairipProtectionPatch)

    execute {
        editIl2Cpp {
            writeInstructions(methodOffset(topLevelType("SuitData"), "get_isUnlocked"), Arm64.moveWideZero(0, 1), Arm64.RETURN)
        }
    }
}
