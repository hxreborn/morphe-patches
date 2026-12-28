/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonmail.misc.conversation

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

private const val LIMITED_HEIGHT_PX = 14_000
private const val COMPOSE_MAX_HEIGHT_PX = 262_143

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

internal object MessageBodyUiModelFingerprint : Fingerprint(
    definingClass = "Lch/protonmail/android/",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("L", "L", "Z", "L"),
    filters = listOf(
        string("messageBody"),
        opcode(Opcode.IPUT_BOOLEAN),
        methodCall(
            parameters = listOf("Ljava/lang/String;", "L", "Z", "L"),
            returnType = "Ljava/lang/Object;",
            opcode = Opcode.INVOKE_VIRTUAL,
        ),
    ),
)

internal object CutMessageBodyFingerprint : Fingerprint(
    definingClass = "Lch/protonmail/android/",
    isStatic = false,
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/String;", "L", "Z", "L"),
    filters = listOf(string("<style>body{max-height:")),
)

internal object MessageWebViewHeightLimitFingerprint : Fingerprint(
    definingClass = "Lch/protonmail/android/mailmessage/presentation/ui/",
    returnType = "V",
    filters = listOf(
        literal(LIMITED_HEIGHT_PX),
        literal(COMPOSE_MAX_HEIGHT_PX),
    ),
)

internal object MessageWebViewMeasureFingerprint : Fingerprint(
    definingClass = "Lch/protonmail/android/mailmessage/presentation/ui/",
    superclass = "Landroid/webkit/WebView;",
    name = "onMeasure",
    parameters = listOf("I", "I"),
    returnType = "V",
    filters = listOf(opcode(Opcode.RETURN_VOID)),
)
