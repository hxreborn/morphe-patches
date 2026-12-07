/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.airbrush.misc.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

private const val SUBSCRIPTION_PERMISSION = 1L
private const val MEMBERSHIP_PERMISSION = 2L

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
