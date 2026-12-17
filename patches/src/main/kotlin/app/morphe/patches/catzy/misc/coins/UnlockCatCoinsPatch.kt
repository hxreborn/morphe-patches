/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.catzy.misc.coins

import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.catzy.catzyPatch

@Suppress("unused")
val unlockCatCoinsPatch = catzyPatch(
    name = "Unlimited cat coins",
    description = "Buys every store item without running out of cat coins.",
    selection = PatchAvailability.DISABLED,
) {
    CatCoinBalanceFingerprint.method.returnEarly(999_999_999L)
}
