/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.chat.autocontinue

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.deepseek.misc.settings.patchesSettingsPatch
import app.morphe.patches.deepseek.shared.markPatchApplied
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.deepseekChatExtensionPatch
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.util.indexOfFirstInstructionOrThrow
import app.morphe.util.indexOfFirstInstructionReversedOrThrow
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val AUTO_CONTINUE_CLASS = "Lapp/hxreborn/extension/deepseek/autocontinue/AutoContinue;"

private const val STRING = "Ljava/lang/String;"

private const val LINKED_HASH_MAP = "Ljava/util/LinkedHashMap;"

private class ResultTypes(val holder: String, val holderField: FieldReference, val success: String)

private class ReducerReferences(
    val messageType: String,
    val eventType: String,
    val eventConstructor: MethodReference,
    val sessionGetter: MethodReference,
    val messageMap: FieldReference,
    val sessionId: FieldReference,
    val statusGetter: MethodReference,
    val incompleteTextGetter: MethodReference,
)

private fun MutableMethod.call(index: Int) = getInstruction(index).getReference<MethodReference>()!!

private fun MutableMethod.field(index: Int) = getInstruction(index).getReference<FieldReference>()!!

private fun MethodReference.returnsReference() = returnType.startsWith("L") && returnType != STRING

private fun resultTypes(sink: MutableMethod): ResultTypes {
    val resultInterface = sink.parameterTypes.first().toString()
    val holderTest = sink.indexOfFirstInstructionOrThrow {
        opcode == Opcode.INSTANCE_OF &&
            classDefBy(getReference<TypeReference>()!!.type).interfaces.contains(resultInterface)
    }
    val holder = sink.getInstruction(holderTest).getReference<TypeReference>()!!.type
    val holderRead = sink.indexOfFirstInstructionOrThrow(holderTest) {
        opcode == Opcode.IGET_OBJECT && getReference<FieldReference>()!!.definingClass == holder
    }
    val payload = sink.field(holderRead)
    val payloadRegister = (sink.getInstruction(holderRead) as TwoRegisterInstruction).registerA
    val successTest = sink.indexOfFirstInstructionOrThrow(holderRead) {
        opcode == Opcode.INSTANCE_OF && (this as TwoRegisterInstruction).registerB == payloadRegister &&
            classDefBy(getReference<TypeReference>()!!.type).superclass == payload.type
    }
    return ResultTypes(holder, payload, sink.getInstruction(successTest).getReference<TypeReference>()!!.type)
}

private fun statusGetterOf(messageType: String, statusClassGetter: MethodReference): MethodReference {
    val statusClass = classDefBy(messageType).methods.single {
        it.name == statusClassGetter.name && it.parameterTypes.isEmpty()
    }
    val instructions = checkNotNull(statusClass.implementation).instructions.toList()
    val factoryIndex = instructions.indexOfFirst {
        it.opcode == Opcode.INVOKE_STATIC && it.getReference<MethodReference>()!!.let { call ->
            call.returnType == statusClassGetter.returnType &&
                call.parameterTypes.map { type -> type.toString() } == listOf(STRING, STRING)
        }
    }
    if (factoryIndex < 0) {
        throw PatchException("Message status class getter has no status factory call")
    }
    val firstArgument = (instructions[factoryIndex] as FiveRegisterInstruction).registerC
    val getterIndex = (factoryIndex - 1 downTo 0).firstOrNull { index ->
        val getter = instructions[index].takeIf { it.opcode == Opcode.INVOKE_VIRTUAL }?.getReference<MethodReference>()
        val result = instructions[index + 1]
        getter != null && getter.definingClass == messageType && getter.returnType == STRING &&
            getter.parameterTypes.isEmpty() && result.opcode == Opcode.MOVE_RESULT_OBJECT &&
            (result as OneRegisterInstruction).registerA == firstArgument
    } ?: throw PatchException("Status factory first argument is not a message string getter")
    return instructions[getterIndex].getReference<MethodReference>()!!
}

