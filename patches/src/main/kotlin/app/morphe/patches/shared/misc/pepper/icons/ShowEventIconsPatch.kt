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
import app.morphe.patches.shared.misc.pepper.settings.markPatchApplied
import app.morphe.patches.shared.misc.pepper.settings.patchesSettingsPatch
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction

@Suppress("unused")
val showEventIconsPatch: Patch = patch(
    name = "Show event icons",
    description = "Shows event icons in the app icon picker.",
) {
    compatibleWith(*AppCompatibilities.PEPPER_APPS)
    dependsOn(patchesSettingsPatch)

    execute {
        val match = EventIconVisibilityFingerprint.match()
        val (_, eventFlag, _, iconConstructor) = match.instructionMatches
        val flagRegister = (eventFlag.instruction as OneRegisterInstruction).registerA
        val constructorCall = iconConstructor.instruction as RegisterRangeInstruction
        val lastArgumentRegister = constructorCall.startRegister + constructorCall.registerCount - 1
        if (lastArgumentRegister != flagRegister) {
            throw PatchException(
                "Event icon flag in v$flagRegister is not the last constructor argument, " +
                    "which is in v$lastArgumentRegister",
            )
        }
        match.method.replaceInstruction(eventFlag.index, "const/16 v$flagRegister, 0x0")
        markPatchApplied("showEventIcons", showEventIconsPatch)
    }
}
