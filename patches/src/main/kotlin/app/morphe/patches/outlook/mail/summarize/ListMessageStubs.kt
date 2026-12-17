/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.outlook.mail.summarize

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.replaceStub
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val OBJECT = "Ljava/lang/Object;"
private const val STRING = "Ljava/lang/String;"
private const val LIST_MESSAGE = "Lapp/hxreborn/extension/outlook/summarize/ListMessage;"
private const val COLLECTION = "Ljava/util/Collection;"
private const val MAIL_TRIAGE_HOST = "Lcom/microsoft/office/outlook/mail/actions/MailTriageActionHost;"
private const val DYNAMIC_ACTION_BAR_HOST = "Lcom/microsoft/office/outlook/platform/sdk/host/DynamicActionBarActionHost;"
private const val ACTION_TARGET = "Lcom/microsoft/office/outlook/mail/actions/ActionTarget;"
private const val LIST_SELECTION_TARGET = "MessageListSelectionMode"
private const val SELECTION_STATE = "Lcom/microsoft/office/outlook/mail/SelectionUiState;"
private const val SELECTED_CONVERSATION =
    "Lcom/microsoft/office/outlook/olmcore/model/interfaces/ConversationActionStateMetadata;"
private const val CONVERSATION_IDS = "Lcom/microsoft/office/outlook/olmcore/model/interfaces/ConversationIdBundle;"
private const val MESSAGE_ID = "Lcom/microsoft/office/outlook/olmcore/model/interfaces/MessageId;"
private const val GROUP_ID = "Lcom/microsoft/office/outlook/olmcore/model/interfaces/GroupId;"
private const val MAIL_MANAGER = "Lcom/microsoft/office/outlook/olmcore/managers/interfaces/MailManager;"
private const val BODY_LOAD_FAILURE = "Lcom/microsoft/office/outlook/olmcore/cache/render/LoadMessageBodyException;"

internal fun noArgumentMethod(type: String, name: String) =
    classDefBy(type).methods.singleOrNull { it.name == name && it.parameterTypes.isEmpty() }
        ?: throw PatchException("$type has no $name()")

internal fun returnSelectionOfState(stateFlowType: String) =
    """
        invoke-interface { v0 }, ${hostGetter(stateFlowType, "getValue", OBJECT)}
        move-result-object v0
        instance-of v1, v0, $SELECTION_STATE
        if-eqz v1, :none
        check-cast v0, $SELECTION_STATE
        invoke-virtual { v0 }, ${hostGetter(SELECTION_STATE, "getSelection", COLLECTION)}
        move-result-object v0
        return-object v0
        :none
        const/4 v0, 0x0
        return-object v0
    """

internal fun MutableClass.replaceListSelectionStub() {
    val conversationState = noArgumentMethod(MAIL_TRIAGE_HOST, "getConversationState")
    classDefBy(ACTION_TARGET).fields.singleOrNull { it.name == LIST_SELECTION_TARGET && it.type == ACTION_TARGET }
        ?: throw PatchException("$ACTION_TARGET has no $LIST_SELECTION_TARGET")
    replaceStub(
        "listSelection",
        3,
        """
            instance-of v0, p0, $MAIL_TRIAGE_HOST
            if-eqz v0, :none
            check-cast p0, $MAIL_TRIAGE_HOST
            invoke-interface { p0 }, ${hostGetter(DYNAMIC_ACTION_BAR_HOST, "getActionTarget", ACTION_TARGET)}
            move-result-object v0
            sget-object v1, $ACTION_TARGET->$LIST_SELECTION_TARGET:$ACTION_TARGET
            if-ne v0, v1, :none
            invoke-interface { p0 }, ${descriptor(conversationState)}
            move-result-object v0
            if-eqz v0, :none
            ${returnSelectionOfState(conversationState.returnType)}
        """,
    )
}

internal fun fillListMessage() = mutableClassDefBy(LIST_MESSAGE).apply {
    val entryPoint = MailEntryPointFingerprint.instructionMatches.first().instruction
        .getReference<MethodReference>()!!
    val entryPoints = hostMethod(
        entryPoint.definingClass,
        entryPoint.name,
        entryPoint.parameterTypes.joinToString(""),
        entryPoint.returnType,
    )
    replaceStub(
        "hostMailManager",
        3,
        """
            const-class v0, $MAIL_ENTRY_POINT
            invoke-static { p0, v0 }, $entryPoints
            move-result-object v0
            check-cast v0, $MAIL_ENTRY_POINT
            invoke-interface { v0 }, ${hostMethod(MAIL_ENTRY_POINT, "mailManager", "", MAIL_MANAGER)}
            move-result-object v0
            return-object v0
        """,
    )
    replaceStub(
        "hostMessageId",
        2,
        """
            check-cast p0, $SELECTED_CONVERSATION
            invoke-interface { p0 }, ${hostGetter(SELECTED_CONVERSATION, "getIdBundle", CONVERSATION_IDS)}
            move-result-object v0
            if-eqz v0, :none
            invoke-interface { v0 }, ${hostGetter(CONVERSATION_IDS, "getLatestMessageId", MESSAGE_ID)}
            move-result-object p0
            if-nez p0, :found
            invoke-interface { v0 }, ${hostGetter(CONVERSATION_IDS, "getMessageId", MESSAGE_ID)}
            move-result-object p0
            :found
            return-object p0
            :none
            const/4 v0, 0x0
            return-object v0
        """,
    )
    replaceStub(
        "hostMessage",
        3,
        """
            check-cast p0, $MAIL_MANAGER
            check-cast p1, $MESSAGE_ID
            invoke-interface { p0, p1 }, ${hostMethod(MAIL_MANAGER, "messageWithID", MESSAGE_ID, MESSAGE)}
            move-result-object v0
            return-object v0
        """,
    )
    replaceStub(
        "hostFetchBody",
        4,
        """
            check-cast p0, $MAIL_MANAGER
            check-cast p1, $MESSAGE_ID
            check-cast p2, $MESSAGE
            const/4 v0, 0x0
            :try_start
            invoke-interface { p0, p1, v0, p2 }, ${hostMethod(MAIL_MANAGER, "fetchTrimmedBody", "$MESSAGE_ID$GROUP_ID$MESSAGE", STRING)}
            move-result-object v0
            :try_end
            .catch $BODY_LOAD_FAILURE {:try_start .. :try_end} :failed
            return-object v0
            :failed
            const/4 v0, 0x0
            return-object v0
        """,
    )
}
