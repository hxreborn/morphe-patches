/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.outlook.mail.notifications

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

private const val MESSAGE_NOTIFICATION_CLASS = "Lcom/microsoft/office/outlook/MessageNotification;"

internal object SwipedMessageNotificationFingerprint : Fingerprint(
    definingClass = "Lcom/microsoft/office/outlook/notification/NotificationsActionReceiver;",
    name = "onMAMReceive",
    returnType = "V",
    filters = listOf(
        string("com.microsoft.office.outlook.action.REMOVE_MESSAGE_NOTIFICATION"),
        methodCall(
            name = "serializeInto",
            parameters = listOf(
                "Lcom/microsoft/office/outlook/olmcore/model/interfaces/AccountId;",
                "Ljava/lang/Object;",
                "Ljava/lang/String;",
            ),
        ),
        string("com.microsoft.office.outlook.extra.NOTIFICATION_MESSAGE_ID"),
        methodCall(definingClass = "Landroid/content/Intent;", name = "getParcelableExtra"),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        opcode(Opcode.CHECK_CAST, MatchAfterImmediately()),
        opcode(Opcode.IF_EQZ, MatchAfterImmediately()),
    ),
)

internal object ShouldShowNotificationFingerprint : Fingerprint(
    definingClass = "Lcom/microsoft/office/outlook/utils/NotificationUpdater;",
    name = "shouldShowNotification",
    isStatic = false,
    returnType = "Z",
    parameters = listOf(MESSAGE_NOTIFICATION_CLASS),
)

internal object NotificationAccountIdFingerprint : Fingerprint(
    definingClass = MESSAGE_NOTIFICATION_CLASS,
    name = "getAccountId",
    parameters = emptyList(),
)

internal object NotificationMessageIdFingerprint : Fingerprint(
    definingClass = MESSAGE_NOTIFICATION_CLASS,
    name = "getMessageNotificationId",
    parameters = emptyList(),
)
