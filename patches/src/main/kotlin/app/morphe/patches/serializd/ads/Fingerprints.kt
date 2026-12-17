/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.serializd.ads

import app.morphe.patcher.Fingerprint

internal object TextResponseReceivedFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/react/modules/network/ResponseUtil;",
    name = "onDataReceived",
    returnType = "V",
    parameters = listOf("Lcom/facebook/react/bridge/ReactApplicationContext;", "I", "Ljava/lang/String;"),
)
