/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.airbrush.misc.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

private const val SUBSCRIPTION_PERMISSION = 1L
private const val MEMBERSHIP_PERMISSION = 2L

internal const val MEMBER_STATUS_PARAMETER = "uvstatus"

internal object PermissionRestoreFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    strings = listOf("ALL_SESSION_PERMISSION_V1"),
)

internal object VipPermissionFingerprint : Fingerprint(
    classFingerprint = PermissionRestoreFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        literal(SUBSCRIPTION_PERMISSION),
        methodCall(definingClass = "this", returnType = "Z", parameters = listOf("I")),
        literal(MEMBERSHIP_PERMISSION),
        methodCall(definingClass = "this", returnType = "Z", parameters = listOf("I")),
    ),
)

internal object PurchaseStateToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf("Success(isVip=", ", isRemoteServerVip="),
)

internal object PurchaseStateConstructorFingerprint : Fingerprint(
    classFingerprint = PurchaseStateToStringFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf("Z", "Z", "L", "L", "L"),
)

internal object AdConsentFormFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;", "L"),
    filters = listOf(
        opcode(Opcode.SGET_BOOLEAN),
        opcode(Opcode.IF_NEZ, MatchAfterImmediately()),
        string("loadAndShowConsent(), !isEu"),
    ),
)

internal object VideoRequestParametersFingerprint : Fingerprint(
    name = "intercept",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("L"),
    filters = listOf(
        string(MEMBER_STATUS_PARAMETER),
        methodCall(definingClass = "Ljava/util/concurrent/ConcurrentHashMap;", name = "keys"),
        methodCall(name = "request", parameters = emptyList(), location = MatchAfterWithin(1)),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
    ),
)
