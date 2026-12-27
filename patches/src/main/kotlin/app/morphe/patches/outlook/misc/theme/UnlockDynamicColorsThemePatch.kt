/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.outlook.misc.theme

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.outlook.misc.fix.signin.fixSignInPatch
import app.morphe.patches.outlook.misc.settings.markPatchApplied
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.outlookAppliedPatchesExtensionPatch
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val unlockDynamicColorsThemePatch: Patch = patch(
    name = "Unlock Dynamic Colors theme",
    description = "Adds Dynamic Colors to Outlook's theme picker, with colors that follow the system wallpaper. " +
        "Requires Android 14 or later.",
) {
    compatibleWith(AppCompatibilities.OUTLOOK)

    dependsOn(outlookAppliedPatchesExtensionPatch, fixSignInPatch)

    execute {
        markPatchApplied("unlockDynamicColorsTheme", unlockDynamicColorsThemePatch)

        val materialYouSupported = MaterialYouSupportedFingerprint.match()
        val (_, _, featureResult) = materialYouSupported.instructionMatches
        val featureRegister = featureResult.getInstruction<OneRegisterInstruction>().registerA
        materialYouSupported.method.replaceInstruction(featureResult.index, "const/4 v$featureRegister, 0x1")
    }
}
