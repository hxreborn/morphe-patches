/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.chat

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patches.deepseek.misc.settings.patchesSettingsPatch
import app.morphe.patches.deepseek.shared.markPatchApplied
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.deepseekChatExtensionPatch
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val ATTACHMENT_SUGGESTIONS_CLASS = "Lapp/hxreborn/extension/deepseek/chat/AttachmentPromptSuggestions;"

@Suppress("unused")
val removeAttachmentPromptSuggestionsPatch: Patch = patch(
    name = "Remove attachment prompt suggestions",
    description = "Removes the suggested prompts above the message box after you attach an image or file.",
    default = false,
) {
    compatibleWith(*AppCompatibilities.DEEPSEEK_APPS)
    dependsOn(deepseekChatExtensionPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("removeAttachmentPromptSuggestions", removeAttachmentPromptSuggestionsPatch)
        val method = PromptTemplateSectionFingerprint.method
        val (hiddenFlag, stateRead) = PromptTemplateSectionFingerprint.instructionMatches.takeLast(2)
        val flagRegister = (hiddenFlag.instruction as OneRegisterInstruction).registerA
        if (flagRegister > 15) {
            throw PatchException("The prompt suggestion visibility flag moved above register v15")
        }

        method.addInstructionsAtControlFlowLabel(
            stateRead.index,
            """
                invoke-static { v$flagRegister }, $ATTACHMENT_SUGGESTIONS_CLASS->showAttachmentPromptSuggestions(Z)Z
                move-result v$flagRegister
            """,
        )
    }
}
