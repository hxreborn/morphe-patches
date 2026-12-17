/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.glassify.misc.update

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.glassify.misc.sync.markWidgetSyncAttestedPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val disableUpdatePromptsPatch = patch(
    name = "Disable update prompts",
    description = "Stops the Google Play update dialog, the in-app Update available and Update ready prompts " +
        "and the Widget Updates battery prompt at launch.",
) {
    compatibleWith(AppCompatibilities.GLASSIFY)

    dependsOn(removePairipProtectionPatch, markWidgetSyncAttestedPatch)

    execute {
        AppUpdateInfoListenerFingerprint.method.returnEarly(null)

        LaunchBatteryCheckFingerprint.let {
            val resultIndex = it.instructionMatches.last().index
            val register = it.method.getInstruction<OneRegisterInstruction>(resultIndex).registerA
            it.method.replaceInstruction(resultIndex, "const/4 v$register, 0x1")
        }
    }
}
