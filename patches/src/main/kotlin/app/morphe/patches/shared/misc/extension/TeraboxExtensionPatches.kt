/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.extension

import app.morphe.patcher.patch.patch


internal val teraboxSettingsExtensionPatch = patch {
    dependsOn(morpheLibraryCoreExtensionPatch, sharedPatchesMenuExtensionPatch)
    extendWithLicensed("extensions/hxreborn/terabox-settings.mpe")
}

internal val teraboxShowBackupCountExtensionPatch = patch {
    dependsOn(teraboxSettingsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/terabox-show-backup-count.mpe")
}

internal val teraboxUnlockPremiumPlusExtensionPatch = patch {
    dependsOn(teraboxSettingsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/terabox-unlock-premium-plus.mpe")
}

internal val teraboxFixGoogleLoginExtensionPatch = patch {
    dependsOn(sharedNightModeExtensionPatch)
    extendWithLicensed("extensions/hxreborn/terabox-fix-google-login.mpe")
}

internal val teraboxGmsCoreSupportExtensionPatch = patch {
    extendWithLicensed("extensions/hxreborn/terabox-gmscore-support.mpe")
}

internal val teraboxHideHomeShortcutsExtensionPatch = patch {
    extendWithLicensed("extensions/hxreborn/terabox-hide-home-shortcuts.mpe")
}

internal val teraboxSortByOriginalDateExtensionPatch = patch {
    dependsOn(teraboxSettingsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/terabox-sort-by-original-date.mpe")
}

internal val teraboxRemoveRecentPanelExtensionPatch = patch {
    dependsOn(teraboxSettingsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/terabox-remove-recent-panel.mpe")
}

internal val teraboxHideNavigationButtonsExtensionPatch = patch {
    dependsOn(teraboxSettingsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/terabox-hide-navigation-buttons.mpe")
}

internal val teraboxDownloadAiFilesExtensionPatch = patch {
    extendWithLicensed("extensions/hxreborn/terabox-download-ai-files.mpe")
}

internal val teraboxMultiLineFileNamesExtensionPatch = patch {
    dependsOn(teraboxSettingsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/terabox-multi-line-file-names.mpe")
}

internal val teraboxHidePendingBackupCardExtensionPatch = patch {
    dependsOn(teraboxSettingsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/terabox-hide-pending-backup-card.mpe")
}
