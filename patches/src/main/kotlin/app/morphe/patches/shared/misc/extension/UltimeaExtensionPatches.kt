/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.extension

import app.morphe.patcher.patch.patch


internal val ultimeaSettingsExtensionPatch = patch {
    dependsOn(sharedActivityCallbacksAdapterExtensionPatch, sharedPatchesMenuExtensionPatch, sharedHostedComponentsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/ultimea-settings.mpe")
}

internal val ultimeaDarkThemeExtensionPatch = patch {
    dependsOn(ultimeaSettingsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/ultimea-dark-theme.mpe")
}
