/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.tdm.misc.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.literal

private const val PREMIUM_GRACE_PERIOD_MILLIS = 259200000L

internal object PremiumStatusFingerprint : Fingerprint(
    isStatic = true,
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(literal(PREMIUM_GRACE_PERIOD_MILLIS)),
)
