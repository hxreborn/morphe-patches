/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.extension

import app.morphe.patcher.patch.patch

internal val snapseedSettingsExtensionPatch = patch {
    dependsOn(
        sharedPatchesMenuExtensionPatch,
        sharedHostedComponentsExtensionPatch,
        sharedNightModeExtensionPatch,
        sharedProxyHandlerExtensionPatch,
    )
    extendWithLicensed("extensions/hxreborn/snapseed-settings.mpe")
}
