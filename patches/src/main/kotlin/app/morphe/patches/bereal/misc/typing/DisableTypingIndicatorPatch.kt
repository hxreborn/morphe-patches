/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.bereal.misc.typing

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.bereal.misc.settings.BEREAL_EXTENSION_PACKAGE
import app.morphe.patches.bereal.misc.settings.instructionMatch
import app.morphe.patches.bereal.misc.settings.markFeaturePatched
import app.morphe.patches.bereal.misc.settings.settingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val EXTENSION_CLASS = "${BEREAL_EXTENSION_PACKAGE}typing/TypingIndicator;"

@Suppress("unused")
val disableTypingIndicatorPatch: Patch = patch(
    name = "Disable typing indicator",
    description = "Stops showing friends that you're typing in a chat. You still see when they type.",
) {
    compatibleWith(AppCompatibilities.BEREAL)
    dependsOn(settingsPatch)

    execute {
        markFeaturePatched(EXTENSION_CLASS, disableTypingIndicatorPatch)

        val match = SendTypingStateFingerprint.match()
        val moveResult = match.instructionMatch(Opcode.MOVE_RESULT).index
        val register = match.method.getInstruction<OneRegisterInstruction>(moveResult).registerA
        match.method.addInstructions(
            moveResult + 1,
            """
                invoke-static { v$register }, $EXTENSION_CLASS->shouldSend(Z)Z
                move-result v$register
            """,
        )
    }
}
