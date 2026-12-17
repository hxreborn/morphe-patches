/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonmail.misc.scheduleddeletion

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchBeforeAnywhere
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

internal const val MAIL_UNIFFI_CLASS = "Luniffi/mail_uniffi/Mail_uniffiKt;"
private const val MAILBOX_CLASS = "Luniffi/mail_uniffi/Mailbox;"
private const val ID_CLASS = "Luniffi/mail_uniffi/Id;"
internal object NewMailboxFingerprint : Fingerprint(
    filters = listOf(
        methodCall(
            "$MAIL_UNIFFI_CLASS->newMailbox(Luniffi/mail_uniffi/MailUserSession;$ID_CLASS)" +
                "Luniffi/mail_uniffi/NewMailboxResult;",
        ),
        opcode(Opcode.MOVE_RESULT_OBJECT, location = MatchAfterImmediately()),
    ),
)

internal object ScrollMessagesForLabelFingerprint : Fingerprint(
    definingClass = MAIL_UNIFFI_CLASS,
    name = "scrollMessagesForLabel",
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        MAILBOX_CLASS, ID_CLASS, "Luniffi/mail_uniffi/MessageScrollerLiveQueryCallback;", "L",
    ),
)

internal object ScrollConversationsForLabelFingerprint : Fingerprint(
    definingClass = MAIL_UNIFFI_CLASS,
    name = "scrollConversationsForLabel",
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        MAILBOX_CLASS, ID_CLASS, "Luniffi/mail_uniffi/ConversationScrollerLiveQueryCallback;", "L",
    ),
)

internal object AutoDeleteBannerTextFingerprint : Fingerprint(
    filters = listOf(
        resourceLiteral(
            ResourceType.STRING,
            "mailbox_action_auto_delete_on_clear_trash_spam_banner_text",
        ),
        fieldAccess(opcode = Opcode.IGET_BOOLEAN, location = MatchBeforeAnywhere()),
    ),
)

internal object StartBackgroundExecutionFingerprint : Fingerprint(
    definingClass = "Luniffi/mail_uniffi/MailSession;",
    name = "startBackgroundExecution",
    returnType = "Luniffi/mail_uniffi/MailSessionStartBackgroundExecutionResult;",
    parameters = listOf("Luniffi/mail_uniffi/BackgroundExecutionCallback;"),
)
