/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.imo.misc.limits

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities

private const val MEDIA_LIMIT = 100
private const val GALLERY_SIZE_LIMIT_BYTES = 3L * 1024 * 1024 * 1024

@Suppress("unused")
val raiseMediaSendingLimitPatch = patch(
    name = "Raise media sending limit",
    description = "Raises the limit on photos, videos and files sent at once to 100 " +
        "and the size of each photo and video to 3 GB.",
) {
    compatibleWith(AppCompatibilities.IMO, AppCompatibilities.IMO_HD)

    execute {
        GalleryMediaLimitFingerprint.method.returnEarly(MEDIA_LIMIT)
        FileCountLimitFingerprint.method.returnEarly(MEDIA_LIMIT)
        GalleryPhotoMaxSizeFingerprint.method.returnEarly(GALLERY_SIZE_LIMIT_BYTES)
        GalleryVideoMaxSizeFingerprint.method.returnEarly(GALLERY_SIZE_LIMIT_BYTES)
    }
}
