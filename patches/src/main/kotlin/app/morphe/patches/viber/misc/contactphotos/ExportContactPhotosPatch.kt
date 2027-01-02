/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.viber.misc.contactphotos

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.viberExportContactPhotosExtensionPatch
import app.morphe.patches.shared.misc.smali.forwardStub
import app.morphe.patches.viber.misc.settings.patchesSettingsPatch
import app.morphe.patches.viber.shared.markPatchApplied

private const val CONTACT_PHOTO_EXPORT = "Lapp/hxreborn/extension/viber/contacts/ContactPhotoExport;"
private const val SETTINGS_ACTIVITY_CLASS = "Lapp/hxreborn/extension/viber/settings/PatchesSettingsActivity;"

@Suppress("unused")
val exportContactPhotosPatch: Patch = patch(
    name = "Export contact photos",
    description = "Saves your contacts' Viber photos to a folder you choose, named by phone number.",
) {
    compatibleWith(AppCompatibilities.VIBER)
    dependsOn(viberExportContactPhotosExtensionPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("exportContactPhotos", exportContactPhotosPatch)
        forwardStub(SETTINGS_ACTIVITY_CLASS, "exportContactPhotos", CONTACT_PHOTO_EXPORT, "chooseFolder")
    }
}
