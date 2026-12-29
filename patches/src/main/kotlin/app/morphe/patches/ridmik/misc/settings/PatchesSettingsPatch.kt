/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.ridmik.misc.settings

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.addAppliedPatchMetadata
import app.morphe.patches.shared.misc.extension.ridmikSettingsExtensionPatch
import app.morphe.patches.shared.misc.extension.sharedPatchesAboutExtensionPatch
import app.morphe.patches.shared.misc.hostedcomponents.CORE_COMPONENT_FACTORY
import app.morphe.patches.shared.misc.hostedcomponents.ComponentHost
import app.morphe.patches.shared.misc.hostedcomponents.HostedComponents
import app.morphe.patches.shared.misc.hostedcomponents.TRANSLUCENT_THEME
import app.morphe.patches.shared.misc.manifest.addPrivateActivity
import app.morphe.patches.shared.misc.patchesmenu.addAboutRow
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import app.morphe.util.ResourceGroup
import app.morphe.util.asSequence
import app.morphe.util.copyResources
import org.w3c.dom.Element

private const val RIDMIK_EXTENSION_PACKAGE = "Lapp/hxreborn/extension/ridmik/"
private const val PATCH_SETTINGS_CLASS = "${RIDMIK_EXTENSION_PACKAGE}PatchSettings;"
private const val APPLIED_PATCHES_CLASS = "${RIDMIK_EXTENSION_PACKAGE}settings/AppliedPatches;"
private const val SETTINGS_STYLE_CLASS = "${RIDMIK_EXTENSION_PACKAGE}settings/SettingsStyle;"
private const val SETTINGS_ACTIVITY = "app.hxreborn.extension.ridmik.settings.PatchesSettingsActivity"
private const val HOST_SETTINGS_ACTIVITY = "com.android.inputmethod.latin.settings.SettingsActivity"
private const val HOST_SETTINGS_FILE = "res/xml/prefs.xml"
private const val RELEASE_NOTES_KEY = "change_log"

private val settingsHostActivity = ComponentHost(
    "activity",
    "com.google.android.gms.common.api.GoogleApiActivity",
    mapOf("theme" to TRANSLUCENT_THEME),
)
private val hostedComponents = HostedComponents(CORE_COMPONENT_FACTORY)

internal fun markPatchApplied(key: String, patch: Patch) =
    addAppliedPatchMetadata(APPLIED_PATCHES_CLASS, key, patch, withDescription = false)

internal fun MutableMethod.skipWhenOn(setting: String, first: Int, next: Int) = addInstructions(
    first,
    """
        invoke-static { }, $PATCH_SETTINGS_CLASS->$setting()Z
        move-result t0
        if-nez t0, :next
    """,
    ExternalLabel("next", getInstruction(next)),
)

private fun addSettingsRow() = document(HOST_SETTINGS_FILE).use { settings ->
    val rows = settings.documentElement.childNodes.asSequence().filterIsInstance<Element>().toList()
    val releaseNotes = rows.single { it.getAttribute("android:key") == RELEASE_NOTES_KEY }
    val divider = rows[rows.indexOf(releaseNotes) - 1]
    check(divider.hasAttribute("android:layout")) { "No divider above $RELEASE_NOTES_KEY" }

    val patches = releaseNotes.cloneNode(true) as Element
    patches.setAttribute("android:key", "hx_ridmik_patches")
    patches.setAttribute("android:title", "hxreborn patches")
    val intent = patches.getElementsByTagName("intent").item(0) as Element
    intent.removeAttribute("android:action")
    intent.setAttribute("android:targetPackage", packageMetadata.packageName)
    intent.setAttribute("android:targetClass", SETTINGS_ACTIVITY)
    settings.documentElement.insertBefore(patches, releaseNotes)
    settings.documentElement.insertBefore(divider.cloneNode(true), releaseNotes)
}

internal val patchesSettingsPatch = patch {
    dependsOn(ridmikSettingsExtensionPatch, sharedPatchesAboutExtensionPatch, hostedComponents.patch)

    execute {
        hostedComponents.host(SETTINGS_ACTIVITY, settingsHostActivity)
        hostedComponents.routeLaunchesFrom(HOST_SETTINGS_ACTIVITY)
        addAboutRow(AppCompatibilities.RIDMIK_KEYBOARD)
        copyResources("ridmik", ResourceGroup("drawable", "hx_ridmik_ic_cut.xml", "hx_ridmik_ic_space_bar.xml"))
        mutableClassDefBy(SETTINGS_STYLE_CLASS)
            .replaceResourceIdStubs(ResourceType.DRAWABLE, mapOf("backIconDrawable" to "ic_back_in_app"))
        document("AndroidManifest.xml").use { it.addPrivateActivity(SETTINGS_ACTIVITY, "@style/AppTheme") }
        addSettingsRow()
    }
}
