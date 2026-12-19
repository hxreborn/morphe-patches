/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.gammascan.rating

import app.morphe.patcher.Fingerprint

internal object ShowRatingDialogFingerprint : Fingerprint(
    returnType = "Z",
    strings = listOf("show_rate_counter", "has_rated_1", "rateee_dialog"),
)
