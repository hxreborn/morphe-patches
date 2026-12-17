/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonvpn.misc.pause

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

private const val CONNECT_CARD_BUTTON_TAG = "connectCardButton"
private const val DISCONNECT_BUTTON_WINDOW = 15
private const val CONNECT_BUTTON_WINDOW = 30
private const val CHANGE_SERVER_SPACER_WINDOW = 30
private const val SPACER_CALL_WINDOW = 4
private const val SMART_PROTOCOL_WINDOW = 8
private const val CONNECTION_CARD_TRIGGER = "connection card"
private const val SMART_PROTOCOL_CONNECT = "Enable Smart protocol from notification"
private const val SMART_PROTOCOL_ACTION = "SMART_PROTOCOL_ACTION"
private const val UNKNOWN_STATE_POLICY = "Only known types of MutableState's SnapshotMutationPolicy are supported"
internal const val CONNECT_INTENT_DATA = "Lcom/protonvpn/android/redesign/recents/data/ConnectIntentData;"
internal const val POINTER_INPUT_HANDLER = "Landroidx/compose/ui/input/pointer/PointerInputEventHandler;"

internal object ConnectionCardButtonsFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        string(CONNECT_CARD_BUTTON_TAG),
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            parameters = listOf("L", "Ljava/lang/String;"),
            returnType = "L",
            location = MatchAfterImmediately(),
        ),
        methodCall(
            opcode = Opcode.INVOKE_STATIC_RANGE,
            returnType = "V",
            location = MatchAfterWithin(DISCONNECT_BUTTON_WINDOW),
        ),
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            parameters = listOf("L", "I"),
            returnType = "Ljava/lang/String;",
            location = MatchAfterWithin(CONNECT_BUTTON_WINDOW),
        ),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            parameters = listOf("L", "F"),
            returnType = "L",
            location = MatchAfterWithin(CHANGE_SERVER_SPACER_WINDOW),
        ),
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            parameters = listOf("L", "L"),
            returnType = "V",
            location = MatchAfterWithin(SPACER_CALL_WINDOW),
        ),
    ),
)

internal object ConnectionManagerConnectFingerprint : Fingerprint(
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

internal object ConnectionCardTriggerFingerprint : Fingerprint(
    name = "<clinit>",
    filters = listOf(
        string(CONNECTION_CARD_TRIGGER),
        methodCall(
            opcode = Opcode.INVOKE_DIRECT,
            name = "<init>",
            parameters = listOf("L", "Ljava/lang/String;", "Z"),
            location = MatchAfterWithin(SPACER_CALL_WINDOW),
        ),
        fieldAccess(opcode = Opcode.SPUT_OBJECT, definingClass = "this", location = MatchAfterWithin(SPACER_CALL_WINDOW)),
    ),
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

internal object SnapshotStateParcelFingerprint : Fingerprint(
    name = "writeToParcel",
    returnType = "V",
    parameters = listOf("Landroid/os/Parcel;", "I"),
    filters = listOf(
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            definingClass = "this",
            parameters = emptyList(),
            returnType = "Ljava/lang/Object;",
        ),
        fieldAccess(opcode = Opcode.SGET_OBJECT),
        string(UNKNOWN_STATE_POLICY),
    ),
)

internal object SnapshotStateConstructorFingerprint : Fingerprint(
    classFingerprint = SnapshotStateParcelFingerprint,
    name = "<init>",
    parameters = listOf("Ljava/lang/Object;", "L"),
)

internal object SnapshotStateSetValueFingerprint : Fingerprint(
    classFingerprint = SnapshotStateParcelFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Ljava/lang/Object;"),
)

internal object PointerInputModifierFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "L",
    parameters = listOf("L", "Ljava/lang/Object;", POINTER_INPUT_HANDLER),
)
