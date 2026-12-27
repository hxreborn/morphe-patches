/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonpass.misc.upselling

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

private const val STRING = "Ljava/lang/String;"
private const val ATTACHMENTS_STATE_PARAMETERS = 5

internal fun toStringFingerprint(text: String) = Fingerprint(
    name = "toString",
    returnType = STRING,
    strings = listOf(text),
)

internal fun toStringFingerprint(text: String, interfaceType: String) = Fingerprint(
    name = "toString",
    returnType = STRING,
    interfaces = listOf(interfaceType),
    strings = listOf(text),
)

private object UpgradeInfoFingerprint : Fingerprint(
    name = "toString",
    returnType = STRING,
    strings = listOf("UpgradeInfo(isUpgradeAvailable="),
)

internal object UpgradeInfoConstructorFingerprint : Fingerprint(
    classFingerprint = UpgradeInfoFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    filters = listOf(fieldAccess(type = "Z", opcode = Opcode.IPUT_BOOLEAN)),
)

internal object PlanLimitReachedFingerprint : Fingerprint(
    classFingerprint = UpgradeInfoFingerprint,
    returnType = "Z",
    parameters = listOf("L", "I"),
    filters = listOf(fieldAccess(type = "Z", opcode = Opcode.IGET_BOOLEAN)),
)

internal object UpgradeButtonFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("L", "L", "J", "J", "L", "L", "I", "I"),
    strings = listOf("onUpgradeClick"),
)

internal object AttachmentsStateFingerprint : Fingerprint(
    name = "toString",
    returnType = STRING,
    strings = listOf("AttachmentsState(draftAttachmentsList="),
)

internal object AttachmentsStateConstructorFingerprint : Fingerprint(
    classFingerprint = AttachmentsStateFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    custom = { method, _ -> method.parameterTypes.size == ATTACHMENTS_STATE_PARAMETERS },
)

internal fun darkWebMonitoringSectionFingerprint(stateType: String) = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("L", "L", stateType, "L", "I"),
)

internal object SentinelUpsellRowFingerprint : Fingerprint(
    filters = listOf(
        fieldAccess(type = "Z", opcode = Opcode.IGET_BOOLEAN),
        resourceLiteral(
            ResourceType.STRING,
            "security_center_home_row_sentinel_subtitle",
            location = MatchAfterImmediately(),
        ),
        methodCall(opcode = Opcode.INVOKE_STATIC_RANGE, returnType = "V"),
    ),
)

internal fun onboardingRouteFingerprint(upsellRoute: String, onboardingRoute: String) = Fingerprint(
    filters = listOf(
        fieldAccess(type = upsellRoute, opcode = Opcode.SGET_OBJECT),
        fieldAccess(type = onboardingRoute, opcode = Opcode.SGET_OBJECT, location = MatchAfterWithin(3)),
    ),
)
