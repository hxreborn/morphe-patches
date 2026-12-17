/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.extension

import app.morphe.patcher.patch.patch


internal val utorrentSettingsExtensionPatch = patch {
    dependsOn(sharedPatchesMenuExtensionPatch)
    extendWith("extensions/hxreborn/utorrent-settings.mpe")
}

internal val utorrentSettingsMenuExtensionPatch = patch {
    dependsOn(utorrentSettingsExtensionPatch, sharedHostedComponentsExtensionPatch)
    extendWith("extensions/hxreborn/utorrent-settings-menu.mpe")
}

internal val utorrentFixScreenInsetsExtensionPatch = patch {
    extendWith("extensions/hxreborn/utorrent-fix-screen-insets.mpe")
}
