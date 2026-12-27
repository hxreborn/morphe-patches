/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.layout.avatar

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.string
import app.morphe.patches.deepseek.shared.composableKey
import com.android.tools.smali.dexlib2.Opcode

private const val BOOLEAN_READ_WINDOW = 20

private const val SIZE_CALL_WINDOW = 6

private const val ICON_CALL_WINDOW = 40

private const val CONSTRUCTOR_ENTRY_WINDOW = 6

internal object AssistantMessageCellFingerprint : Fingerprint(
    isStatic = true,
    returnType = "V",
    filters = listOf(
        composableKey(-0x343a975b),
        string("kv_remote_settings_id_hide_assistant_avatar"),
        methodCall(
            definingClass = "Ljava/lang/Boolean;",
            name = "booleanValue",
            parameters = emptyList(),
            returnType = "Z",
            location = MatchAfterWithin(BOOLEAN_READ_WINDOW),
        ),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
    ),
)

internal object AssistantIconFingerprint : Fingerprint(
    isStatic = true,
    returnType = "V",
    parameters = listOf("L", "L", "I"),
    filters = listOf(
        composableKey(0x1795ddbe),
        resourceLiteral(ResourceType.DRAWABLE, "assistant_message_avatar"),
        methodCall(
            parameters = listOf("L", "F"),
            returnType = "L",
            opcode = Opcode.INVOKE_STATIC,
            location = MatchAfterWithin(SIZE_CALL_WINDOW),
        ),
        methodCall(
            parameters = listOf("L", "Ljava/lang/String;", "L", "J", "L", "I", "I"),
            returnType = "V",
            opcode = Opcode.INVOKE_STATIC_RANGE,
            location = MatchAfterWithin(ICON_CALL_WINDOW),
        ),
    ),
)

internal object CoilAsyncImageFingerprint : Fingerprint(
    isStatic = true,
    returnType = "V",
    parameters = listOf("Ljava/lang/Object;", "L", "L", "L", "L", "L", "I", "I"),
    filters = listOf(
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            parameters = listOf("Landroid/content/Context;"),
            returnType = "L",
        ),
        methodCall(
            opcode = Opcode.INVOKE_STATIC_RANGE,
            parameters = listOf(
                "Ljava/lang/Object;", "Ljava/lang/String;", "L", "L", "L", "L", "L", "L", "L", "I", "I", "I",
            ),
            returnType = "V",
        ),
    ),
)

internal object ContentScaleCropFingerprint : Fingerprint(
    name = "<clinit>",
    isStatic = true,
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        literal(0),
        methodCall(
            name = "<init>",
            returnType = "V",
            opcode = Opcode.INVOKE_DIRECT,
            location = MatchAfterImmediately(),
        ),
        fieldAccess(opcode = Opcode.SPUT_OBJECT, location = MatchAfterImmediately()),
        literal(3, location = MatchAfterWithin(CONSTRUCTOR_ENTRY_WINDOW)),
        literal(2, location = MatchAfterWithin(CONSTRUCTOR_ENTRY_WINDOW)),
        literal(4, location = MatchAfterWithin(CONSTRUCTOR_ENTRY_WINDOW)),
    ),
)
