/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.overpeak.misc.skills

import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.il2cpp.editIl2Cpp
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.requireArm64StandardInstall

@Suppress("unused")
val maxSkillsPatch = patch(
    name = "Max skills",
    description = "Unlocks every skill at its highest level.",
) {
    compatibleWith(AppCompatibilities.OVERPEAK)
    availability(requireArm64StandardInstall)
    dependsOn(removePairipProtectionPatch)

    execute {
        editIl2Cpp {
            val skill = topLevelType("SkillData")
            val currentLevel = methodOffset(skill, "get_CurrentLevel")
            writeInstructions(currentLevel, branch(currentLevel, methodOffset(skill, "get_LevelCount")))
        }
    }
}
