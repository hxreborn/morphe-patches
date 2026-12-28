/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.toralabsapkextractor.misc.nags

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.checkCast

internal object RatePromptDecisionFingerprint : Fingerprint(
    parameters = emptyList(),
    strings = listOf("Rate: shouldShowRateThisSession appStartCounter="),
)

internal object AfterSavePromptModeFingerprint : Fingerprint(
    name = "<clinit>",
    strings = listOf("IN_APP_REVIEW_WITH_AD", "VALIDATE_INTENT_WITH_AD"),
)

internal fun afterSavePromptFingerprint(promptMode: String) = Fingerprint(
    name = "invokeSuspend",
    filters = listOf(checkCast(promptMode)),
)
