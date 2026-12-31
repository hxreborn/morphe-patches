/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.imo.misc.deleted

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val CHAT_IDENTITY = "Lcom/imo/android/imoim/im/domain/ChatIdentity;"

internal const val TIMESTAMP_GETTER = "getTimestamp"

private const val MESSAGE_LOOKUP_DISTANCE = 4

internal object ApplySenderDeletionFingerprint : Fingerprint(
    name = "call",
    returnType = "Ljava/lang/Object;",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(definingClass = CHAT_IDENTITY, type = "Ljava/lang/String;", opcode = Opcode.IGET_OBJECT),
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            parameters = listOf("J", "Ljava/lang/String;"),
            location = MatchAfterWithin(MESSAGE_LOOKUP_DISTANCE),
        ),
        opcode(Opcode.CHECK_CAST, MatchAfterWithin(MESSAGE_LOOKUP_DISTANCE)),
        opcode(Opcode.IF_EQZ, MatchAfterImmediately()),
        fieldAccess(opcode = Opcode.IGET_OBJECT, location = MatchAfterImmediately()),
    ),
)

internal object SenderDeletionAppliedFingerprint : Fingerprint(
    name = "onChanged",
    filters = listOf(
        string("mark message deleted failed:"),
        methodCall(returnType = "Ljava/lang/Object;", parameters = emptyList()),
        opcode(Opcode.CHECK_CAST, MatchAfterWithin(2)),
        methodCall(returnType = "V", parameters = listOf("Ljava/lang/String;", CHAT_IDENTITY, "L", "Z", "Z")),
        opcode(Opcode.IF_EQZ, MatchAfterImmediately()),
    ),
)

internal object MessageDirectionFingerprint : Fingerprint(
    name = "<clinit>",
    filters = listOf(string("SENT"), string("RECEIVED")),
    custom = { _, classDef -> classDef.superclass == "Ljava/lang/Enum;" },
)

internal object ClockTimeFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf("J"),
    filters = listOf(
        literal(1),
        methodCall(
            definingClass = "Landroid/text/format/DateUtils;",
            name = "formatDateTime",
            location = MatchAfterImmediately(),
        ),
    ),
)

internal fun messageTimeLabelFingerprint(clockTime: MethodReference) = Fingerprint(
    filters = listOf(
        methodCall(name = TIMESTAMP_GETTER, returnType = "J"),
        opcode(Opcode.MOVE_RESULT_WIDE, MatchAfterImmediately()),
        methodCall(clockTime, MatchAfterImmediately()),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        methodCall(
            definingClass = "Landroid/widget/TextView;",
            name = "setText",
            location = MatchAfterImmediately(),
        ),
    ),
)
