/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.shared.misc.pepper.settings

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.util.addFreeRegisters
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.misc.addAppliedPatchMetadata
import app.morphe.patches.shared.misc.extension.sharedPatchesMenuExtensionPatch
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

private val APPLIED_PATCH_ICONS = mapOf(
    "amoledDarkTheme" to "dark_mode",
    "compactDealCards" to "view_agenda",
    "disableAnalytics" to "analytics",
    "disableBrowsingHistory" to "history_toggle_off",
    "disableTrackingVendorStartup" to "rocket_launch",
    "disableTrackingVendors" to "block",
    "enableDebugMenu" to "bug_report",
    "floatingNavigationBar" to "bottom_navigation",
    "keepEventIcon" to "event",
    "localKeywordAlerts" to "notifications",
    "material3LoadingIndicator" to "progress_activity",
    "material3Switches" to "toggle_on",
    "materialYouAccent" to "accent",
    "openDealLinksDirectly" to "open_in_new",
    "randomizeHardwareId" to "shuffle",
    "removeAds" to "ad_off",
    "removeDealLinkIdentifiers" to "link_off",
    "showEventIcons" to "calendar_month",
    "skipConsentScreen" to "skip_next",
    "unlockTierIcons" to "workspace_premium",
)

internal fun markPatchApplied(key: String, patch: Patch) {
    copyResources("pepper", ResourceGroup("drawable", "hx_pepper_ic_${APPLIED_PATCH_ICONS.getValue(key)}.xml"))
    addAppliedPatchMetadata(APPLIED_PATCHES_CLASS, key, patch)
}

internal val patchesSettingsPatch = patch {
    dependsOn(sharedPatchesMenuExtensionPatch)
    extendWith("extensions/hxreborn/pepper-menu.mpe")

    execute {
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
    val (click, registerCopies) = match.method.addFreeRegisters(2)
    val afterClick = match.instructionMatches.first().index + 1 + registerCopies
    click.addInstructionsWithLabels(
        afterClick,
        """
            move-object/from16 v0, p0
            iget-object v1, v0, ${descriptor(key)}
            iget-object v0, v0, ${descriptor(context)}
            invoke-static { v1, v0 }, $PATCHES_MENU->openPreference(Ljava/lang/String;$CONTEXT)Z
            move-result v0
            if-eqz v0, :stock
            return-void
        """,
        ExternalLabel("stock", click.getInstruction(afterClick)),
    )
}

private fun resolveMenuResources() {
    copyResources(
        "pepper",
        ResourceGroup(
            "drawable",
            "hx_pepper_ic_extension.xml",
            "hx_pepper_ic_info.xml",
            "hx_pepper_ic_reset.xml",
        ),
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
    mutableClassDefBy(PATCHES_SETTINGS).replaceResourceIdStubs(
        ResourceType.STRING,
        mapOf("navigateUpId" to "abc_action_bar_up_description"),
    )
}
