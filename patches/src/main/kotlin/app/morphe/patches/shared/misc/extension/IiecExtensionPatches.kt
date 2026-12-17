/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.extension

import app.morphe.patcher.patch.patch


internal val iiecAmoledDarkThemeExtensionPatch = patch {
    dependsOn(sharedActivityCallbacksAdapterExtensionPatch, sharedNightModeExtensionPatch)
    extendWithLicensed("extensions/hxreborn/iiec-amoled-dark-theme.mpe")
}

internal val iiecRepositoryPluginAccessExtensionPatch = patch {
    dependsOn(sharedActivityCallbacksAdapterExtensionPatch)
    extendWithLicensed("extensions/hxreborn/iiec-repository-plugin-access.mpe")
}

internal val iiecOpenMultipleFilesExtensionPatch = patch {
    extendWithLicensed("extensions/hxreborn/iiec-open-multiple-files.mpe")
}
