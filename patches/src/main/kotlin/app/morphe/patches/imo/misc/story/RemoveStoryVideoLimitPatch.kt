/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.imo.misc.story

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities

private const val GALLERY_DURATION_SECONDS = 86_400
private const val RECORD_DURATION_MILLIS = 3_600_000

@Suppress("unused")
val removeStoryVideoLimitPatch = patch(
    name = "Remove story video limit",
    description = "Removes the length limit on story videos picked from the gallery or recorded.",
) {
    compatibleWith(AppCompatibilities.IMO, AppCompatibilities.IMO_HD)

    execute {
        StoryGalleryDurationFingerprint.method.returnEarly(GALLERY_DURATION_SECONDS)
        StoryRecordDurationFingerprint.method.returnEarly(RECORD_DURATION_MILLIS)
    }
}
