/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.chat.instructions

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.deepseek.misc.settings.patchesSettingsPatch
import app.morphe.patches.deepseek.shared.ChatRequestDescriptorFingerprint
import app.morphe.patches.deepseek.shared.ChatRequestSerializerFingerprint
import app.morphe.patches.deepseek.shared.chatRequestRegister
import app.morphe.patches.deepseek.shared.markPatchApplied
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.deepseekInstructionsExtensionPatch
import app.morphe.patches.shared.misc.smali.forwardStub
import app.morphe.patches.shared.misc.smali.parameterRegister
import app.morphe.patches.shared.misc.smali.parameterRegisterNumber
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val CUSTOM_INSTRUCTIONS_CLASS = "Lapp/hxreborn/extension/deepseek/instructions/CustomInstructions;"

private const val INSTRUCTIONS_ROW_CLASS = "Lapp/hxreborn/extension/deepseek/instructions/InstructionsRow;"

private const val PATCHES_SETTINGS_ACTIVITY_CLASS = "Lapp/hxreborn/extension/deepseek/settings/PatchesSettingsActivity;"

@Suppress("unused")
val addCustomInstructionsToNewChatsPatch: Patch = patch(
    name = "Custom instructions",
    description = "Adds your text before the first message of each new chat. It shows in that message. " +
        "Sends the stock message while the text is empty.",
    default = false,
) {
    compatibleWith(*AppCompatibilities.DEEPSEEK_APPS)
    dependsOn(deepseekInstructionsExtensionPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("customInstructions", addCustomInstructionsToNewChatsPatch)
        forwardStub(PATCHES_SETTINGS_ACTIVITY_CLASS, "addCustomInstructionsRow", INSTRUCTIONS_ROW_CLASS)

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
}
