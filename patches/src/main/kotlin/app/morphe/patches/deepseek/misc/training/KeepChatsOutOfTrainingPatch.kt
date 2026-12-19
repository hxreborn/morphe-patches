/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.misc.training

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.numberOfParameterRegisters
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.deepseek.misc.settings.patchesSettingsPatch
import app.morphe.patches.deepseek.shared.markPatchApplied
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.deepseekTrainingExtensionPatch
import app.morphe.patches.shared.misc.smali.descriptor
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val TRAINING_OPT_OUT_CLASS = "Lapp/hxreborn/extension/deepseek/training/TrainingOptOut;"

private const val OBJECT = "Ljava/lang/Object;"

private const val BOOLEAN = "Ljava/lang/Boolean;"

private const val CALLBACK_PARAMETER_INDEX = 1

private fun registerName(method: MutableMethod, register: Int): String {
    val firstParameter = checkNotNull(method.implementation).registerCount - method.numberOfParameterRegisters
    return if (register >= firstParameter) "p${register - firstParameter}" else "v$register"
}

private fun MutableMethod.requireStateCall(index: Int): MethodReference {
    val reference = getInstruction(index).getReference<MethodReference>()
    if (reference == null || reference.returnType != "V" || reference.parameterTypes.size != 1) {
        throw PatchException("Training switch click handler: expected a one-argument void call at index $index in ${descriptor(this)}")
    }
    return reference
}

private fun callbackMethodReference(callbackType: String): String {
    val abstractMethods = classDefBy(callbackType).methods.filter { AccessFlags.ABSTRACT.isSet(it.accessFlags) }
    val callback = abstractMethods.singleOrNull()
    if (callback == null || callback.parameterTypes.map(CharSequence::toString) != listOf(OBJECT) ||
        callback.returnType != OBJECT
    ) {
        throw PatchException("Training switch callback $callbackType has unexpected abstract methods")
    }
    return "$callbackType->${callback.name}($OBJECT)$OBJECT"
}

private fun unitSingleton(click: MutableMethod, fromIndex: Int): FieldReference {
    val instructions = click.instructions.toList()
    val singletons = (fromIndex until instructions.size - 1).mapNotNull { index ->
        val field = instructions[index].takeIf { it.opcode == Opcode.SGET_OBJECT }?.getReference<FieldReference>()
        field?.takeIf {
            it.type == it.definingClass && instructions[index + 1].opcode == Opcode.RETURN_OBJECT
        }
    }
    val distinct = singletons.distinctBy { "${it.definingClass}->${it.name}" }
    return distinct.singleOrNull()
        ?: throw PatchException("Training switch click handler returns ${distinct.size} singletons after index $fromIndex, expected 1")
}

private fun requestCoroutineClass(stateCall: MethodReference): String {
    val viewModel = classDefBy(stateCall.definingClass)
    val update = viewModel.methods.singleOrNull {
        it.name == stateCall.name && it.returnType == stateCall.returnType &&
            it.parameterTypes.map(CharSequence::toString) == stateCall.parameterTypes.map(CharSequence::toString)
    } ?: throw PatchException("${descriptor(stateCall)} is not declared once in ${stateCall.definingClass}")
    val coroutineClasses = (update.implementation?.instructions ?: emptyList()).mapNotNull { instruction ->
        instruction.takeIf { it.opcode == Opcode.INVOKE_DIRECT }?.getReference<MethodReference>()
    }.filter { constructor ->
        constructor.name == "<init>" && constructor.parameterTypes.size > 1 &&
            constructor.parameterTypes[0].toString() == "Z" && constructor.parameterTypes[1].toString() == viewModel.type
    }.map { it.definingClass }.distinct().toList()
    return coroutineClasses.singleOrNull()
        ?: throw PatchException("${descriptor(stateCall)} starts ${coroutineClasses.size} coroutines taking a boolean and the view model, expected 1")
}

@Suppress("unused")
val keepChatsOutOfTrainingPatch: Patch = patch(
    name = "Keep chats out of model training",
    description = "Turns off the Data controls option that lets DeepSeek use your chats to train its models and " +
        "keeps it from being turned back on. The opt-out is sent when you open Data controls. " +
        "Requires a signed-in account.",
) {
    compatibleWith(*AppCompatibilities.DEEPSEEK_APPS)
    dependsOn(deepseekTrainingExtensionPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("keepChatsOutOfTraining", keepChatsOutOfTrainingPatch)

        val section = TrainingSwitchSectionFingerprint.method
        val callback = callbackMethodReference(section.parameterTypes[CALLBACK_PARAMETER_INDEX].toString())

        val click = TrainingToggleClickFingerprint.match()
        val clickMethod = click.method
        val (_, unboxedValue, stateReceiver, stateCallMatch) = click.instructionMatches
        val stateCallIndex = stateCallMatch.index
        val stateCall = clickMethod.requireStateCall(stateCallIndex)
        val requestedRegister = (unboxedValue.instruction as OneRegisterInstruction).registerA
        val unit = unitSingleton(clickMethod, stateCallIndex)

        val boxing = requestBoxingFingerprint(requestCoroutineClass(stateCall)).match()
        val request = boxing.method
        val (created, boxingCall, _, constructorCall) = boxing.instructionMatches
        if (created.instruction.getReference<TypeReference>()?.type !=
            constructorCall.instruction.getReference<MethodReference>()?.definingClass
        ) {
            throw PatchException("Settings request boxing in ${descriptor(request)} constructs a different type than it boxes into")
        }
        val boxingIndex = boxingCall.index
        val boxedRegister = (boxingCall.instruction as? FiveRegisterInstruction
            ?: throw PatchException("Settings request boxing in ${descriptor(request)} is not a five-register invoke")).registerC
        val boxedName = registerName(request, boxedRegister)

        request.addInstructions(
            boxingIndex,
            """
                invoke-static { $boxedName }, $TRAINING_OPT_OUT_CLASS->requestValue(Z)Z
                move-result $boxedName
            """,
        )

        clickMethod.addInstructions(
            stateReceiver.index,
            """
                invoke-static { ${registerName(clickMethod, requestedRegister)} }, $TRAINING_OPT_OUT_CLASS->allowToggle(Z)Z
                move-result t0
                if-nez t0, :hx_allow
                sget-object t0, ${descriptor(unit)}
                return-object t0
            """,
            ExternalLabel("hx_allow", clickMethod.getInstruction(stateReceiver.index)),
        )

        section.addInstructions(
            0,
            """
                invoke-static { p0 }, $TRAINING_OPT_OUT_CLASS->shouldRequestOptOut($BOOLEAN)Z
                move-result t0
                if-eqz t0, :hx_skip
                sget-object t0, $BOOLEAN->FALSE:$BOOLEAN
                invoke-interface { p1, t0 }, $callback
            """,
            ExternalLabel("hx_skip", section.getInstruction(0)),
        )
    }
}
