/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.catzy.misc.premium

import app.morphe.patcher.util.returnEarly
import app.morphe.patches.catzy.catzyPatch

@Suppress("unused")
val unlockPremiumPatch = catzyPatch(
    name = "Unlock premium",
    description = "Unlocks premium goals, journeys, breathing exercises, focus timers, sounds and themes.",
) {
    vipTimeCheckFingerprint("getVip_expired_at").method.returnEarly(true)
    vipTimeCheckFingerprint("getRemaining_time").method.returnEarly(true)
}
