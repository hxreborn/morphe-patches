/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.grammarly.suggestions

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

private object SocketMessageSerializerFingerprint : Fingerprint(
    name = "serializer",
    strings = listOf("com.grammarly.sdk.core.capi.messages.SocketMessage"),
)

internal object ReadSocketMessageFingerprint : Fingerprint(
    name = "invokeSuspend",
    filters = listOf(
        methodCall(reference = { SocketMessageSerializerFingerprint.originalMethod }),
        methodCall(returnType = "Ljava/lang/Object;", parameters = listOf("L", "Ljava/lang/String;")),
    ),
)
