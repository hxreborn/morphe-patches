/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.extension

import app.morphe.patcher.patch.patch

internal val showlyAppliedPatchesExtensionPatch = patch {
    extendWithLicensed("extensions/hxreborn/showly-applied-patches.mpe")
}

internal val showlyNotificationsExtensionPatch = patch {
    extendWithLicensed("extensions/hxreborn/showly-notifications.mpe")
}

internal val showlySettingsExtensionPatch = patch {
    dependsOn(
        showlyAppliedPatchesExtensionPatch,
        sharedPatchesMenuExtensionPatch,
        sharedHostedComponentsExtensionPatch,
        sharedNightModeExtensionPatch,
        sharedGlassNavigationExtensionPatch,
    )
    extendWithLicensed("extensions/hxreborn/showly-settings.mpe")
}

internal val showlyBackupExtensionPatch = patch {
    dependsOn(sharedDimensionsExtensionPatch, sharedDocumentPickerExtensionPatch, sharedStreamsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/showly-backup.mpe")
}
