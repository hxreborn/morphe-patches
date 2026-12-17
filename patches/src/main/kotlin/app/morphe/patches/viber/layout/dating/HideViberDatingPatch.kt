/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.viber.layout.dating

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.viber.misc.fix.signature.spoofSignaturePatch
import app.morphe.patches.viber.shared.markPatchApplied
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val hideViberDatingPatch: Patch = patch(
    name = "Hide Viber Dating",
    description = "Hides the Viber Dating entry in Settings and the Start dating banner in Chats, " +
        "and sets the top bar dating icon to Hide by default.",
    default = false,
) {
    compatibleWith(AppCompatibilities.VIBER)
    dependsOn(spoofSignaturePatch)

    execute {
        markPatchApplied("hideViberDating", hideViberDatingPatch)
        DatingSettingsRowFingerprint.match().apply {
            val (optOutEnabled) = instructionMatches
            val register = optOutEnabled.getInstruction<OneRegisterInstruction>().registerA
            method.addInstruction(optOutEnabled.index + 1, "const/4 v$register, 0x0")
        }
        DatingTopBarIconPreferenceFingerprint.match().apply {
            val (_, preferenceInit) = instructionMatches
            val call = preferenceInit.getInstruction<FiveRegisterInstruction>()
            method.removeInstruction(preferenceInit.index)
            method.addInstructions(
                preferenceInit.index,
                """
                    const/4 t0, 0x0
                    ${call.opcode.name} { v${call.registerC}, v${call.registerD}, t0 }, ${descriptor(preferenceInit.methodReference)}
                """,
            )
        }
        DatingChatsBannerVisibilityFingerprint.method.addInstruction(0, "const/4 p1, 0x0")
    }
}
