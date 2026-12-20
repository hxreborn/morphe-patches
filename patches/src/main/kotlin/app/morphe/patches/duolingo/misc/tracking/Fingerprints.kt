/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.duolingo.misc.tracking

import app.morphe.patcher.Fingerprint

internal object AdjustInstanceInitSdkFingerprint : Fingerprint(
    definingClass = "Lcom/adjust/sdk/AdjustInstance;",
    name = "initSdk",
    returnType = "V",
    parameters = listOf("Lcom/adjust/sdk/AdjustConfig;"),
)

internal object SentryOptionsIsEnabledFingerprint : Fingerprint(
    name = "isEnabled",
    returnType = "Z",
    parameters = listOf(),
    custom = { _, classDef -> classDef.methods.any { it.name == "getDsn" } && classDef.methods.any { it.name == "setDsn" } },
)
