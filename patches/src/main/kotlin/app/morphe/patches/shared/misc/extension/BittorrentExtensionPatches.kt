/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.extension

import app.morphe.patcher.patch.patch


internal val bittorrentSettingsExtensionPatch = patch {
    dependsOn(sharedTorrentSettingsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/bittorrent-settings.mpe")
}

internal val bittorrentSettingsMenuAndAmoledThemeExtensionPatch = patch {
    dependsOn(bittorrentSettingsExtensionPatch, sharedHostedComponentsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/bittorrent-settings-menu-and-amoled-theme.mpe")
}

internal val bittorrentFixScreenInsetsExtensionPatch = patch {
    extendWithLicensed("extensions/hxreborn/bittorrent-fix-screen-insets.mpe")
}
