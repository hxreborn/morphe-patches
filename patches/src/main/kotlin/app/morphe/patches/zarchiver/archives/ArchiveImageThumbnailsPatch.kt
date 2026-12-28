/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.zarchiver.archives

import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.zarchiver.editPreferences

private const val ARCHIVE_THUMBNAILS_KEY = "iFMShowArchiveThumb"

@Suppress("unused")
val archiveImageThumbnailsPatch = patch(
    name = "Archive image thumbnails",
    description = "Enables the option to show image thumbnails inside archives.",
) {
    compatibleWith(AppCompatibilities.ZARCHIVER)

    execute {
        editPreferences("pref_fm.xml", listOf("CheckBoxPreference", "SwitchPreference"), ARCHIVE_THUMBNAILS_KEY) { preference ->
            preference.removeAttribute("android:enabled")
            preference.setAttribute("android:summary", "@string/OPT_ARCHIVE_IMG_THUMB_SETUP")
        }
    }
}
