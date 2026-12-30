/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.audible.startup

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val LIBRARY_SWITCH_INDEX = 1

@Suppress("unused")
val openLibraryOnLaunchPatch = patch(
    name = "Open Library on launch",
    description = "Opens the Library tab instead of Home on launch. Applies only while signed in.",
) {
    compatibleWith(AppCompatibilities.AUDIBLE)

    execute {
        val match = NextActivityRouterFingerprint.match()
        val (lowercaseAction, _, libraryAction, destinationSwitch) = match.instructionMatches

        // Lowercased copy is Conflict at the merge
        val actionRegister = lowercaseAction.getInstruction<FiveRegisterInstruction>().registerC
        val scratchRegister = libraryAction.getInstruction<OneRegisterInstruction>().registerA
        val destinationRegister = destinationSwitch.getInstruction<OneRegisterInstruction>().registerA

        match.method.addInstructionsWithLabels(
            destinationSwitch.index + 1,
            """
                const-string v$scratchRegister, "android.intent.action.MAIN"
                invoke-virtual { v$actionRegister, v$scratchRegister }, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v$scratchRegister
                if-eqz v$scratchRegister, :keep_default_destination
                const/4 v$destinationRegister, $LIBRARY_SWITCH_INDEX
                goto :open_destination
                :keep_default_destination
                nop
            """,
            ExternalLabel("open_destination", match.method.getInstruction(destinationSwitch.index)),
        )
    }
}
