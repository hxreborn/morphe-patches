/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.toralabsapkextractor.misc.nags

import app.morphe.patcher.Fingerprint

internal object RatePromptDecisionFingerprint : Fingerprint(
    parameters = emptyList(),
    strings = listOf("Rate: shouldShowRateThisSession appStartCounter="),
)
