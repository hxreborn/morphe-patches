/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.chat.instructions

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patches.deepseek.chat.details.MessageRecordFingerprint
import app.morphe.patches.deepseek.misc.settings.patchesSettingsPatch
import app.morphe.patches.deepseek.shared.ChatRequestDescriptorFingerprint
import app.morphe.patches.deepseek.shared.ChatRequestSerializerFingerprint
import app.morphe.patches.deepseek.shared.chatRequestRegister
import app.morphe.patches.deepseek.shared.markPatchApplied
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.deepseekInstructionsExtensionPatch
import app.morphe.patches.shared.misc.smali.addStaticMethod
import app.morphe.patches.shared.misc.smali.argumentRegister
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.forwardStub
import app.morphe.patches.shared.misc.smali.parameterRegister
import app.morphe.patches.shared.misc.smali.parameterRegisterNumber
import app.morphe.util.indexOfFirstInstructionOrThrow
import app.morphe.util.indexOfFirstInstructionReversedOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val CUSTOM_INSTRUCTIONS_CLASS = "Lapp/hxreborn/extension/deepseek/instructions/CustomInstructions;"

private const val PREFIX_EDITED = "$CUSTOM_INSTRUCTIONS_CLASS->prefixEdited($INTEGER$STRING)$STRING"

private const val RETRY_PARENT_PARAMETER = 2

private const val INSTRUCTIONS_ROW_CLASS = "Lapp/hxreborn/extension/deepseek/instructions/InstructionsRow;"

private const val PATCHES_SETTINGS_ACTIVITY_CLASS = "Lapp/hxreborn/extension/deepseek/settings/PatchesSettingsActivity;"

@Suppress("unused")
val addCustomInstructionsToNewChatsPatch: Patch = patch(
    name = "Custom instructions",
    description = "Adds your text before the first message of each new chat. It shows in that message, " +
        "but not in the edit box. Sends the stock message while the text is empty.",
) {
    compatibleWith(*AppCompatibilities.DEEPSEEK_APPS)
    dependsOn(deepseekInstructionsExtensionPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("customInstructions", addCustomInstructionsToNewChatsPatch)
        forwardStub(PATCHES_SETTINGS_ACTIVITY_CLASS, "addCustomInstructionsRow", INSTRUCTIONS_ROW_CLASS)

        addToNewChats()

        val parentMessage = MessageRecordFingerprint.instructionMatches[1].methodReference
        hideInEditBox(parentMessage)
        addToEditedQuestions(parentMessage)
    }
}

private fun addToNewChats() {
    val constructor = ChatRequestSerializerFingerprint.serializedTypeConstructor()
    val promptIndex = ChatRequestDescriptorFingerprint.elementIndex("prompt")
    val prompt = constructor.parameterRegister(promptIndex)
    val parentMessage = constructor.chatRequestRegister("parent_message_id")
    val action = constructor.chatRequestRegister("action")
    val promptRegister = constructor.parameterRegisterNumber(promptIndex)
    val promptStore = constructor.indexOfFirstInstructionOrThrow {
        opcode == Opcode.IPUT_OBJECT && (this as TwoRegisterInstruction).registerA == promptRegister
    }
    constructor.addInstructions(
        promptStore,
        """
            invoke-static { $prompt, $parentMessage, $action }, $CUSTOM_INSTRUCTIONS_CLASS->prefix(Ljava/lang/String;Ljava/lang/Integer;Ljava/lang/String;)Ljava/lang/String;
            move-result-object $prompt
        """,
    )
}

private fun hideInEditBox(parentMessage: MethodReference) {
    val textRead = EditBoxTextFingerprint.instructionMatches.last()
    val messageText = textRead.methodReference
    val questionText = mutableClassDefBy(messageText.definingClass).addStaticMethod(
        "hxQuestionText",
        listOf(messageText.definingClass),
        STRING,
        2,
        """
            invoke-virtual { p0 }, ${descriptor(parentMessage)}
            move-result-object v0
            invoke-virtual { p0 }, ${descriptor(messageText)}
            move-result-object p0
            invoke-static { p0, v0 }, $CUSTOM_INSTRUCTIONS_CLASS->withoutInstructions($STRING$INTEGER)$STRING
            move-result-object p0
            return-object p0
        """,
    )
    val message = textRead.instruction.argumentRegister(0)
    EditBoxTextFingerprint.method.replaceInstruction(
        textRead.index,
        "invoke-static/range { v$message .. v$message }, $questionText",
    )
}

private fun addToEditedQuestions(parentMessage: MethodReference) {
    val editRequest = EditRequestSerializerFingerprint.serializedTypeConstructor()

    val retry = retryRequestFingerprint(editRequest).method
    val retryParent = retry.parameterRegister(RETRY_PARENT_PARAMETER)
    val retryPrompt = retry.parameterRegister(RETRY_PARENT_PARAMETER + 1)
    retry.addInstructions(
        0,
        """
            invoke-static/range { $retryParent .. $retryPrompt }, $PREFIX_EDITED
            move-result-object $retryPrompt
        """,
    )

    val edit = editRequestFingerprint(editRequest)
    val request = edit.instructionMatches.single()
    val prompt = request.instruction.argumentRegister(1 + EditRequestDescriptorFingerprint.elementIndex("prompt"))
    val promptRead = edit.method.indexOfFirstInstructionReversedOrThrow(request.index) {
        opcode == Opcode.IGET_OBJECT && (this as TwoRegisterInstruction).registerA == prompt
    }
    val promptField = edit.method.getInstruction(promptRead).getReference<FieldReference>()!!
    val messageField = edit.classDef.fields.single { it.type == parentMessage.definingClass }
    val editedPrompt = edit.classDef.addStaticMethod(
        "hxEditedPrompt",
        listOf(edit.classDef.type),
        STRING,
        2,
        """
            iget-object v0, p0, ${descriptor(messageField)}
            invoke-virtual { v0 }, ${descriptor(parentMessage)}
            move-result-object v0
            iget-object p0, p0, ${descriptor(promptField)}
            invoke-static { v0, p0 }, $PREFIX_EDITED
            move-result-object p0
            return-object p0
        """,
    )
    val editState = edit.method.getInstruction<TwoRegisterInstruction>(promptRead).registerB
    edit.method.replaceInstruction(promptRead, "invoke-static/range { v$editState .. v$editState }, $editedPrompt")
    edit.method.addInstruction(promptRead + 1, "move-result-object v$prompt")
}
