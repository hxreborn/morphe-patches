/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.oneweather.misc.skyla

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val hideSkylaPatch = patch(
    name = "Hide Skyla",
    description = "Hides the Skyla AI assistant, its prompts and the Summarize buttons.",
) {
    compatibleWith(AppCompatibilities.ONE_WEATHER)

    execute {
        SkylaFeatureEnabledFingerprint.method.returnEarly(false)
    }
}
