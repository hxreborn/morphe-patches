/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.duolingo.misc.sessionend

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.AccessFlags

internal const val SESSION_END_MESSAGE_TYPE = "Lcom/duolingo/core/sessionend/api/SessionEndMessageType;"

internal object SessionEndMessagesResponseToStringFingerprint : Fingerprint(
    name = "toString",
    strings = listOf("SessionEndMessagesResponse(messages="),
)

internal object SessionEndMessageGetTypeFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.ABSTRACT),
    name = "getType",
    returnType = SESSION_END_MESSAGE_TYPE,
    parameters = listOf(),
    custom = { _, classDef -> classDef.methods.count() == 1 },
)

internal fun sessionEndMessagesResponseConstructorFingerprint(responseType: String) = Fingerprint(
    filters = listOf(
        methodCall(
            definingClass = responseType,
            name = "<init>",
            parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/util/List;"),
        ),
    ),
)
