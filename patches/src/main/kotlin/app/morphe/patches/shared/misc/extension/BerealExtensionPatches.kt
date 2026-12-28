/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.extension

import app.morphe.patcher.patch.patch


internal val berealContactsPermissionExtensionPatch = patch {
    extendWithLicensed("extensions/hxreborn/bereal-contacts-permission.mpe")
}

internal val berealDataCollectionExtensionPatch = patch {
    extendWithLicensed("extensions/hxreborn/bereal-data-collection.mpe")
}

internal val berealSponsoredPostsExtensionPatch = patch {
    extendWithLicensed("extensions/hxreborn/bereal-sponsored-posts.mpe")
}

internal val berealUpdatePromptsExtensionPatch = patch {
    extendWithLicensed("extensions/hxreborn/bereal-update-prompts.mpe")
}

internal val berealSettingsExtensionPatch = patch {
    dependsOn(sharedPatchesMenuExtensionPatch, berealContactsPermissionExtensionPatch, berealDataCollectionExtensionPatch, berealSponsoredPostsExtensionPatch, berealUpdatePromptsExtensionPatch, morpheLibraryCoreExtensionPatch, sharedActivityCallbacksAdapterExtensionPatch, sharedDimensionsExtensionPatch, sharedHostedComponentsExtensionPatch, sharedOsmTilesExtensionPatch)
    extendWithLicensed("extensions/hxreborn/bereal-settings.mpe")
}
