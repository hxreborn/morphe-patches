/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.chat.continuechat

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal object ShareActivityFingerprint : Fingerprint(
    definingClass = "Lcom/deepseek/chat/ShareProxyActivity;",
    name = "onCreate",
    filters = listOf(
        methodCall(definingClass = "Landroid/content/Intent;", name = "getExtras"),
        methodCall(name = "startActivity"),
    ),
)

internal object RetryUploadFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L", "Ljava/lang/String;"),
    filters = listOf(string("file_upload_retry")),
)

internal object ReleaseAttachmentFingerprint : Fingerprint(
    classFingerprint = RetryUploadFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("L"),
    filters = listOf(
        methodCall(definingClass = "Ljava/util/Map;", name = "remove"),
        opcode(Opcode.CHECK_CAST),
        methodCall(name = "close", parameters = emptyList(), returnType = "V"),
    ),
)

internal object StoreServerFileFingerprint : Fingerprint(
    definingClass = { RetryUploadFingerprint.originalMethod.parameterTypes.first().toString() },
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("L", "Ljava/lang/String;"),
    filters = listOf(
        literal(0),
        fieldAccess(opcode = Opcode.IPUT_OBJECT, location = MatchAfterImmediately()),
        opcode(Opcode.INVOKE_STATIC, MatchAfterImmediately()),
    ),
)

internal object ServerFileStatusFingerprint : Fingerprint(
    name = "<clinit>",
    filters = listOf(
        string("PENDING"),
        opcode(Opcode.SPUT_OBJECT),
        string("PARSING"),
        string("SUCCESS"),
        string("CONTENT_TOO_LONG"),
    ),
)
