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
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.getReference
import app.morphe.patches.deepseek.misc.settings.patchesSettingsPatch
import app.morphe.patches.deepseek.shared.markPatchApplied
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.deepseekPasteExtensionPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val PASTED_TEXT_ATTACHMENT_CLASS = "Lapp/hxreborn/extension/deepseek/paste/PastedTextAttachment;"

private const val INPUT_LIMIT_ELEMENT = "input_character_limit"

private const val INPUT_LIMIT_ARGUMENT = 10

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

        val decoder = ModelConfigDecoderFingerprint.match()
        val (configConstructor) = decoder.instructionMatches
        val configElements = classDefBy(decoder.method.definingClass).methods.single { it.name == "<clinit>" }
        val namesInputLimit = configElements.implementation!!.instructions.any {
            (it.opcode == Opcode.CONST_STRING || it.opcode == Opcode.CONST_STRING_JUMBO) && it.getReference<StringReference>()?.string == INPUT_LIMIT_ELEMENT
        }
        if (!namesInputLimit) {
            throw PatchException("Model config decoder ${decoder.method.definingClass} does not describe $INPUT_LIMIT_ELEMENT")
        }
        val arguments = configConstructor.instruction as RegisterRangeInstruction
        decoder.method.addInstructions(
            configConstructor.index,
            """
                invoke-static { v${arguments.startRegister + INPUT_LIMIT_ARGUMENT} }, $PASTED_TEXT_ATTACHMENT_CLASS->recordInputLimit(Ljava/lang/Integer;)V
            """,
        )
    }
}
