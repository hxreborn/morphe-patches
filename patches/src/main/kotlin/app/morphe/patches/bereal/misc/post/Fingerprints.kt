/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.bereal.misc.post

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.checkCast
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val INSTANT_CONVERSION_WINDOW = 4

private const val TAKEN_AT_SETTER_WINDOW = 4

private const val LABEL_STRINGS_WINDOW = 6

internal object CreatePostRetakeCounterSetterFingerprint : Fingerprint(
    isStatic = true,
    returnType = "V",
    parameters = listOf("L", "I"),
    filters = listOf(fieldAccess(name = "retakeCounter_", type = "I", opcode = Opcode.IPUT)),
)

internal fun createPostTakenAtSetterFingerprint(requestType: String) = Fingerprint(
    definingClass = requestType,
    isStatic = true,
    returnType = "V",
    parameters = listOf(requestType, "L"),
    filters = listOf(fieldAccess(definingClass = requestType, name = "takenAt_", opcode = Opcode.IPUT_OBJECT)),
)

internal fun createPostRequestBuilderFingerprint(retakeCounterSetter: MethodReference) = Fingerprint(
    isStatic = true,
    returnType = retakeCounterSetter.definingClass,
    filters = listOf(methodCall(reference = retakeCounterSetter)),
)

internal fun createPostLocationReadFingerprint(locationType: String) = Fingerprint(
    filters = listOf(fieldAccess(type = locationType, opcode = Opcode.IGET_OBJECT)),
)

internal fun createPostTakenAtConversionFingerprint(
    corePostType: String,
    instantType: String,
    timestampType: String,
    takenAtSetter: MethodReference,
) = Fingerprint(
    filters = listOf(
        fieldAccess(definingClass = corePostType, type = instantType, opcode = Opcode.IGET_OBJECT),
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            parameters = listOf(instantType),
            returnType = timestampType,
            location = MatchAfterWithin(INSTANT_CONVERSION_WINDOW),
        ),
        methodCall(reference = takenAtSetter, location = MatchAfterWithin(TAKEN_AT_SETTER_WINDOW)),
    ),
)

internal fun timestampConstructorFingerprint(timestampType: String) = Fingerprint(
    definingClass = timestampType,
    name = "<init>",
    parameters = listOf("Ljava/time/Instant;"),
)

internal object CorePostToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf("CorePost(id="),
    filters = listOf(
        string(", isMain="),
        fieldAccess(type = "Z", opcode = Opcode.IGET_BOOLEAN, location = MatchAfterWithin(LABEL_STRINGS_WINDOW)),
    ),
)

internal object FusedLocationClientGetterFingerprint : Fingerprint(
    returnType = "Lcom/google/android/gms/location/FusedLocationProviderClient;",
    parameters = emptyList(),
    filters = listOf(checkCast("Lcom/google/android/gms/location/FusedLocationProviderClient;")),
)

internal object LocationToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf("Location(longitude=", ", latitude="),
)

internal object MomentToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf("Moment(id=", ", creationDate=", ", expirationDate="),
)

internal fun lateCheckFingerprint(momentType: String) = Fingerprint(
    returnType = "Ljava/io/Serializable;",
    filters = listOf(checkCast(momentType)),
)

internal object SendPostDelegateFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        "L", "L", "L", "I", "L", "L", "L", "Ljava/lang/String;", "Ljava/util/Set;",
        "L", "Z", "Z", "L", "L", "L", "L", "L",
    ),
    strings = listOf("SendBeRealDelegate.sendBeReal failed"),
    filters = listOf(opcode(Opcode.INSTANCE_OF)),
)

internal fun sendPostContinuationConstructionFingerprint(continuationType: String) = Fingerprint(
    filters = listOf(
        methodCall(opcode = Opcode.INVOKE_DIRECT, definingClass = continuationType, name = "<init>"),
    ),
)

internal object TimerInfoToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf("TimerInfo(momentCreatedAt=", ", momentExpiredAt="),
)
