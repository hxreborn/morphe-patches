/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.snapseed.misc.files

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.snapseed.misc.settings.FILE_BROWSER
import app.morphe.patches.snapseed.misc.settings.markPatchApplied
import app.morphe.patches.snapseed.misc.settings.patchesSettingsPatch
import app.morphe.patches.snapseed.misc.settings.returnEarlyWhenOn
import app.morphe.patches.snapseed.shared.forceServerFlags

@Suppress("unused")
val fileBrowserPatch: Patch = patch(
    name = "File browser",
    description = "Opens the file browser when you add photos, so every folder and SD card can be reached.",
) {
    compatibleWith(AppCompatibilities.SNAPSEED)
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchApplied("fileBrowser", fileBrowserPatch)
        HasSystemPhotoPickerFingerprint.method.returnEarlyWhenOn(listOf(FILE_BROWSER), 0)
        PhotoPickerActivityFingerprint.method.returnEarlyWhenOn(listOf(FILE_BROWSER), 0, "return-object")
    }

    finalize {
        forceServerFlags(listOf(FILE_BROWSER), enabled = false, "isDoubleExposureGalleryPickerEnabled")
    }
}
