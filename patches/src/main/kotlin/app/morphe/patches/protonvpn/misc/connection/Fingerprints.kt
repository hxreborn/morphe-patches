/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonvpn.misc.connection

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

private const val SMART_PROTOCOL_WINDOW = 8
private const val RESTORE_WINDOW = 12
private const val SMART_PROTOCOL_CONNECT = "Enable Smart protocol from notification"
private const val SMART_PROTOCOL_ACTION = "SMART_PROTOCOL_ACTION"
internal const val CONNECT_INTENT_DATA = "Lcom/protonvpn/android/redesign/recents/data/ConnectIntentData;"

internal object ConnectionManagerConnectFingerprint : Fingerprint(
    isStatic = false,
    returnType = "V",
    parameters = listOf("L", "L", "L"),
    filters = listOf(
        methodCall(definingClass = "Landroid/net/VpnService;", name = "prepare"),
        opcode(Opcode.INSTANCE_OF),
        fieldAccess(opcode = Opcode.IPUT_OBJECT, definingClass = "this"),
    ),
)

internal fun connectionDisconnectFingerprint(triggerType: String) = Fingerprint(
    classFingerprint = ConnectionManagerConnectFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(triggerType),
)

internal object SmartProtocolConnectFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            parameters = listOf(CONNECT_INTENT_DATA),
            returnType = "L",
        ),
        opcode(Opcode.NEW_INSTANCE, MatchAfterWithin(SMART_PROTOCOL_WINDOW)),
        string(SMART_PROTOCOL_CONNECT, location = MatchAfterWithin(SMART_PROTOCOL_WINDOW)),
        fieldAccess(opcode = Opcode.SGET_OBJECT, location = MatchAfterWithin(SMART_PROTOCOL_WINDOW)),
        methodCall(
            opcode = Opcode.INVOKE_DIRECT,
            name = "<init>",
            location = MatchAfterWithin(SMART_PROTOCOL_WINDOW),
        ),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            returnType = "V",
            location = MatchAfterWithin(SMART_PROTOCOL_WINDOW),
        ),
    ),
)

internal object RestoreConnectionFingerprint : Fingerprint(
    classFingerprint = ConnectionManagerConnectFingerprint,
    filters = listOf(
        opcode(Opcode.NEW_INSTANCE),
        string("Process restore: ", location = MatchAfterImmediately()),
        methodCall(
            opcode = Opcode.INVOKE_DIRECT,
            name = "<init>",
            location = MatchAfterWithin(RESTORE_WINDOW),
        ),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            definingClass = "this",
            parameters = listOf("L", "L", "L"),
            returnType = "V",
            location = MatchAfterWithin(RESTORE_WINDOW),
        ),
    ),
)

internal fun disconnectBlockingFingerprint(triggerType: String) = Fingerprint(
    classFingerprint = ConnectionManagerConnectFingerprint,
    isStatic = false,
    returnType = "Ljava/lang/Object;",
    parameters = listOf(triggerType, "L", "L"),
)

internal fun connectIntentToDataFingerprint(connectIntentType: String) = Fingerprint(
    returnType = CONNECT_INTENT_DATA,
    parameters = listOf(connectIntentType),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
)

internal object NotificationReceiverFingerprint : Fingerprint(
    name = "onReceive",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroid/content/Intent;"),
    filters = listOf(
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            definingClass = "this",
            parameters = listOf("Landroid/content/Context;", "Landroid/content/Intent;"),
            returnType = "V",
        ),
        string(SMART_PROTOCOL_ACTION),
    ),
)

internal object SaveVpnStateFingerprint : Fingerprint(
    filters = listOf(
        string("VpnStateMonitor.VPN_STATE_NAME"),
        fieldAccess(opcode = Opcode.IGET_OBJECT, type = "Ljava/lang/String;", location = MatchAfterImmediately()),
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
            returnType = "V",
            location = MatchAfterImmediately(),
        ),
    ),
)

internal object LogoutTriggerFingerprint : Fingerprint(
    name = "<clinit>",
    filters = listOf(string("log out")),
)
