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
