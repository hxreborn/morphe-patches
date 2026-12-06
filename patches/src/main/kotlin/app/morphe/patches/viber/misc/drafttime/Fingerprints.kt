/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.viber.misc.drafttime

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal object DraftSaveFingerprint : Fingerprint(
    filters = listOf(
        string("_id=? AND (message_draft IS NULL OR (message_draft <> ? OR reply_banner_draft <> ?))"),
        methodCall(
            parameters = listOf("Ljava/lang/String;", "Landroid/content/ContentValues;", "Ljava/lang/String;", "[Ljava/lang/String;"),
            returnType = "I",
            opcode = Opcode.INVOKE_VIRTUAL,
        ),
    ),
)

internal object LastMessageQueryFingerprint : Fingerprint(
    filters = listOf(string("SELECT messages._id,MAX(messages.order_key),messages.msg_date")),
)

internal object LastMessageDateFingerprint : Fingerprint(
    classFingerprint = LastMessageQueryFingerprint,
    isStatic = true,
    returnType = "Ljava/lang/Long;",
    parameters = listOf("I", "J"),
    filters = listOf(
        methodCall(parameters = listOf("Ljava/lang/String;", "[Ljava/lang/String;"), returnType = "Landroid/database/Cursor;"),
    ),
)
