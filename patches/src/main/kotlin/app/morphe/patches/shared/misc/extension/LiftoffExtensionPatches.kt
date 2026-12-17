/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.extension

internal val liftoffSettingsExtensionPatch = extensionPayload(
    "liftoff-settings",
    morpheLibraryCoreExtensionPatch,
    sharedActivityCallbacksAdapterExtensionPatch,
    sharedDimensionsExtensionPatch,
    sharedPatchesMenuExtensionPatch,
)

internal val liftoffUnlockCustomizationsExtensionPatch =
    extensionPayload("liftoff-unlock-customizations", liftoffSettingsExtensionPatch)
