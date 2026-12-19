/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.chat

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patches.deepseek.misc.settings.patchesSettingsPatch
import app.morphe.patches.deepseek.shared.markPatchApplied
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.deepseekChatExtensionPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val THINKING_CODE_BLOCKS_CLASS = "Lapp/hxreborn/extension/deepseek/chat/ThinkingCodeBlocks;"

private const val CODE_HEADER_FLAG_ARGUMENT = 4

private const val CONFIG_COPY_SHAPE = "T,L,Z,L,Z,Z,Z,Z,I"

private fun configCopyShape(method: MethodReference) =
    method.parameterTypes.mapIndexed { index, type ->
        when {
            index == 0 && type.toString() == method.definingClass -> "T"
            type.length > 1 -> "L"
            else -> type.toString()
        }
    }.joinToString(",")

@Suppress("unused")
val showThinkingCodeCopyPatch: Patch = patch(
    name = "Show copy button on code in reasoning",
    description = "Shows the language label, Copy and full screen buttons on code blocks inside the reasoning section.",
) {
    compatibleWith(*AppCompatibilities.DEEPSEEK_APPS)
    dependsOn(deepseekChatExtensionPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("thinkingCodeCopy", showThinkingCodeCopyPatch)
        val method = AssistantThinkingItemFingerprint.method
        val configCopies = method.instructions.withIndex().filter { (_, instruction) ->
            instruction.opcode == Opcode.INVOKE_STATIC_RANGE &&
                instruction.getReference<MethodReference>()?.let { reference ->
                    reference.returnType == reference.definingClass && configCopyShape(reference) == CONFIG_COPY_SHAPE
                } == true
        }
        val configCopy = configCopies.singleOrNull()
            ?: throw PatchException("Thinking item has ${configCopies.size} config copy calls, expected 1")
        val flagRegister = (configCopy.value as RegisterRangeInstruction).startRegister + CODE_HEADER_FLAG_ARGUMENT
        method.addInstructions(
            configCopy.index,
            """
                invoke-static { v$flagRegister }, $THINKING_CODE_BLOCKS_CLASS->omitThinkingCodeHeader(Z)Z
                move-result v$flagRegister
            """,
        )
    }
}
