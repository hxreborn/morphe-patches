/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.metronomebeats.misc.premium

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities

private const val PRO_UNLOCKED = 1

@Suppress("unused")
val unlockProPatch = patch(
    name = "Unlock Pro",
    description = "Unlocks drum kits, saved presets, songs, setlists and exercises, bar muting, voice counting, " +
        "bar and beat counters, tempo percentages, key mappings, import and export, and removes ads.",
) {
    compatibleWith(AppCompatibilities.METRONOME_BEATS)

    execute {
        StoredProStatusFingerprint.method.returnEarly(PRO_UNLOCKED)
        RevokeProFingerprint.method.returnEarly()
    }
}
