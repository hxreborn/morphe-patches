/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.botim.misc.signin

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.botim.misc.settings.markPatchApplied
import app.morphe.patches.botim.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

@Suppress("unused")
val fixSignInPatch: Patch = patch(
    name = "Fix sign-in",
    description = "Fixes sending the verification code when signing in with a phone number.",
) {
    compatibleWith(AppCompatibilities.BOTIM)

    dependsOn(spoofSignaturePatch, patchesSettingsPatch)

    execute {
        markPatchApplied("fixSignIn", fixSignInPatch)

        val warmUp = IntegrityWarmUpFingerprint.match()
        val boxIndex = warmUp.instructionMatches.single().index
        val register = warmUp.method.getInstruction<FiveRegisterInstruction>(boxIndex).registerC

        warmUp.method.replaceInstruction(boxIndex, "const/4 v$register, 0x0")
        warmUp.method.addInstruction(
            boxIndex + 1,
            "invoke-static { v$register }, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;",
        )
    }
}
