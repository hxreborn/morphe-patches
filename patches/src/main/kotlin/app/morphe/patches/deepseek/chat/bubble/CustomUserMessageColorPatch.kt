/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.chat.bubble

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.deepseek.misc.settings.patchesSettingsPatch
import app.morphe.patches.deepseek.shared.markPatchApplied
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.deepseekBubbleExtensionPatch
import app.morphe.patches.shared.misc.smali.forwardStub
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val USER_BUBBLE_COLOR_CLASS = "Lapp/hxreborn/extension/deepseek/bubble/UserBubbleColor;"

private const val FILL_CALL = "$USER_BUBBLE_COLOR_CLASS->fill(J)J"

private const val TEXT_CALL = "$USER_BUBBLE_COLOR_CLASS->text(J)J"

private const val BUBBLE_COLOR_ROW_CLASS = "Lapp/hxreborn/extension/deepseek/bubble/BubbleColorRow;"

private const val PATCHES_SETTINGS_ACTIVITY_CLASS = "Lapp/hxreborn/extension/deepseek/settings/PatchesSettingsActivity;"

private const val TEXT_STYLE_COPY_PARAMETER_COUNT = 15

private const val COLOR_ARGUMENT_OFFSET = 1

private fun MutableMethod.requireColorRead(index: Int, what: String) {
    val read = getInstruction(index)
    val group = getInstruction(index - 1)
    val readField = read.getReference<FieldReference>()
    val groupField = group.getReference<FieldReference>()
    if (read.opcode != Opcode.IGET_WIDE || group.opcode != Opcode.IGET_OBJECT ||
        readField == null || groupField == null || readField.type != "J" ||
        groupField.type != readField.definingClass
    ) {
        throw PatchException("$what in $definingClass->$name is not a color read from a palette group")
    }
}

private fun MutableMethod.rewriteColor(index: Int, register: Int, call: String) = addInstructionsAtControlFlowLabel(
    index,
    """
        invoke-static { v$register, v${register + 1} }, $call
        move-result-wide v$register
    """,
)

private fun MutableMethod.rewriteColorRead(index: Int, what: String, call: String) {
    requireColorRead(index, what)
    rewriteColor(index + 1, (getInstruction(index) as TwoRegisterInstruction).registerA, call)
}

private fun MutableMethod.isBackgroundCall(index: Int): Boolean {
    val instruction = getInstruction(index)
    val reference = instruction.getReference<MethodReference>()
    return instruction.opcode == Opcode.INVOKE_STATIC && reference != null &&
        reference.parameterTypes.size == 3 && reference.parameterTypes[1] == "J" &&
        reference.parameterTypes[0].startsWith("L") && reference.parameterTypes[2].startsWith("L") &&
        reference.returnType.startsWith("L")
}

@Suppress("unused")
val customUserMessageColorPatch: Patch = patch(
    name = "Custom user message color",
    description = "Recolors the bubble behind your own messages, the fade on long messages and the font size " +
        "preview for light and dark themes and picks readable text on it. An empty color keeps the stock bubble.",
    default = false,
) {
    compatibleWith(*AppCompatibilities.DEEPSEEK_APPS)
    dependsOn(deepseekBubbleExtensionPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("customUserMessageColor", customUserMessageColorPatch)
        forwardStub(PATCHES_SETTINGS_ACTIVITY_CLASS, "addUserBubbleColorRow", BUBBLE_COLOR_ROW_CLASS)

        val lambda = BubbleContentLambdaFingerprint.match()
        val backgroundCall = lambda.instructionMatches.last()
        val backgrounds = lambda.method.instructions.indices.filter(lambda.method::isBackgroundCall)
        if (backgrounds != listOf(backgroundCall.index)) {
            throw PatchException(
                "Bubble content lambda has ${backgrounds.size} background calls, expected only the matched one",
            )
        }
        val fillRegister = (backgroundCall.instruction as FiveRegisterInstruction).registerD
        lambda.method.rewriteColor(backgroundCall.index, fillRegister, FILL_CALL)

        val overlay = OverflowOverlayFingerprint.match()
        overlay.method.rewriteColorRead(overlay.instructionMatches.last().index, "Overflow fade fill", FILL_CALL)

        val textStyle = BubbleTextStyleFingerprint.match().method
        val textCopies = textStyle.instructions.withIndex().filter { (_, instruction) ->
            instruction.opcode == Opcode.INVOKE_STATIC_RANGE && instruction.getReference<MethodReference>()?.let {
                it.parameterTypes.size == TEXT_STYLE_COPY_PARAMETER_COUNT &&
                    it.parameterTypes[0] == it.returnType && it.parameterTypes[1] == "J" && it.parameterTypes[2] == "J"
            } == true
        }
        if (textCopies.size != 1) {
            throw PatchException("Bubble text style has ${textCopies.size} text style copies, expected one")
        }
        val (copyIndex, copy) = textCopies.single()
        textStyle.rewriteColor(
            copyIndex,
            (copy as RegisterRangeInstruction).startRegister + COLOR_ARGUMENT_OFFSET,
            TEXT_CALL,
        )

        val preview = FontSizePreviewFingerprint.match()
        val (_, _, previewFill, _, previewText) = preview.instructionMatches
        preview.method.rewriteColorRead(previewText.index, "Font size preview text", TEXT_CALL)
        preview.method.rewriteColorRead(previewFill.index, "Font size preview fill", FILL_CALL)
    }
}
