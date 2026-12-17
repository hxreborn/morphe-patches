/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.overpeak.misc.tutorials

import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.arm64.Arm64
import app.morphe.patches.shared.misc.il2cpp.editIl2Cpp
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.requireArm64StandardInstall

@Suppress("unused")
val skipTutorialsPatch = patch(
    name = "Skip tutorials",
    description = "Hides the tutorial pop-ups, such as Movement Tutorial.",
) {
    compatibleWith(AppCompatibilities.OVERPEAK)
    availability(requireArm64StandardInstall)
    dependsOn(removePairipProtectionPatch)

    execute {
        editIl2Cpp {
            writeInstructions(methodOffset(topLevelType("InstructionPanelManager"), "Enqueue", 1), Arm64.RETURN)
        }
    }
}
