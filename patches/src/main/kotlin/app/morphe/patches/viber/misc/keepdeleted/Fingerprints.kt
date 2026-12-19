/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.viber.misc.keepdeleted

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import app.morphe.patches.viber.shared.EDIT_INFO
import app.morphe.patches.viber.shared.MESSAGE_ENTITY
import app.morphe.patches.viber.shared.hasDeletedMessageHandlerParameters
import com.android.tools.smali.dexlib2.Opcode

private const val SILENT_DELETED_MESSAGE_MIME = 1007
private const val TOKEN_FIELD_WINDOW = 3

internal object KeepDeletedMessageFingerprint : Fingerprint(
    returnType = "V",
    custom = { method, _ -> hasDeletedMessageHandlerParameters(method) },
    filters = listOf(
        methodCall(parameters = listOf("J"), returnType = MESSAGE_ENTITY),
        opcode(Opcode.MOVE_RESULT_OBJECT, location = MatchAfterImmediately()),
        string("message_deleted/"),
        methodCall(parameters = listOf(MESSAGE_ENTITY), returnType = "Z"),
    ),
)

internal object KeepSilentDeletedMessageFingerprint : Fingerprint(
    classFingerprint = KeepDeletedMessageFingerprint,
    returnType = "V",
    parameters = listOf("J", "Z"),
    filters = listOf(
        methodCall(parameters = listOf("J"), returnType = MESSAGE_ENTITY),
        opcode(Opcode.MOVE_RESULT_OBJECT, location = MatchAfterImmediately()),
        literal(SILENT_DELETED_MESSAGE_MIME),
        opcode(Opcode.IF_EQ, location = MatchAfterImmediately()),
        methodCall(definingClass = MESSAGE_ENTITY, name = "hasAnyStatus", parameters = listOf("[I"), returnType = "Z"),
    ),
)

internal object EditedLabelBinderFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        fieldAccess(opcode = Opcode.IPUT_OBJECT),
        fieldAccess(opcode = Opcode.IGET_OBJECT),
        methodCall(definingClass = EDIT_INFO, name = "isSilent"),
        fieldAccess(opcode = Opcode.IGET_OBJECT),
        methodCall(opcode = Opcode.INVOKE_STATIC, parameters = listOf("Landroid/view/View;", "Z"), returnType = "V", location = MatchAfterImmediately()),
    ),
)

internal fun messageTokenFieldFingerprint(messageType: String? = null) = Fingerprint(
    definingClass = messageType,
    returnType = "Ljava/lang/String;",
    parameters = listOf("Z"),
    filters = listOf(
        string(", conversationType="),
        string(", token="),
        fieldAccess(opcode = Opcode.IGET_WIDE, location = MatchAfterWithin(TOKEN_FIELD_WINDOW)),
    ),
)
