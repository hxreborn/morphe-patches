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
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patches.deepseek.misc.settings.patchesSettingsPatch
import app.morphe.patches.deepseek.shared.markPatchApplied
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.deepseekInstructionsExtensionPatch
import app.morphe.patches.shared.misc.smali.forwardStub
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val CUSTOM_INSTRUCTIONS_CLASS = "Lapp/hxreborn/extension/deepseek/instructions/CustomInstructions;"

private const val INSTRUCTIONS_ROW_CLASS = "Lapp/hxreborn/extension/deepseek/instructions/InstructionsRow;"

private const val PATCHES_SETTINGS_ACTIVITY_CLASS = "Lapp/hxreborn/extension/deepseek/settings/PatchesSettingsActivity;"

private const val REQUEST_PARAMETER_COUNT = 13

private const val PARENT_MESSAGE_PARAMETER = 2

private const val PROMPT_PARAMETER = 3

private const val ACTION_PARAMETER = 10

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

        val (serializedRequest) = CompletionRequestSerializerFingerprint.instructionMatches
        val requestType = serializedRequest.instruction.getReference<TypeReference>()!!.type
        val constructor = mutableClassDefBy(requestType).methods.single {
            it.name == "<init>" && it.parameterTypes.size == REQUEST_PARAMETER_COUNT &&
                it.accessFlags and AccessFlags.SYNTHETIC.value == 0
        }
        val implementation = constructor.implementation!!
        val thisRegister = implementation.registerCount - REQUEST_PARAMETER_COUNT - 1
        val promptRegister = thisRegister + PROMPT_PARAMETER
        val promptStore = implementation.instructions.indexOfFirst {
            it.opcode == Opcode.IPUT_OBJECT && (it as TwoRegisterInstruction).registerA == promptRegister
        }
        if (promptStore < 0) throw PatchException("Completion request constructor does not store its prompt")
        constructor.addInstructions(
            promptStore,
            """
                invoke-static { p$PROMPT_PARAMETER, p$PARENT_MESSAGE_PARAMETER, p$ACTION_PARAMETER }, $CUSTOM_INSTRUCTIONS_CLASS->prefix(Ljava/lang/String;Ljava/lang/Integer;Ljava/lang/String;)Ljava/lang/String;
                move-result-object p$PROMPT_PARAMETER
            """,
        )
    }
}
