/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.pepper.icons

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pepper.field
import app.morphe.patches.shared.misc.pepper.settings.markPatchApplied
import app.morphe.patches.shared.misc.pepper.settings.patchesSettingsPatch
import app.morphe.patches.shared.misc.smali.descriptor
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val TIER_LOAD_COUNT = 4

@Suppress("unused")
val unlockTierIconsPatch: Patch = patch(
    name = "Unlock tier icons",
    description = "Unlocks membership tier icons in the app icon picker.",
) {
    compatibleWith(*AppCompatibilities.PEPPER_APPS)
    dependsOn(patchesSettingsPatch)

    execute {
        val match = CustomIconModelsFingerprint.match()
        val tierLoads = match.instructionMatches.filter {
            it.instruction.opcode == Opcode.SGET_OBJECT && it.instruction.field.definingClass != MANIFEST_ALIAS_TYPE
        }
        if (tierLoads.size != TIER_LOAD_COUNT) {
            throw PatchException("Expected $TIER_LOAD_COUNT icon tier loads, found ${tierLoads.size}")
        }
        val (defaultLoad, tierOneLoad, tierTwoLoad, tierThreeLoad) = tierLoads
        val defaultTier = defaultLoad.instruction.field
        if (defaultTier.definingClass != defaultTier.type) {
            throw PatchException("Default icon tier ${descriptor(defaultTier)} is not a constant of its own type")
        }
        listOf(tierOneLoad, tierTwoLoad, tierThreeLoad).forEach { load ->
            val tier = load.instruction.field
            if (tier.type != defaultTier.type || tier.name == defaultTier.name) {
                throw PatchException(
                    "Locked icon tier ${descriptor(tier)} is not a different constant of ${defaultTier.type}",
                )
            }
            val register = (load.instruction as OneRegisterInstruction).registerA
            match.method.replaceInstruction(load.index, "sget-object v$register, ${descriptor(defaultTier)}")
        }
        markPatchApplied("unlockTierIcons", unlockTierIconsPatch)
    }
}
