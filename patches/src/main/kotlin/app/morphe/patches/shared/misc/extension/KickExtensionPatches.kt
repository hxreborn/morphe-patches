/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.extension

import app.morphe.patcher.patch.patch

internal val kickRememberVideoQualityExtensionPatch = patch {
    extendWithLicensed("extensions/hxreborn/kick-remember-video-quality.mpe")
}

internal val kickSettingsExtensionPatch = patch {
    dependsOn(sharedPatchesMenuExtensionPatch)
    extendWithLicensed("extensions/hxreborn/kick-settings.mpe")
}

internal val kickKeepPlayingExtensionPatch = patch {
    dependsOn(kickSettingsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/kick-keep-playing.mpe")
}

internal val kickAmoledThemeExtensionPatch = patch {
    dependsOn(kickSettingsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/kick-amoled-theme.mpe")
}

internal val kickDownloadVideosExtensionPatch = patch {
    dependsOn(kickSettingsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/kick-download-videos.mpe")
}
