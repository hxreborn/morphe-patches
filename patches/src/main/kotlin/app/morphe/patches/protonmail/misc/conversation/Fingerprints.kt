/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonmail.misc.conversation

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal object ConversationMessagesFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        string("single message requested, message is not in convo "),
        methodCall(
            parameters = listOf("Ljava/lang/Iterable;"),
            returnType = "Lkotlinx/collections/immutable/",
            opcode = Opcode.INVOKE_STATIC,
        ),
    ),
)

internal object MessagesContentFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        string("WebViewPool: disabled (flag off)"),
        methodCall(
            definingClass = "Lkotlin/collections/",
            parameters = listOf("Ljava/util/List;"),
            returnType = "Ljava/lang/Object;",
            opcode = Opcode.INVOKE_STATIC_RANGE,
        ),
    ),
)
