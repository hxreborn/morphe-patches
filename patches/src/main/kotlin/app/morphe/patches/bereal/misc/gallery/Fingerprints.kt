/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.bereal.misc.gallery

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.newInstance
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

internal object CapturedPhotoTransformFingerprint : Fingerprint(
    isStatic = true,
    parameters = listOf("Landroid/graphics/Bitmap;", "F", "Z", "I", "I"),
    strings = listOf("single pass transform + crop", "flipHorizontally"),
)

internal object CaptureIdleStateFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf("Idle(openScreenTime="),
)

internal object CaptureCompletedStateFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf("Completed(timeToTakePicture="),
)

internal object CameraParamsToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf("CameraParams(momentStartsAt="),
    filters = listOf(
        string(", displayLateByDuration="),
        fieldAccess(definingClass = "this", opcode = Opcode.IGET_BOOLEAN),
    ),
)

internal object CameraArgumentsToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf("CameraParams(cameraTypeDelegate="),
)

internal object CameraViewModelFingerprint : Fingerprint(
    strings = listOf("BTS finalization failed before upload; continuing with photos only"),
)

internal fun captureStateStoreFingerprint(cameraViewModel: String, idleState: String) = Fingerprint(
    definingClass = cameraViewModel,
    name = "<init>",
    filters = listOf(
        newInstance(idleState),
        fieldAccess(definingClass = "this", opcode = Opcode.IPUT_OBJECT),
    ),
)

internal fun captureStateReadFingerprint(captureState: FieldReference) = Fingerprint(
    definingClass = captureState.definingClass,
    filters = listOf(
        fieldAccess(captureState, Opcode.IGET_OBJECT),
        methodCall(
            name = "getValue",
            opcodes = listOf(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_INTERFACE),
            location = MatchAfterImmediately(),
        ),
    ),
)

internal fun cameraBindFingerprint(cameraViewModel: String) = Fingerprint(
    definingClass = cameraViewModel,
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Landroid/content/Context;", "Landroidx/lifecycle/LifecycleOwner;", "L"),
    strings = listOf("Unknown error while binding camera"),
)
