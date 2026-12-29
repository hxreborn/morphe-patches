/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonpass.autofill

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.protonpass.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.proton.PASS_SETTINGS_CLASS
import app.morphe.patches.shared.misc.proton.markFeaturePatched
import app.morphe.patches.shared.misc.proton.markPatchMetadata
import app.morphe.patches.shared.misc.smali.argumentRegister
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val SAVE_EXCLUSIONS_CLASS = "Lapp/hxreborn/extension/protonpass/autofill/SaveExclusions;"

@Suppress("unused")
val neverSaveInChosenAppsPatch: Patch = patch(
    name = "Never save in chosen apps",
    description = "Stops asking to save logins in the apps you choose in the patches menu. " +
        "Filling in saved logins keeps working. Browsers can't be chosen.",
) {
    compatibleWith(AppCompatibilities.PROTON_PASS, AppCompatibilities.PROTON_PASS_FDROID)
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchMetadata("neverSaveInChosenApps", neverSaveInChosenAppsPatch, settingsClass = PASS_SETTINGS_CLASS)
        markFeaturePatched(SAVE_EXCLUSIONS_CLASS)

        val match = SaveExcludedPackagesFingerprint.match()
        val (_, containsCall, containsResult) = match.instructionMatches
        val packageName = containsCall.getInstruction<Instruction>().argumentRegister(1)
        val isExcluded = containsResult.getInstruction<OneRegisterInstruction>().registerA
        match.method.addInstructions(
            containsResult.index + 1,
            """
                invoke-static { v$isExcluded, v$packageName }, $SAVE_EXCLUSIONS_CLASS->isExcluded(ZLjava/lang/String;)Z
                move-result v$isExcluded
            """,
        )
    }
}
