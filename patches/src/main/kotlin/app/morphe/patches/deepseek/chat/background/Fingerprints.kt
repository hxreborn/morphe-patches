/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.chat.background

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

internal object StreamEventsFingerprint : Fingerprint(
    isStatic = false,
    returnType = "V",
    parameters = listOf("L"),
    filters = listOf(
        string("sse_request"),
        string("sse_finished"),
    ),
)
