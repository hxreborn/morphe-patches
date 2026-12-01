/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.shared.misc.extension

import app.morphe.patcher.patch.patch

internal val showlyAppliedPatchesExtensionPatch = patch {
    extendWith("extensions/hxreborn/showly-applied-patches.mpe")
}

internal val showlySettingsExtensionPatch = patch {
    dependsOn(
        showlyAppliedPatchesExtensionPatch,
        sharedPatchesMenuExtensionPatch,
        sharedHostedComponentsExtensionPatch,
        sharedNightModeExtensionPatch,
        sharedGlassNavigationExtensionPatch,
    )
    extendWith("extensions/hxreborn/showly-settings.mpe")
}
