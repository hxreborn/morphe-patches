/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.quitzilla.premium

import app.morphe.patcher.Fingerprint

internal object LocalPremiumStatusFingerprint : Fingerprint(
    strings = listOf("localPremiumStatus"),
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
)
