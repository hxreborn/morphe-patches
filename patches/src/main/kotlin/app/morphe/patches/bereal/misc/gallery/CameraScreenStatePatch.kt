/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.bereal.misc.gallery

import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.bereal.misc.settings.BEREAL_EXTENSION_PACKAGE
import app.morphe.patches.bereal.misc.settings.settingsPatch
import app.morphe.patches.shared.misc.smali.addFieldReader
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.replaceStub
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val CAMERA_SCREEN_STATE_CLASS = "${BEREAL_EXTENSION_PACKAGE}camera/CameraScreenState;"

private fun lateByDurationField(): FieldReference {
    val (_, lateByDuration) = CameraParamsToStringFingerprint.match().instructionMatches
    return lateByDuration.fieldReference
}

private fun addReviewingReader(viewModel: ClassDef) {
    val completedType = CaptureCompletedStateFingerprint.match().classDef.type
    val idleType = CaptureIdleStateFingerprint.match().classDef.type
    val (_, stateStore) = captureStateStoreFingerprint(viewModel.type, idleType).match().instructionMatches
    val stateField = stateStore.fieldReference
    val (_, getter) = captureStateReadFingerprint(stateField).matchAll().first().instructionMatches
    val readState = mutableClassDefBy(viewModel.type).addFieldReader(stateField)
    mutableClassDefBy(CAMERA_SCREEN_STATE_CLASS).replaceStub(
        "reviewing",
        1,
        """
            if-eqz p0, :none
            check-cast p0, ${viewModel.type}
            invoke-virtual { p0 }, $readState
            move-result-object p0
            ${getter.instruction.opcode.name} { p0 }, ${descriptor(getter.methodReference)}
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
