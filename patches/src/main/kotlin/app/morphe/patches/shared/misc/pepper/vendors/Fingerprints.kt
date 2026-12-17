/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.pepper.vendors

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import app.morphe.patches.shared.misc.pepper.parameterIndexAnnotatedWith
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

internal const val ADVERTISING_ID_PARAMETER = "advertising_id"
internal const val IDENTITY_ENDPOINT = "https://api.rlcdn.com/api/identity/v2/"
internal const val CONSENT_LOGGING_ENDPOINT = "https://consent-api.service.consent.usercentrics.eu"
internal const val CONSENT_LOGGING_ENDPOINT_EU = "https://consent-api.service.consent.eu1.usercentrics.eu"

private const val STRING = "Ljava/lang/String;"
private const val FIELD_READ_WINDOW = 3

internal object AdvertisingIdRequestFingerprint : Fingerprint(
    custom = { method, _ -> method.parameterIndexAnnotatedWith(ADVERTISING_ID_PARAMETER) >= 0 },
)

internal object IdentityEndpointFingerprint : Fingerprint(
    strings = listOf(IDENTITY_ENDPOINT),
)

internal object ConsentLoggingEndpointFingerprint : Fingerprint(
    strings = listOf(CONSENT_LOGGING_ENDPOINT),
)

internal object UsercentricsServiceModelFingerprint : Fingerprint(
    name = "toString",
    returnType = STRING,
    parameters = emptyList(),
    filters = listOf(
        string("LegacyService(dataCollected="),
        string(", name="),
        fieldAccess(type = STRING, opcode = Opcode.IGET_OBJECT, location = MatchAfterWithin(FIELD_READ_WINDOW)),
        string(", processorId="),
        fieldAccess(opcode = Opcode.IGET_BOOLEAN, location = MatchAfterWithin(FIELD_READ_WINDOW)),
    ),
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