private fun reducerReferences(reducer: MutableMethod, marker: Int): ReducerReferences {
    val incompleteTextIndex = reducer.indexOfFirstInstructionReversedOrThrow(marker - 1) {
        opcode == Opcode.INVOKE_VIRTUAL && getReference<MethodReference>()!!.let { call ->
            call.parameterTypes.isEmpty() && call.returnType == STRING
        }
    }
    val incompleteTextGetter = reducer.call(incompleteTextIndex)
    val messageType = incompleteTextGetter.definingClass
    val eventRead = reducer.indexOfFirstInstructionReversedOrThrow(marker - 1) {
        opcode == Opcode.IGET_OBJECT && getReference<FieldReference>()!!.let { field ->
            field.type == messageType && field.definingClass != messageType
        }
    }
    val eventType = reducer.field(eventRead).definingClass
    val eventConstructor = classDefBy(eventType).methods.single { method ->
        method.name == "<init>" && method.parameterTypes.map { it.toString() } == listOf(messageType)
    }
    val sessionGetterIndex = reducer.indexOfFirstInstructionOrThrow(eventRead) {
        opcode == Opcode.INVOKE_VIRTUAL && getReference<MethodReference>()!!.let { call ->
            call.definingClass == reducer.definingClass && call.parameterTypes.isEmpty() && call.returnsReference()
        }
    }
    val sessionGetter = reducer.call(sessionGetterIndex)
    val statusClassIndex = reducer.indexOfFirstInstructionOrThrow(sessionGetterIndex) {
        opcode == Opcode.INVOKE_VIRTUAL && getReference<MethodReference>()!!.let { call ->
            call.definingClass == messageType && call.parameterTypes.isEmpty() && call.returnsReference()
        }
    }
    val mapRead = reducer.indexOfFirstInstructionReversedOrThrow(marker - 1) {
        opcode == Opcode.IGET_OBJECT && getReference<FieldReference>()!!.let { field ->
            field.definingClass == sessionGetter.returnType && field.type == LINKED_HASH_MAP
        }
    }
    val sessionIdRead = reducer.indexOfFirstInstructionReversedOrThrow(marker - 1) {
        opcode == Opcode.IGET_OBJECT && getReference<FieldReference>()!!.let { field ->
            field.definingClass == sessionGetter.returnType && field.type == STRING
        }
    }
    val statusGetter = statusGetterOf(messageType, reducer.call(statusClassIndex))
    val message = classDefBy(messageType)
    listOf(statusGetter, incompleteTextGetter).forEach { getter ->
        val declared = message.methods.single { it.name == getter.name && it.parameterTypes.isEmpty() }
        if (!AccessFlags.ABSTRACT.isSet(declared.accessFlags)) {
            throw PatchException("Message getter ${getter.name} is not abstract")
        }
    }
    return ReducerReferences(
        messageType,
        eventType,
        eventConstructor,
        sessionGetter,
        reducer.field(mapRead),
        reducer.field(sessionIdRead),
        statusGetter,
        incompleteTextGetter,
    )
}

@Suppress("unused")
val continuePausedRepliesAutomaticallyPatch: Patch = patch(
    name = "Continue paused replies automatically",
    description = "Taps Continue for you when the server stops a long reply early, up to five times per reply. " +
        "Stopping a reply yourself still stops it.",
    default = false,
) {
    compatibleWith(*AppCompatibilities.DEEPSEEK_APPS)
    dependsOn(deepseekChatExtensionPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("autoContinue", continuePausedRepliesAutomaticallyPatch)

        val reducer = ChatViewModelFingerprint.method
        val sink = StreamResultHandlerFingerprint.method
        if (reducer.definingClass != sink.definingClass) {
            throw PatchException("Stream result sink is not in the chat view model class")
        }
        val marker = ChatViewModelFingerprint.instructionMatches.first().index
        val result = resultTypes(sink)
        val host = reducerReferences(reducer, marker)

        val streamStart = StreamStartFingerprint.method
        val sessionParameter = streamStart.parameterTypes.indexOfFirst { it.toString() == host.sessionGetter.returnType }
        if (sessionParameter < 0) {
            throw PatchException("Stream runner constructor has no chat session parameter")
        }
        streamStart.addInstructions(
            0,
            """
                iget-object t0, p${sessionParameter + 1}, ${descriptor(host.sessionId)}
                invoke-static { t0 }, $AUTO_CONTINUE_CLASS->streamStarted($STRING)V
            """,
        )

        StopButtonFingerprint.method.addInstructions(
            0,
            """
                invoke-virtual { p0 }, ${descriptor(host.sessionGetter)}
                move-result-object t0
                if-eqz t0, :skip
                iget-object t0, t0, ${descriptor(host.sessionId)}
                invoke-static { t0 }, $AUTO_CONTINUE_CLASS->userStopped($STRING)V
                :skip
                nop
            """,
        )

        sink.addInstructions(
            0,
            """
                instance-of t0, p1, ${result.holder}
                if-eqz t0, :skip
                move-object t0, p1
                check-cast t0, ${result.holder}
                iget-object t0, t0, ${descriptor(result.holderField)}
                instance-of t0, t0, ${result.success}
                if-eqz t0, :skip
                invoke-virtual { p0 }, ${descriptor(host.sessionGetter)}
                move-result-object t0
                if-eqz t0, :skip
                iget-object t1, t0, ${descriptor(host.messageMap)}
                invoke-static { t1 }, $AUTO_CONTINUE_CLASS->latestMessageKey(Ljava/util/Map;)Ljava/lang/Integer;
                move-result-object t2
                if-eqz t2, :skip
                invoke-virtual { t1, t2 }, $LINKED_HASH_MAP->get(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object t3
                check-cast t3, ${host.messageType}
                if-eqz t3, :skip
                iget-object t4, t0, ${descriptor(host.sessionId)}
                invoke-virtual { t2 }, Ljava/lang/Integer;->intValue()I
                move-result t5
                invoke-virtual { t3 }, ${descriptor(host.statusGetter)}
                move-result-object t6
                invoke-virtual { t3 }, ${descriptor(host.incompleteTextGetter)}
                move-result-object t7
                invoke-static { t4, t5, t6, t7 }, $AUTO_CONTINUE_CLASS->claimContinue(${STRING}I$STRING$STRING)Z
                move-result t4
                if-eqz t4, :skip
                new-instance t4, ${host.eventType}
                invoke-direct { t4, t3 }, ${descriptor(host.eventConstructor)}
                invoke-virtual { p0, t4 }, ${descriptor(reducer)}
                :skip
                nop
            """,
        )
    }
}
