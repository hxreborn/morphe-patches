/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.pepper.settings

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.addAppliedPatchMetadata
import app.morphe.patches.shared.misc.extension.extendWithLicensed
import app.morphe.patches.shared.misc.extension.sharedPatchesAboutExtensionPatch
import app.morphe.patches.shared.misc.extension.sharedPatchesMenuExtensionPatch
import app.morphe.patches.shared.misc.patchesmenu.addAboutRow
import app.morphe.patches.shared.misc.signature.spoofInstallationsCertificatePatch
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import app.morphe.util.ResourceGroup
import app.morphe.util.copyResources
import app.morphe.util.findElementByAttributeValueOrThrow
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val APPLIED_PATCHES_CLASS = "Lapp/hxreborn/extension/pepper/settings/AppliedPatches;"
private const val PATCHES_MENU = "Lapp/hxreborn/extension/pepper/settings/PatchesMenu;"
internal const val PATCHES_SETTINGS = "Lapp/hxreborn/extension/pepper/settings/PatchesSettingsDialog;"
private const val PATCHES_SETTINGS_STYLE = "Lapp/hxreborn/extension/pepper/settings/PatchesSettingsStyle;"
private const val PREFERENCE_KEY = "hx_pepper_patches"
private const val ANDROID = "http://schemas.android.com/apk/res/android"

internal fun markPatchApplied(key: String, patch: Patch, withDescription: Boolean = false) =
    addAppliedPatchMetadata(APPLIED_PATCHES_CLASS, key, patch, withDescription)

internal val patchesSettingsPatch = patch {
    dependsOn(
        sharedPatchesMenuExtensionPatch,
        sharedPatchesAboutExtensionPatch,
        spoofInstallationsCertificatePatch(*AppCompatibilities.PEPPER_APPS),
    )
    extendWithLicensed("extensions/hxreborn/pepper-menu.mpe")

    execute {
        addAboutRow(*AppCompatibilities.PEPPER_APPS)
        addSettingsEntry()
        hookPreferenceClick()
        resolveMenuResources()
    }
}

private fun addSettingsEntry() {
    document("res/xml/preferences_dark_mode.xml").use { document ->
        val darkMode = document.getElementsByTagName("androidx.preference.ListPreference")
            .findElementByAttributeValueOrThrow("android:key", "@string/preferences_application_default_night_mode_key")
        val item = document.createElement("Preference").apply {
            setAttributeNS(ANDROID, "android:key", PREFERENCE_KEY)
            setAttributeNS(ANDROID, "android:title", "hxreborn patches")
            setAttributeNS(ANDROID, "android:icon", "@drawable/ic_settings")
            setAttributeNS(ANDROID, "android:layout", darkMode.getAttributeNS(ANDROID, "layout"))
            setAttributeNS(ANDROID, "android:persistent", "false")
        }
        darkMode.parentNode.insertBefore(item, darkMode.nextSibling)
    }
}

private fun hookPreferenceClick() {
    val key = PreferenceKeyFingerprint.instructionMatches.first().instruction.getReference<FieldReference>()!!
    val match = PreferenceClickFingerprint.match()
    val context = match.classDef.fields.single { it.type == CONTEXT }
    val afterClick = match.instructionMatches.first().index + 1
    match.method.addInstructions(
        afterClick,
        """
            iget-object t1, p0, ${descriptor(key)}
            iget-object t0, p0, ${descriptor(context)}
            invoke-static { t1, t0 }, $PATCHES_MENU->openPreference(Ljava/lang/String;$CONTEXT)Z
            move-result t0
            if-eqz t0, :stock
            return-void
        """,
        ExternalLabel("stock", afterClick),
    )
}

private fun resolveMenuResources() {
    copyResources(
        "pepper",
        ResourceGroup("drawable", "hx_pepper_ic_reset.xml"),
    )
    mutableClassDefBy(PATCHES_SETTINGS_STYLE).apply {
        replaceResourceIdStubs(
            ResourceType.COLOR,
            mapOf(
                "pageColorId" to "bg_base_primary",
                "cardColorId" to "bg_neutral_primary",
                "dividerColorId" to "border_neutral_primary",
                "textColorId" to "text_neutral_primary",
                "summaryColorId" to "text_neutral_secondary",
                "accentColorId" to "graphic_accent_brand",
            ),
        )
        replaceResourceIdStubs(ResourceType.DRAWABLE, mapOf("backIconId" to "ic_arrow_back_black_24"))
    }
}
