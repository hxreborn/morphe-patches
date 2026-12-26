/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.extension

import app.morphe.patcher.patch.patch

private const val TORRENT_EXTENSION_PACKAGE = "Lapp/hxreborn/extension/shared/torrent/"
internal const val TORRENT_SETTINGS_ACTIVITY_CLASS = "${TORRENT_EXTENSION_PACKAGE}TorrentSettingsActivity;"
internal const val TORRENT_SETTINGS_STYLE_CLASS = "${TORRENT_EXTENSION_PACKAGE}TorrentSettingsStyle;"
internal const val TORRENT_HOST_SWITCH_CLASS = "${TORRENT_EXTENSION_PACKAGE}HostSwitch;"

internal val sharedTorrentSettingsExtensionPatch = patch {
    dependsOn(sharedPatchesMenuExtensionPatch)
    extendWithLicensed("extensions/hxreborn/shared-torrent-settings.mpe")
}
