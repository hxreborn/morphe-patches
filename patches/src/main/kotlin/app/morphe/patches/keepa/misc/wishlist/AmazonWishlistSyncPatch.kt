/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.keepa.misc.wishlist

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.resource.ResourceType
import app.morphe.patches.keepa.misc.keepaHostedComponents
import app.morphe.patches.keepa.misc.settings.markPatchApplied
import app.morphe.patches.keepa.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.keepaWishlistSyncExtensionPatch
import app.morphe.patches.shared.misc.extension.readBundledText
import app.morphe.patches.shared.misc.hostedcomponents.licenseCheckActivityHost
import app.morphe.patches.shared.misc.manifest.addPrivateActivity
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.smali.forwardStub
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import app.morphe.util.ResourceGroup
import app.morphe.util.copyResources

private const val WISHLIST_ACTIVITY = "app.hxreborn.extension.keepa.wishlist.WishlistActivity"
private const val WISHLIST_BRIDGE = "Lapp/hxreborn/extension/keepa/wishlist/WishlistBridge;"
private const val PATCHES_SETTINGS_ACTIVITY = "Lapp/hxreborn/extension/keepa/settings/PatchesSettingsActivity;"
private const val WISHLIST_THEME_NAME = "AppTheme"
private const val BUNDLE = "assets/app/bundle.mjs"
private const val BROWSE_CHUNK = "assets/app/src_app_features_browse_browse_routes_ts.mjs"
private const val MANAGE_CHUNK = "assets/app/src_app_features_manage_manage_routes_ts.mjs"
private const val READ_SCRIPT_ASSET = "assets/hx_keepa/wishlist-read.js"

@Suppress("unused")
val amazonWishlistSyncPatch: Patch = patch(
    name = "Amazon wishlist sync",
    description = "Adds a sync button that tracks the products of an Amazon wishlist in Keepa. " +
        "The wishlist is picked in Browse or from its public link and synced in hxreborn patches > Amazon wishlist.",
) {
    compatibleWith(AppCompatibilities.KEEPA)
    dependsOn(keepaWishlistSyncExtensionPatch)
    dependsOn(patchesSettingsPatch, removePairipProtectionPatch, keepaHostedComponents.patch)

    execute {
        markPatchApplied("wishlistSync", amazonWishlistSyncPatch)
        keepaHostedComponents.host(WISHLIST_ACTIVITY, licenseCheckActivityHost)
        WishlistThemeStubFingerprint.classDef
            .replaceResourceIdStubs(ResourceType.STYLE, mapOf("appTheme" to WISHLIST_THEME_NAME))
        forwardStub(PATCHES_SETTINGS_ACTIVITY, "deselectWishlist", WISHLIST_BRIDGE, "deselect")
        copyResources("keepa", ResourceGroup("drawable", "hx_keepa_ic_wishlist.xml"))

        val bundle = resourceFile(BUNDLE)
        val browse = resourceFile(BROWSE_CHUNK)
        val manage = resourceFile(MANAGE_CHUNK)
        val editedBundle = applyWishlistRuntime(bundle.readText(), readBundledText("keepa/wishlist.js"))
        val editedBrowse = applyBrowseEdits(browse.readText())
        val editedManage = applyTrackedListEdit(manage.readText())
        bundle.writeText(editedBundle)
        browse.writeText(editedBrowse)
        manage.writeText(editedManage)
        resourceFile(READ_SCRIPT_ASSET, copy = false).apply { parentFile.mkdirs() }
            .writeText(readBundledText("keepa/wishlist-read.js"))
    }

    finalize {
        document("AndroidManifest.xml").use { it.addPrivateActivity(WISHLIST_ACTIVITY, "@style/$WISHLIST_THEME_NAME") }
    }
}
