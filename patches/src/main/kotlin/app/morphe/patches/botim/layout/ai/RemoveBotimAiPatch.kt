/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.botim.layout.ai

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.botim.misc.settings.BOTIM_PATCH_SETTINGS_CLASS
import app.morphe.patches.botim.misc.settings.markPatchApplied
import app.morphe.patches.botim.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val removeBotimAiPatch: Patch = patch(
    name = "Remove botim AI",
    description = "Removes Chat with botim AI from New chat and New call.",
) {
    dependsOn(patchesSettingsPatch)
    compatibleWith(AppCompatibilities.BOTIM)

    execute {
        markPatchApplied("removeBotimAi", removeBotimAiPatch)

        BotimAiNavigationItemFingerprint.method.apply {
            addInstructions(
                0,
                """
                    invoke-static { }, $BOTIM_PATCH_SETTINGS_CLASS->isBotimAiRemoved()Z
                    move-result v0
                    if-eqz v0, :original
                    const/4 v0, 0x0
                    return-object v0
                """,
                ExternalLabel("original", getInstruction(0)),
            )
        }
    }
}
