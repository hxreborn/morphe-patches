/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.chat.longpaste

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patches.deepseek.misc.settings.patchesSettingsPatch
import app.morphe.patches.deepseek.shared.ModelConfigDecoderFingerprint
import app.morphe.patches.deepseek.shared.markPatchApplied
import app.morphe.patches.deepseek.shared.modelConfigParameter
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.deepseekPasteExtensionPatch
import app.morphe.patches.shared.misc.smali.parameterPosition
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction

private const val PASTED_TEXT_ATTACHMENT_CLASS = "Lapp/hxreborn/extension/deepseek/paste/PastedTextAttachment;"

@Suppress("unused")
val attachLongPastedTextPatch: Patch = patch(
    name = "Attach long pasted text as a file",
    description = "Attaches text pasted into the message box as a TXT file chip when it is 10,000 characters or " +
        "more and within the model input limit.",
    default = false,
) {
    compatibleWith(*AppCompatibilities.DEEPSEEK_APPS)
    dependsOn(deepseekPasteExtensionPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("attachLongPastedText", attachLongPastedTextPatch)

        val listener = ReceiveContentListenerBodyFingerprint.match()
        val (nullCallbackBranch, nullCallbackReturn, clipRead) = listener.instructionMatches
        val content = (clipRead.instruction as FiveRegisterInstruction).registerC
        val returned = (nullCallbackReturn.instruction as OneRegisterInstruction).registerA
        val lastParameter = listener.method.implementation!!.registerCount - 1
        if (content != returned || content != lastParameter) {
            throw PatchException(
                "Paste listener reads the clip from v$content, returns v$returned and takes the content in v$lastParameter",
            )
        }
        if (nullCallbackBranch.index + 2 != clipRead.index) {
            throw PatchException("Paste listener null-callback return is not followed by the clip read")
        }
        listener.method.addInstructionsAtControlFlowLabel(
            clipRead.index,
            """
                invoke-static { v$content }, $PASTED_TEXT_ATTACHMENT_CLASS->attachLongText(Landroid/view/ContentInfo;)Landroid/view/ContentInfo;
                move-result-object v$content
            """,
        )

        val (constructorCall) = ModelConfigDecoderFingerprint.instructionMatches
        val constructor = constructorCall.getMethodCalled()
        val inputLimitIndex = modelConfigParameter("input_character_limit")
        val inputLimitType = constructor.parameterTypes[inputLimitIndex].toString()
        if (inputLimitType != "Ljava/lang/Integer;") {
            throw PatchException("Model config input limit is $inputLimitType, expected an Integer")
        }
        val arguments = constructorCall.instruction as RegisterRangeInstruction
        val inputLimit = arguments.startRegister + constructor.parameterPosition(inputLimitIndex)
        ModelConfigDecoderFingerprint.method.addInstructions(
            constructorCall.index,
            """
                invoke-static/range { v$inputLimit .. v$inputLimit }, $PASTED_TEXT_ATTACHMENT_CLASS->recordInputLimit(Ljava/lang/Integer;)V
            """,
        )
    }
}
