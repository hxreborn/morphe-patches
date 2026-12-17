/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.playwire

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

private object PlaywireModuleFingerprint : Fingerprint(
    name = "getName",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    filters = listOf(string("PlaywireSDKProvider")),
)

internal object StartPlaywireSdkFingerprint : Fingerprint(
    classFingerprint = PlaywireModuleFingerprint,
    name = "startSDK",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "Lcom/facebook/react/bridge/Callback;"),
)
