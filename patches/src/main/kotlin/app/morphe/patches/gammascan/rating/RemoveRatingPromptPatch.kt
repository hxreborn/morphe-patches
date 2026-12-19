/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.gammascan.rating

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val removeRatingPromptPatch = patch(
    name = "Remove rating prompt",
    description = "Removes the \"How do you like this app?\" dialog.",
) {
    compatibleWith(AppCompatibilities.GAMMA_SCAN)

    execute {
        ShowRatingDialogFingerprint.method.returnEarly(false)
    }
}
