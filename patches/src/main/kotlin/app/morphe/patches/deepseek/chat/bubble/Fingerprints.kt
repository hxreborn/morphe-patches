/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.chat.bubble

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

private const val USER_MESSAGE_PACKAGE = "com.deepseek.chat.ui.pages.chat.session.components.message_items.user."

private const val FONT_SIZE_PACKAGE = "com.deepseek.chat.ui.pages.settings.subpages.font_size."

internal object BubbleContentLambdaFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        string(
            "${USER_MESSAGE_PACKAGE}UserChatMessageBubble.<anonymous>.<anonymous> (UserChatMessageBubble.kt:",
            StringComparisonType.STARTS_WITH,
        ),
        methodCall(opcode = Opcode.INVOKE_STATIC, parameters = listOf("L", "J", "L"), returnType = "L"),
    ),
)

internal object OverflowOverlayFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        string("${USER_MESSAGE_PACKAGE}MessageOverflowOverlay (UserChatMessageBubble.kt:", StringComparisonType.STARTS_WITH),
        fieldAccess(opcode = Opcode.IGET_WIDE, type = "J"),
    ),
)

internal object BubbleTextStyleFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        string("${USER_MESSAGE_PACKAGE}UserChatMessageBubble (UserChatMessageBubble.kt:", StringComparisonType.STARTS_WITH),
    ),
)

internal object FontSizePreviewFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        string("${FONT_SIZE_PACKAGE}UserMessage (FontSizePreferencePage.kt:", StringComparisonType.STARTS_WITH),
        fieldAccess(opcode = Opcode.IGET_WIDE, type = "J"),
        fieldAccess(opcode = Opcode.IGET_WIDE, type = "J"),
    ),
)
