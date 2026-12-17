/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.catzy.misc.intimacy

import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.catzy.catzyPatch

@Suppress("unused")
val maxIntimacyLevelPatch = catzyPatch(
    name = "Max intimacy level",
    description = "Raises pet intimacy to the highest level.",
    selection = PatchAvailability.DISABLED,
) {
    IntimacyPointsFingerprint.method.returnEarly(999_999)
}
