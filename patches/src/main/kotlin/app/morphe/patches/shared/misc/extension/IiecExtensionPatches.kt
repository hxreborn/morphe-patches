/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.shared.misc.extension

import app.morphe.patcher.patch.patch


internal val iiecAmoledDarkThemeExtensionPatch = patch {
    dependsOn(sharedActivityCallbacksAdapterExtensionPatch, sharedNightModeExtensionPatch)
    extendWith("extensions/hxreborn/iiec-amoled-dark-theme.mpe")
}

internal val iiecRepositoryPluginAccessExtensionPatch = patch {
    dependsOn(sharedActivityCallbacksAdapterExtensionPatch)
    extendWith("extensions/hxreborn/iiec-repository-plugin-access.mpe")
}

internal val iiecOpenMultipleFilesExtensionPatch = patch {
    extendWith("extensions/hxreborn/iiec-open-multiple-files.mpe")
}
