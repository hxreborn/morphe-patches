/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.chat

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patches.deepseek.misc.settings.patchesSettingsPatch
import app.morphe.patches.deepseek.shared.markPatchApplied
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.deepseekChatExtensionPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val ATTACHMENT_SUGGESTIONS_CLASS = "Lapp/hxreborn/extension/deepseek/chat/AttachmentPromptSuggestions;"

private const val LABEL_DISTANCE_TO_REMEMBER_STRING = 3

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
        val match = PromptTemplateSectionFingerprint.match()
        val (_, rememberState) = match.instructionMatches
        val labelIndex = rememberState.index - LABEL_DISTANCE_TO_REMEMBER_STRING
        val method = match.method

        val visibleFlag = method.getInstruction(labelIndex - 1)
        if (visibleFlag.opcode != Opcode.CONST_4 || (visibleFlag as NarrowLiteralInstruction).narrowLiteral != 0) {
            throw PatchException("The prompt suggestion visibility flag is no longer a const/4 zero before the join")
        }
        val visibilityCheck = method.getInstruction(labelIndex)
        val checkTarget = (visibilityCheck as? ReferenceInstruction)?.reference as? MethodReference
        if (visibilityCheck.opcode != Opcode.INVOKE_STATIC ||
            checkTarget == null ||
            checkTarget.parameterTypes.isNotEmpty() ||
            checkTarget.returnType != "Z"
        ) {
            throw PatchException("The prompt suggestion join no longer starts with the composer tracing check")
        }
        val flagRegister = (visibleFlag as OneRegisterInstruction).registerA
        if (flagRegister > 15) {
            throw PatchException("The prompt suggestion visibility flag moved above register v15")
        }

        method.addInstructionsAtControlFlowLabel(
            labelIndex,
            """
                invoke-static { v$flagRegister }, $ATTACHMENT_SUGGESTIONS_CLASS->showAttachmentPromptSuggestions(Z)Z
                move-result v$flagRegister
            """,
        )
    }
}
