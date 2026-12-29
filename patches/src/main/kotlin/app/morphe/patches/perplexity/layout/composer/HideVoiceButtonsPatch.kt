/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.perplexity.layout.composer

import app.morphe.patcher.InstructionFilter
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.findMutableMethodOf
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val MICROPHONE_ICON_NAME = "Microphone"
private const val MIN_ICON_BUTTON_PARAMETERS = 8
private const val THREAD_MICROPHONE_TAG = "search-view-microphone-button"

private fun Method.stringConstants() = implementation?.instructions?.toList().orEmpty()
    .filter { it.opcode == Opcode.CONST_STRING }
    .map { ((it as ReferenceInstruction).reference as StringReference).string }

private fun MethodReference.key() = "$definingClass->$name"

private fun microphoneIconGetters() = classDefByStrings(MICROPHONE_ICON_NAME).flatMap { classDef ->
    classDef.methods.filter {
        AccessFlags.STATIC.isSet(it.accessFlags) && it.name != "<clinit>" && it.parameterTypes.size <= 1 &&
            MICROPHONE_ICON_NAME in it.stringConstants()
    }.map { it.key() }
}.toSet()

private fun removeMicrophoneButtons(classDef: ClassDef, method: Method, iconGetters: Set<String>): Int {
    val instructions = method.implementation?.instructions?.toList() ?: return 0
    val iconReads = instructions.indices.filter { index ->
        val reference = (instructions[index] as? ReferenceInstruction)?.reference
        reference is MethodReference && reference.key() in iconGetters
    }
    if (iconReads.isEmpty()) return 0

    val buttonCalls = iconReads.map { iconRead ->
        (iconRead until instructions.size).first { index ->
            val instruction = instructions[index]
            (instruction.opcode == Opcode.INVOKE_STATIC || instruction.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                ((instruction as ReferenceInstruction).reference as MethodReference).let {
                    it.returnType == "V" && it.parameterTypes.size >= MIN_ICON_BUTTON_PARAMETERS
                }
        }
    }.distinct()
    val mutableMethod = mutableClassDefBy(classDef).findMutableMethodOf(method)
    buttonCalls.sortedDescending().forEach { mutableMethod.removeInstruction(it) }
    return buttonCalls.size
}

@Suppress("unused")
val hideVoiceButtonsPatch = patch(
    name = "Hide voice buttons",
    description = "Hides the microphone and voice mode buttons in the ask box and the Home header. " +
        "Keeps the plus, search mode, model and Send buttons.",
    default = false,
) {
    compatibleWith(AppCompatibilities.PERPLEXITY)

    execute {
        HeaderVoiceModeButtonFingerprint.method.returnEarly()

        HomeMicrophoneButtonFingerprint.match().apply {
            method.removeInstruction(instructionMatches.last().index)
        }

        val iconGetters = microphoneIconGetters()
        val threadMicrophoneButtons = classDefByStrings(THREAD_MICROPHONE_TAG).sumOf { classDef ->
            classDef.methods.sumOf { method -> removeMicrophoneButtons(classDef, method, iconGetters) }
        }
        if (threadMicrophoneButtons == 0) throw PatchException("No thread microphone button found")

        val variantEnum = SubmitButtonVariantEnumFingerprint.match()
        fun variantField(filter: InstructionFilter) =
            (variantEnum.instructionMatches.single { it.filter === filter }.instruction as ReferenceInstruction).reference
        val voiceToVoice = variantField(voiceToVoiceVariantField)
        val hidden = variantField(hiddenVariantField)
        SubmitButtonStateConstructorFingerprint.method.apply {
            addInstructions(
                0,
                """
                    sget-object t0, $voiceToVoice
                    if-ne p1, t0, :keep
                    sget-object p1, $hidden
                """,
                ExternalLabel("keep", getInstruction(0)),
            )
        }
    }
}
