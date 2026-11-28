/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.shared.misc.pepper.vendors

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patches.shared.misc.pepper.parameterIndexAnnotatedWith
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

internal const val ADVERTISING_ID_PARAMETER = "advertising_id"
internal const val IDENTITY_ENDPOINT = "https://api.rlcdn.com/api/identity/v2/"

internal object AdvertisingIdRequestFingerprint : Fingerprint(
    custom = { method, _ -> method.parameterIndexAnnotatedWith(ADVERTISING_ID_PARAMETER) >= 0 },
)

internal object IdentityEndpointFingerprint : Fingerprint(
    strings = listOf(IDENTITY_ENDPOINT),
)

internal object ConsentServiceInitializerFingerprint : Fingerprint(
    name = "<clinit>",
    strings = listOf("cBl03wBXG", "SJKM9Ns_ibQ", "Mp0TG-j8k", "XJGT8f-58"),
)

internal fun consentedServicesFingerprint(advertisingService: () -> FieldReference) = Fingerprint(
    parameters = listOf("Lcom/usercentrics/sdk/UsercentricsConsentUserResponse;", "L"),
    filters = listOf(
        methodCall(smali = "Lcom/usercentrics/sdk/UsercentricsConsentUserResponse;->getConsents()Ljava/util/List;"),
        methodCall(smali = "Ljava/lang/Boolean;->booleanValue()Z"),
        opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately()),
        fieldAccess(advertisingService, listOf(Opcode.SGET_OBJECT)),
    ),
)

internal fun advertisingInitializerFingerprint(definingClass: String, name: String) = Fingerprint(
    definingClass = definingClass,
    name = name,
    isStatic = true,
    returnType = "V",
)

internal fun advertisingServiceAdditionFingerprint(advertisingService: () -> FieldReference) = Fingerprint(
    filters = listOf(
        fieldAccess(advertisingService, listOf(Opcode.SGET_OBJECT)),
        opcode(Opcode.INVOKE_STATIC, location = MatchAfterImmediately()),
        opcode(Opcode.MOVE_RESULT_OBJECT, location = MatchAfterImmediately()),
    ),
)
