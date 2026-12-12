/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.atstudio.misc.premium

import app.morphe.patcher.Fingerprint

private const val TIER_PREFERENCES = "at_pro"

internal object ReadTierFingerprint : Fingerprint(
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf(TIER_PREFERENCES, "FREE"),
)

internal object WriteTierFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf(TIER_PREFERENCES),
)
