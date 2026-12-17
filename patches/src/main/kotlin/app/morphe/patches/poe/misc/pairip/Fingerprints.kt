/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.poe.misc.pairip

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

internal object DownloadCompleteReceiverFingerprint : Fingerprint(
    name = "onReceive",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroid/content/Intent;"),
    custom = { _, classDef ->
        classDef.superclass == "Landroid/content/BroadcastReceiver;" &&
            classDef.methods.any { it.name.startsWith("getLongExtra$") } &&
            classDef.methods.any { it.name.startsWith("longValue$") }
    },
)

internal object DownloadCallbackFingerprint : Fingerprint(
    filters = listOf(
        methodCall(
            parameters = emptyList(),
            returnType = "Ljava/lang/Object;",
        ),
    ),
)

internal object DownloadResumeFingerprint : Fingerprint(
    filters = listOf(
        methodCall(
            parameters = listOf("Ljava/lang/Object;"),
            returnType = "V",
        ),
    ),
)
