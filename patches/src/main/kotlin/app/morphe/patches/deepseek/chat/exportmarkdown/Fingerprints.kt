/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.chat.exportmarkdown

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patches.deepseek.chat.menu.ChatSessionFingerprint
import app.morphe.patches.deepseek.chat.menu.MessageTextFingerprint
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

private const val SESSION_MESSAGES_INSTRUCTION_COUNT = 11

private const val GETTER_WINDOW = 3

private fun messageGetter(returnType: String) = methodCall(
    opcode = Opcode.INVOKE_VIRTUAL,
    returnType = returnType,
    parameters = emptyList(),
    location = MatchAfterWithin(GETTER_WINDOW),
)

internal object SessionMessagesFingerprint : Fingerprint(
    definingClass = { ChatSessionFingerprint.originalClassDef.type },
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(
        opcode(Opcode.IGET_OBJECT),
        opcode(Opcode.INVOKE_VIRTUAL, MatchAfterImmediately()),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        opcode(Opcode.CHECK_CAST, MatchAfterImmediately()),
        opcode(Opcode.INSTANCE_OF, MatchAfterImmediately()),
        opcode(Opcode.IF_EQZ, MatchAfterImmediately()),
        opcode(Opcode.CHECK_CAST, MatchAfterImmediately()),
        opcode(Opcode.IGET_OBJECT, MatchAfterImmediately()),
        opcode(Opcode.RETURN_OBJECT, MatchAfterImmediately()),
        opcode(Opcode.CONST_4, MatchAfterImmediately()),
        opcode(Opcode.RETURN_OBJECT, MatchAfterImmediately()),
    ),
    custom = { method, _ -> method.implementation?.instructions?.count() == SESSION_MESSAGES_INSTRUCTION_COUNT },
)

internal object MessageRecordFingerprint : Fingerprint(
    definingClass = { MessageTextFingerprint.classDef.type },
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, returnType = "I", parameters = emptyList()),
        messageGetter("Ljava/lang/Integer;"),
        messageGetter("Ljava/lang/String;"),
        messageGetter("Ljava/lang/String;"),
        messageGetter("D"),
    ),
)
