/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.candycrushsaga.shared.serverresponse

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

internal object ReadDataFingerprint : Fingerprint(
    strings = listOf("readData interrupted"),
    filters = listOf(
        methodCall(
            definingClass = "Ljava/net/URLConnection;",
            name = "getInputStream",
            returnType = "Ljava/io/InputStream;",
            parameters = emptyList(),
        ),
    ),
)
