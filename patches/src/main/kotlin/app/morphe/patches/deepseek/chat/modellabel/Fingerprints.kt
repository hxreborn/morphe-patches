/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.chat.modellabel

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patches.deepseek.shared.SerialDescriptorFingerprint
import app.morphe.patches.deepseek.shared.composableKey
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val CONTENT_CALL_WINDOW = 2

internal object ReplyStartedDescriptorFingerprint : SerialDescriptorFingerprint(
    "com.deepseek.chat.domain.chat.model.completion.event.ChatCompletionReadyEventData",
)

internal object ReplyStartedDecoderFingerprint : Fingerprint(
    classFingerprint = ReplyStartedDescriptorFingerprint,
    returnType = "Ljava/lang/Object;",
    parameters = listOf("L"),
    filters = listOf(
        methodCall(
            name = "<init>",
            parameters = listOf(
                "I", "Ljava/lang/Integer;", "Ljava/lang/Integer;", "Ljava/lang/String;", "Ljava/lang/String;",
            ),
            returnType = "V",
        ),
    ),
)

internal class ReplyStartedFingerprint(replyId: FieldReference, modelType: FieldReference, chatType: String) : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf(replyId.definingClass, "L"),
    filters = listOf(
        fieldAccess(replyId, Opcode.IGET_OBJECT),
        fieldAccess(modelType, Opcode.IGET_OBJECT, MatchAfterImmediately()),
        fieldAccess(
            definingClass = "this",
            type = chatType,
            opcode = Opcode.IGET_OBJECT,
            location = MatchAfterImmediately(),
        ),
        methodCall(
            definingClass = chatType,
            opcode = Opcode.INVOKE_VIRTUAL,
            parameters = listOf("Ljava/lang/String;"),
            returnType = "V",
        ),
    ),
)

internal object ReplyContentFingerprint : Fingerprint(
    isStatic = false,
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;"),
    filters = listOf(
        fieldAccess(definingClass = "this", opcode = Opcode.IGET_OBJECT),
        fieldAccess(type = "Ljava/lang/String;", opcode = Opcode.IGET_OBJECT, location = MatchAfterImmediately()),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            parameters = emptyList(),
            returnType = "I",
            location = MatchAfterImmediately(),
        ),
        composableKey(0x42281481),
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            parameters = listOf("I", "L", "L"),
            returnType = "L",
            location = MatchAfterImmediately(),
        ),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            parameters = listOf("L", "L", "L", "I"),
            returnType = "V",
            location = MatchAfterWithin(CONTENT_CALL_WINDOW),
        ),
    ),
)

internal object ModelDisplayNameFingerprint : Fingerprint(
    isStatic = true,
    returnType = "Ljava/lang/String;",
    parameters = listOf("L", "L"),
    filters = listOf(
        composableKey(0x57f3f587),
        methodCall(parameters = listOf("I"), returnType = "V", location = MatchAfterImmediately()),
        resourceLiteral(ResourceType.STRING, "default_model_name"),
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, parameters = listOf("Z"), returnType = "V"),
    ),
)

internal object ToolStatusTextFingerprint : Fingerprint(
    isStatic = true,
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "L", "L", "I"),
    filters = listOf(
        composableKey(-0x64a8b0c9),
        methodCall(parameters = listOf("I"), returnType = "L", location = MatchAfterImmediately()),
    ),
)
