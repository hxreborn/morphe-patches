/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.bereal.misc.fof

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.bereal.misc.settings.BEREAL_EXTENSION_PACKAGE
import app.morphe.patches.bereal.misc.settings.instructionMatch
import app.morphe.patches.bereal.misc.settings.markFeaturePatched
import app.morphe.patches.bereal.misc.settings.returnEarlyWhen
import app.morphe.patches.bereal.misc.settings.settingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val EXTENSION_CLASS = "${BEREAL_EXTENSION_PACKAGE}fof/FriendsOfFriendsPrompts;"

@Suppress("unused")
val removeFriendsOfFriendsPromptsPatch: Patch = patch(
    name = "Remove Friends of Friends prompts",
    description = "Removes the \"Share with Friends of Friends\" card and the end-of-feed messages.",
) {
    compatibleWith(AppCompatibilities.BEREAL)
    dependsOn(settingsPatch)

    execute {
        markFeaturePatched(EXTENSION_CLASS, removeFriendsOfFriendsPromptsPatch)

        val footerType = EndOfFeedFooterToStringFingerprint.match().classDef.type
        val footer = endOfFeedFooterVisibilityFingerprint(footerType).match()
        val flagIndex = footer.instructionMatch(Opcode.MOVE_RESULT).index
        val flag = footer.method.getInstruction<OneRegisterInstruction>(flagIndex).registerA
        footer.method.addInstructions(
            flagIndex + 1,
            """
                invoke-static { v$flag }, $EXTENSION_CLASS->showFooter(Z)Z
                move-result v$flag
            """,
        )

        val notActivatedType = NotActivatedToStringFingerprint.match().classDef.type
        activationCardFingerprint(notActivatedType).method
            .returnEarlyWhen("$EXTENSION_CLASS->removed()Z")
    }
}
