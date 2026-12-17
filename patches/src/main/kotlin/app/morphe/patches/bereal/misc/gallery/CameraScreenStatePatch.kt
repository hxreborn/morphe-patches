/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.bereal.misc.gallery

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patches.bereal.misc.settings.BEREAL_EXTENSION_PACKAGE
import app.morphe.patches.bereal.misc.settings.settingsPatch
import app.morphe.patches.shared.misc.smali.addFieldReader
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.replaceStub
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val CAMERA_SCREEN_STATE_CLASS = "${BEREAL_EXTENSION_PACKAGE}camera/CameraScreenState;"
private const val STATE_GETTER = "getValue"

private fun captureStateField(viewModel: ClassDef, idleType: String): FieldReference {
    fun Instruction.createsIdle() = opcode == Opcode.NEW_INSTANCE && getReference<TypeReference>()?.type == idleType
    val constructor = viewModel.methods.filter { it.name == "<init>" }
        .mapNotNull { it.implementation?.instructions?.toList() }
        .firstOrNull { instructions -> instructions.any { it.createsIdle() } }
        ?: throw PatchException("${viewModel.type} does not create the capture state $idleType")
    return constructor
        .dropWhile { !it.createsIdle() }
        .firstNotNullOfOrNull { instruction ->
            instruction.takeIf { it.opcode == Opcode.IPUT_OBJECT }?.getReference<FieldReference>()
                ?.takeIf { it.definingClass == viewModel.type }
        } ?: throw PatchException("${viewModel.type} does not store its capture state")
}

private fun captureStateGetter(viewModel: ClassDef, stateField: FieldReference): Instruction =
    viewModel.methods.asSequence()
        .flatMap { method -> method.implementation?.instructions?.asSequence() ?: emptySequence() }
        .zipWithNext()
        .firstOrNull { (read, call) ->
            read.opcode == Opcode.IGET_OBJECT && read.getReference<FieldReference>() == stateField &&
                (call.opcode == Opcode.INVOKE_VIRTUAL || call.opcode == Opcode.INVOKE_INTERFACE) &&
                call.getReference<MethodReference>()?.name == STATE_GETTER
        }?.second ?: throw PatchException("${viewModel.type} never reads ${stateField.name} with $STATE_GETTER")

private fun lateByDurationField(): FieldReference {
    val params = CameraParamsToStringFingerprint.match().classDef
    return CameraParamsToStringFingerprint.originalMethod.implementation!!.instructions
        .dropWhile { it.getReference<StringReference>()?.string != LATE_BY_DURATION_LABEL }
        .firstNotNullOfOrNull { instruction ->
            instruction.takeIf { it.opcode == Opcode.IGET_BOOLEAN }?.getReference<FieldReference>()
                ?.takeIf { it.definingClass == params.type }
        } ?: throw PatchException("${params.type} does not print a boolean after $LATE_BY_DURATION_LABEL")
}

private fun addReviewingReader(viewModel: ClassDef) {
    val completedType = CaptureCompletedStateFingerprint.match().classDef.type
    val stateField = captureStateField(viewModel, CaptureIdleStateFingerprint.match().classDef.type)
    val getter = captureStateGetter(viewModel, stateField)
    val readState = mutableClassDefBy(viewModel.type).addFieldReader(stateField)
    mutableClassDefBy(CAMERA_SCREEN_STATE_CLASS).replaceStub(
        "reviewing",
        1,
        """
            if-eqz p0, :none
            check-cast p0, ${viewModel.type}
            invoke-virtual { p0 }, $readState
            move-result-object p0
            ${getter.opcode.name} { p0 }, ${descriptor(getter.getReference<MethodReference>()!!)}
            move-result-object p0
            instance-of p0, p0, $completedType
            return p0
            :none
            const/4 p0, 0x0
            return p0
        """,
    )
}

private fun addLateByDurationReader(viewModel: ClassDef) {
    val lateBy = lateByDurationField()
    val argumentsType = CameraArgumentsToStringFingerprint.match().classDef.type
    val arguments = viewModel.fields.single { it.type == argumentsType }
    val params = classDefBy(argumentsType).fields.single { it.type == lateBy.definingClass }
    val readArguments = mutableClassDefBy(viewModel.type).addFieldReader(arguments)
    val readParams = mutableClassDefBy(argumentsType).addFieldReader(params)
    val readLateBy = mutableClassDefBy(lateBy.definingClass).addFieldReader(lateBy)
    mutableClassDefBy(CAMERA_SCREEN_STATE_CLASS).replaceStub(
        "displaysLateBy",
        1,
        """
            if-eqz p0, :none
            check-cast p0, ${viewModel.type}
            invoke-virtual { p0 }, $readArguments
            move-result-object p0
            if-eqz p0, :none
            invoke-virtual { p0 }, $readParams
            move-result-object p0
            if-eqz p0, :none
            invoke-virtual { p0 }, $readLateBy
            move-result p0
            return p0
            :none
            const/4 p0, 0x0
            return p0
        """,
    )
}

internal val cameraScreenStatePatch = patch {
    dependsOn(settingsPatch)

    execute {
        val viewModel = CameraViewModelFingerprint.match().classDef
        addReviewingReader(viewModel)
        addLateByDurationReader(viewModel)
    }
}
