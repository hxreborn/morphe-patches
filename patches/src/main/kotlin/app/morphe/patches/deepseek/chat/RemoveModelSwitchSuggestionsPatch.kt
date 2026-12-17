/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.chat

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.deepseek.misc.settings.patchesSettingsPatch
import app.morphe.patches.deepseek.shared.markPatchApplied
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.deepseekChatExtensionPatch

private const val MODEL_SWITCH_SUGGESTIONS_CLASS = "Lapp/hxreborn/extension/deepseek/chat/ModelSwitchSuggestions;"

@Suppress("unused")
val removeModelSwitchSuggestionsPatch: Patch = patch(
    name = "Remove model switch suggestions",
    description = "Removes banners that suggest switching to another model.",
) {
    compatibleWith(*AppCompatibilities.DEEPSEEK_APPS)
    dependsOn(deepseekChatExtensionPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("removeModelSwitchSuggestions", removeModelSwitchSuggestionsPatch)
        ModelSwitchSuggestionTipFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p0 }, $MODEL_SWITCH_SUGGESTIONS_CLASS->showModelSwitchSuggestions(Z)Z
                move-result p0
            """,
        )
    }
}
