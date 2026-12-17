/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.viber.layout.polish

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.viber.misc.fix.signature.spoofSignaturePatch
import app.morphe.patches.viber.shared.markPatchApplied
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val hidePolishMessagePatch: Patch = patch(
    name = "Hide Polish message",
    description = "Hides the AI Polish message button above the message input.",
    default = false,
) {
    compatibleWith(AppCompatibilities.VIBER)
    dependsOn(spoofSignaturePatch)

    execute {
        markPatchApplied("hidePolishMessage", hidePolishMessagePatch)
        PolishMessagesFlagFingerprint.match().apply {
            val flagValue = instructionMatches.last()
            val register = method.getInstruction<OneRegisterInstruction>(flagValue.index).registerA
            method.addInstruction(
                flagValue.index + 1,
                "sget-object v$register, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;",
            )
        }
    }
}
