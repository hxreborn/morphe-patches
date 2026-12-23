/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.misc.accounts

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

private const val MMKV = "Lcom/tencent/mmkv/MMKV;"

internal object ApplicationCreateFingerprint : Fingerprint(
    definingClass = "Lcom/deepseek/chat/App;",
    name = "onCreate",
    parameters = emptyList(),
    returnType = "V",
    filters = listOf(
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            definingClass = MMKV,
            parameters = listOf("Lcom/deepseek/chat/App;"),
            returnType = "V",
        ),
    ),
)

internal object SaveSessionFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("L"),
    returnType = "V",
    filters = listOf(
        string("key_user_info"),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            definingClass = MMKV,
            parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
            returnType = "Z",
        ),
    ),
)

internal object StoredSessionSerializerFingerprint : Fingerprint(
    name = "<clinit>",
    returnType = "V",
    filters = listOf(
        string("com.deepseek.chat.account.model.KVAppUserInfo"),
        string("token"),
        string("id"),
    ),
)

internal object AccountDatabaseNameFingerprint : Fingerprint(
    filters = listOf(
        string("deepseek_chat_"),
        string(".db"),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            definingClass = "Landroid/content/Context;",
            name = "getDatabasePath",
        ),
    ),
)
