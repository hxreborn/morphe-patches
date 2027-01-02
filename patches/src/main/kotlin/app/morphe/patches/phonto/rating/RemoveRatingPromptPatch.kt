/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.phonto.rating

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val removeRatingPromptPatch = patch(
    name = "Remove rating prompt",
    description = "Removes the Google Play rating sheet that appears after saving a picture.",
) {
    compatibleWith(AppCompatibilities.PHONTO)

    execute {
        RequestReviewFingerprint.method.replaceInstruction(
            RequestReviewFingerprint.instructionMatches.single().index,
            "return-void",
        )
    }
}
