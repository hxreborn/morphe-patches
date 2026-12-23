/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.chat.newchatswipe

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val CLICK_ACTION_WINDOW = 12

private const val FILL_WIDTH_AND_HEIGHT = 3

internal object MessageListFingerprint : Fingerprint(
    isStatic = true,
    returnType = "V",
    filters = listOf(
        string(
            "com.deepseek.chat.ui.pages.chat.session.views.ChatMessageList (ChatMessageList.kt:",
            StringComparisonType.STARTS_WITH,
        ),
    ),
)

internal object MessageListWidthFingerprint : Fingerprint(
    filters = listOf(
        string("chat_message_list"),
        methodCall(opcode = Opcode.INVOKE_STATIC, parameters = listOf("L", "F"), returnType = "L"),
    ),
)

internal fun fillMaxSizeFingerprint(fillMaxWidth: MethodReference) = Fingerprint(
    definingClass = fillMaxWidth.definingClass,
    isStatic = true,
    returnType = fillMaxWidth.returnType,
    parameters = fillMaxWidth.parameterTypes.map { it.toString() },
    filters = listOf(
        opcode(Opcode.NEW_INSTANCE),
        literal(FILL_WIDTH_AND_HEIGHT, location = MatchAfterImmediately()),
    ),
)

internal object SelectionBarFingerprint : Fingerprint(
    isStatic = true,
    returnType = "V",
    filters = listOf(
        string(
            "com.deepseek.chat.ui.pages.chat.share.SelectionTopBar (SelectionTopBar.kt:",
            StringComparisonType.STARTS_WITH,
        ),
    ),
)

internal object NewChatButtonFingerprint : Fingerprint(
    isStatic = true,
    returnType = "V",
    filters = listOf(
        string("com.deepseek.chat.ui.pages.chat.views.topbar.Actions (", StringComparisonType.STARTS_WITH),
        string("chat_new"),
        opcode(Opcode.NEW_INSTANCE),
        opcode(Opcode.CHECK_CAST, MatchAfterWithin(CLICK_ACTION_WINDOW)),
    ),
)

internal fun distanceToListEndFingerprint(listStateType: String) = Fingerprint(
    isStatic = true,
    returnType = "F",
    parameters = listOf(listStateType),
    filters = listOf(
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, definingClass = listStateType, parameters = emptyList()),
        methodCall(opcode = Opcode.INVOKE_INTERFACE, parameters = emptyList(), returnType = "Ljava/util/List;"),
        opcode(Opcode.SUB_INT_2ADDR),
        methodCall(
            opcode = Opcode.INVOKE_INTERFACE,
            parameters = emptyList(),
            returnType = "I",
            location = MatchAfterImmediately(),
        ),
    ),
)

internal fun applyListLayoutFingerprint(listStateType: String) = Fingerprint(
    definingClass = listStateType,
    returnType = "V",
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_BOOLEAN),
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = listStateType,
            location = MatchAfterImmediately(),
        ),
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            definingClass = "Ljava/lang/Boolean;",
            name = "valueOf",
            location = MatchAfterImmediately(),
        ),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            parameters = listOf("Ljava/lang/Object;"),
            returnType = "V",
            location = MatchAfterImmediately(),
        ),
        string("scrollOffset should be non-negative"),
    ),
)

internal fun booleanStateReaderFingerprint(state: FieldReference) = Fingerprint(
    definingClass = state.definingClass,
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = state.definingClass,
            name = state.name,
            type = state.type,
        ),
    ),
)

internal fun listScrollFingerprint(listStateType: String, priorityType: String) = Fingerprint(
    definingClass = listStateType,
    returnType = "Ljava/lang/Object;",
    parameters = listOf(priorityType, "L", "L"),
    isStatic = false,
)

internal object ScrollPriorityFingerprint : Fingerprint(
    name = "<clinit>",
    filters = listOf(
        string("UserInput"),
        fieldAccess(opcode = Opcode.SPUT_OBJECT),
        string("PreventUserInput"),
    ),
)
