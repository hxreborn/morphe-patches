/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.pepper.layout

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pepper.settings.markPatchApplied
import app.morphe.patches.shared.misc.pepper.settings.patchesSettingsPatch
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val hideDealSuggestionsPatch: Patch = patch(
    name = "Hide deal suggestions",
    description = "Removes the You may also like section from deal pages.",
) {
    compatibleWith(*AppCompatibilities.PEPPER_APPS)
    dependsOn(patchesSettingsPatch)

    execute {
        DealSuggestionsSectionFingerprint.match().apply {
            val gateIndex = instructionMatches.first().index
            val gateRegister = method.getInstruction<OneRegisterInstruction>(gateIndex).registerA
            method.addInstruction(gateIndex + 1, "const/4 v$gateRegister, 0x0")
        }
        markPatchApplied("hideDealSuggestions", hideDealSuggestionsPatch)
    }
}
