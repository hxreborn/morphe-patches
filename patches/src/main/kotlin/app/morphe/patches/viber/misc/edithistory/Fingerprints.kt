/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.viber.misc.edithistory

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patches.viber.shared.EDIT_INFO
import app.morphe.patches.viber.shared.MESSAGE_ENTITY
import com.android.tools.smali.dexlib2.Opcode

internal const val MESSAGE_INFO_TITLE = "message_info_title"
private const val MSG_INFO = "Lcom/viber/voip/flatbuffers/model/msginfo/MsgInfo;"
private const val EDIT_TOKEN_WRITE_WINDOW = 2
private const val MENU_REGISTRATION_WINDOW = 3

internal object EditApplyFingerprint : Fingerprint(
    filters = listOf(
        methodCall(definingClass = MESSAGE_ENTITY, name = "isEditMessage"),
        methodCall(definingClass = EDIT_INFO, name = "getToken"),
        methodCall(parameters = listOf("J"), returnType = MESSAGE_ENTITY),
        methodCall(definingClass = EDIT_INFO, name = "getEditedWithToken"),
        methodCall(definingClass = MESSAGE_ENTITY, name = "removeExtraFlag"),
        methodCall(definingClass = MSG_INFO, name = "getTranslationInfo", location = MatchAfterImmediately()),
        methodCall(definingClass = MESSAGE_ENTITY, name = "getMessageToken"),
        methodCall(
            definingClass = EDIT_INFO,
            name = "setEditedWithToken",
            location = MatchAfterWithin(EDIT_TOKEN_WRITE_WINDOW),
        ),
    ),
)

internal object EditInfoReadFingerprint : Fingerprint(
    definingClass = MESSAGE_ENTITY,
    name = "isEditMessage",
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        methodCall(definingClass = MESSAGE_ENTITY, name = "getMsgInfoUnit"),
        methodCall(parameters = emptyList(), returnType = MSG_INFO),
        methodCall(definingClass = MSG_INFO, name = "getEdit"),
    ),
)

internal object MessageMenuFingerprint : Fingerprint(
    name = "<init>",
    filters = listOf(
        resourceLiteral(ResourceType.ID, "menu_view_message_info"),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            definingClass = "this",
            returnType = "V",
            location = MatchAfterWithin(MENU_REGISTRATION_WINDOW),
        ),
    ),
)

internal object MessageInfoMenuItemFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        resourceLiteral(ResourceType.STRING, MESSAGE_INFO_TITLE),
        resourceLiteral(ResourceType.DRAWABLE, "context_menu_info"),
        methodCall(parameters = listOf("I", "I"), returnType = "Landroid/text/SpannableString;"),
        fieldAccess(opcode = Opcode.IGET_OBJECT),
        resourceLiteral(ResourceType.ID, "menu_view_message_info"),
        fieldAccess(opcode = Opcode.IGET, type = "I"),
        methodCall(parameters = listOf("I", "I", "Ljava/lang/CharSequence;")),
    ),
)

internal object MessageMenuClickFingerprint : Fingerprint(
    classFingerprint = MessageMenuFingerprint,
    isStatic = false,
    returnType = "Z",
    parameters = listOf("I"),
    filters = listOf(
        methodCall(
            parameters = listOf("I"),
            returnType = "Z",
            opcodes = listOf(Opcode.INVOKE_SUPER, Opcode.INVOKE_SUPER_RANGE),
        ),
    ),
)
