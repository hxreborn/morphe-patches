/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.ilovepdf.misc.rate

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val removeRatingPromptsPatch = patch(
    name = "Remove rating prompts",
    description = "Removes the dialog that asks you to rate iLovePDF.",
) {
    compatibleWith(AppCompatibilities.ILOVEPDF)

    execute {
        ShouldShowRateDialogFingerprint.method.returnEarly(false)
    }
}
