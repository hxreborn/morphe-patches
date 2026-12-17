/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.bereal.misc.gallery

import app.morphe.patcher.Fingerprint

internal const val LATE_BY_DURATION_LABEL = ", displayLateByDuration="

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
    strings = listOf("CameraParams(momentStartsAt=", LATE_BY_DURATION_LABEL),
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

internal fun cameraBindFingerprint(cameraViewModel: String) = Fingerprint(
    definingClass = cameraViewModel,
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Landroid/content/Context;", "Landroidx/lifecycle/LifecycleOwner;", "L"),
    strings = listOf("Unknown error while binding camera"),
)
