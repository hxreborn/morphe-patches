/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.keepa.misc.settings

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.resource.ResourceType
import app.morphe.patches.all.misc.resources.addAppResources
import app.morphe.patches.all.misc.resources.addResourcesPatch
import app.morphe.patches.all.misc.resources.localesBulgarianRussian
import app.morphe.patches.all.misc.resources.setAddResourceLocale
import app.morphe.patches.keepa.misc.keepaHostedComponents
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.addAppliedPatchMetadata
import app.morphe.patches.shared.misc.extension.keepaSettingsExtensionPatch
import app.morphe.patches.shared.misc.extension.readBundledText
import app.morphe.patches.shared.misc.extension.sharedPatchesAboutExtensionPatch
import app.morphe.patches.shared.misc.hostedcomponents.licenseCheckActivityHost
import app.morphe.patches.shared.misc.manifest.addPrivateActivity
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.patchesmenu.addAboutRow
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import app.morphe.util.ResourceGroup
import app.morphe.util.copyResources

private const val APPLIED_PATCHES_CLASS = "Lapp/hxreborn/extension/keepa/settings/AppliedPatches;"
private const val SETTINGS_ACTIVITY = "app.hxreborn.extension.keepa.settings.PatchesSettingsActivity"
private const val SETTINGS_ACTIVITY_THEME = "@style/AppTheme"
private const val BUNDLE = "assets/app/bundle.mjs"
private const val SETTINGS_CHUNK = "assets/app/src_app_features_settings_settings_component_ts.mjs"
private val ICONS = arrayOf(
    "hx_keepa_ic_accounts.xml",
    "hx_keepa_ic_amoled.xml",
    "hx_keepa_ic_back.xml",
    "hx_keepa_ic_offer_counts.xml",
    "hx_keepa_ic_price_increase.xml",
)

internal fun markPatchApplied(key: String, patch: Patch) =
    addAppliedPatchMetadata(APPLIED_PATCHES_CLASS, key, patch, withDescription = false)

internal val patchesSettingsPatch = patch {
    dependsOn(keepaSettingsExtensionPatch, sharedPatchesAboutExtensionPatch, addResourcesPatch)
    dependsOn(removePairipProtectionPatch, keepaHostedComponents.patch)

    execute {
        keepaHostedComponents.host(SETTINGS_ACTIVITY, licenseCheckActivityHost)
        setAddResourceLocale(localesBulgarianRussian)
        addAppResources("keepa")
        addAboutRow(AppCompatibilities.KEEPA)
        copyResources("keepa", ResourceGroup("drawable", *ICONS))
        WindowColorStubFingerprint.classDef
            .replaceResourceIdStubs(ResourceType.COLOR, mapOf("windowColor" to "ns_background"))

        val prelude = readBundledText("keepa/switches.js")
        val bundle = resourceFile(BUNDLE)
        val settings = resourceFile(SETTINGS_CHUNK)
        val editedBundle = insertAfterBundleImport(bundle.readText(), prelude)
        val editedSettings = applyMenuRowEdits(settings.readText())
        bundle.writeText(editedBundle)
        settings.writeText(editedSettings)
    }

    finalize {
        document("AndroidManifest.xml").use { it.addPrivateActivity(SETTINGS_ACTIVITY, SETTINGS_ACTIVITY_THEME) }
    }
}
