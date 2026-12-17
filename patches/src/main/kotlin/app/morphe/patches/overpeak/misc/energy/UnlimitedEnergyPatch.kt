/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.overpeak.misc.energy

import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.arm64.Arm64
import app.morphe.patches.shared.misc.il2cpp.editIl2Cpp
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.requireArm64StandardInstall

@Suppress("unused")
val unlimitedEnergyPatch = patch(
    name = "Unlimited energy",
    description = "Flight and every ability use no energy.",
) {
    compatibleWith(AppCompatibilities.OVERPEAK)
    availability(requireArm64StandardInstall)
    dependsOn(removePairipProtectionPatch)

    execute {
        editIl2Cpp {
            writeInstructions(
                methodOffset(topLevelType("VariablePass"), "get_UNLIMITED_ENERGY"),
                Arm64.moveWideZero(0, 1),
                Arm64.RETURN,
            )
        }
    }
}
