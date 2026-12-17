/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.netanalyzer.misc.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patches.netanalyzer.shared.composable

internal object AdsHostFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(composable("AdsHost")),
)

internal object AdSlotFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(composable("AdSlot")),
)

internal object ProUpsellRowFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(composable("ProUpsellRow")),
)
