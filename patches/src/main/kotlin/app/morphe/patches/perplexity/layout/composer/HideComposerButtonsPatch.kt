/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.perplexity.layout.composer

import app.morphe.patcher.InstructionFilter
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.classDefForEach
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
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val MICROPHONE_ICON_NAME = "Microphone"
private const val MIN_ICON_BUTTON_PARAMETERS = 8
private const val MICROPHONE_LEAF_PARAMETER_COUNT = 6

private fun Method.stringConstants() = implementation?.instructions?.toList().orEmpty()
    .filter { it.opcode == Opcode.CONST_STRING }
    .map { ((it as ReferenceInstruction).reference as StringReference).string }

private fun MethodReference.key() = "$definingClass->$name"

private val Method.isMicrophoneLeaf
    get() = AccessFlags.STATIC.isSet(accessFlags) && returnType == "V" &&
        parameterTypes.size == MICROPHONE_LEAF_PARAMETER_COUNT &&
        parameterTypes.first() == "I" && parameterTypes.last() == "Z"

private fun microphoneIconGetters() = classDefByStrings(MICROPHONE_ICON_NAME).flatMap { classDef ->
    classDef.methods.filter {
        AccessFlags.STATIC.isSet(it.accessFlags) && it.name != "<clinit>" && it.parameterTypes.size <= 1 &&
            MICROPHONE_ICON_NAME in it.stringConstants()
    }.map { it.key() }
}.toSet()

private fun removeMicrophoneButtons(classDef: ClassDef, method: Method, iconGetters: Set<String>): Int {
    val instructions = method.implementation?.instructions?.toList() ?: return 0
    val anchors = instructions.indices.filter { index ->
        val instruction = instructions[index]
        val reference = (instruction as? ReferenceInstruction)?.reference
        (instruction.opcode == Opcode.CONST_STRING && (reference as StringReference).string == MICROPHONE_TAG) ||
            (method.isMicrophoneLeaf && reference is MethodReference && reference.key() in iconGetters)
    }
    if (anchors.isEmpty()) return 0

    val buttonCalls = anchors.map { anchor ->
        (anchor until instructions.size).first { index ->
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
val hideComposerButtonsPatch = patch(
    name = "Hide composer buttons",
    description = "Hides the search mode switch, model picker, microphone and voice mode buttons below the ask box. " +
        "Keeps the plus and Send buttons.",
    default = false,
) {
    compatibleWith(AppCompatibilities.PERPLEXITY)

    execute {
        ModeToggleFingerprint.method.returnEarly()
        ModelSelectorFingerprint.method.returnEarly()

        val iconGetters = microphoneIconGetters()
        val taggedClasses = classDefByStrings(MICROPHONE_TAG).map { it.type }.toSet()
        var microphoneButtons = 0
        classDefForEach { classDef ->
            classDef.methods.forEach { method ->
                if (classDef.type in taggedClasses || method.isMicrophoneLeaf) {
                    microphoneButtons += removeMicrophoneButtons(classDef, method, iconGetters)
                }
            }
        }
        if (microphoneButtons == 0) throw PatchException("No microphone button found")

        ComposerTrailingActionsFingerprint.match().apply {
            val call = instructionMatches.single { it.filter === microphoneVisibilityCall }
            val visibleRegister = (call.instruction as RegisterRangeInstruction).startRegister
            method.addInstruction(call.index, "const/16 v$visibleRegister, 0x0")
        }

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
