/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.viber.layout.dating

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.viber.misc.fix.signature.spoofSignaturePatch
import app.morphe.patches.viber.misc.settings.patchesSettingsPatch
import app.morphe.patches.viber.shared.VIBER_SETTINGS_CLASS
import app.morphe.patches.viber.shared.addFilterCall
import app.morphe.patches.viber.shared.addFilterCallAfter
import app.morphe.patches.viber.shared.markPatchApplied
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

private const val SHOW_DATING = "$VIBER_SETTINGS_CLASS->showViberDating(Z)Z"

@Suppress("unused")
val hideViberDatingPatch: Patch = patch(
    name = "Hide Viber Dating",
    description = "Hides the Viber Dating entry in Settings and the Start dating banner in Chats, " +
        "and sets the top bar dating icon to Hide by default.",
) {
    compatibleWith(AppCompatibilities.VIBER)
    dependsOn(spoofSignaturePatch, patchesSettingsPatch)

    execute {
        markPatchApplied("hideViberDating", hideViberDatingPatch)
        DatingSettingsRowFingerprint.match().apply {
            val (optOutEnabled) = instructionMatches
            method.addFilterCallAfter(optOutEnabled.index, SHOW_DATING)
        }
        DatingTopBarIconPreferenceFingerprint.match().apply {
            val (_, preferenceInit) = instructionMatches
            val call = preferenceInit.getInstruction<FiveRegisterInstruction>()
            method.removeInstruction(preferenceInit.index)
            method.addInstructions(
                preferenceInit.index,
                """
                    invoke-static { v${call.registerE} }, $SHOW_DATING
                    move-result t0
                    ${call.opcode.name} { v${call.registerC}, v${call.registerD}, t0 }, ${descriptor(preferenceInit.methodReference)}
                """,
            )
        }
        DatingChatsBannerVisibilityFingerprint.method.addFilterCall(0, "p1", SHOW_DATING)
    }
}
