/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.oneweather.misc.settings

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.addAppliedPatchMetadata
import app.morphe.patches.shared.misc.extension.oneWeatherSettingsExtensionPatch
import app.morphe.patches.shared.misc.extension.sharedPatchesAboutExtensionPatch
import app.morphe.patches.shared.misc.hostedcomponents.CORE_COMPONENT_FACTORY
import app.morphe.patches.shared.misc.hostedcomponents.ComponentHost
import app.morphe.patches.shared.misc.hostedcomponents.HostedComponents
import app.morphe.patches.shared.misc.hostedcomponents.TRANSLUCENT_THEME
import app.morphe.patches.shared.misc.hostedcomponents.declarePublicResources
import app.morphe.patches.shared.misc.patchesmenu.addAboutRow
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import app.morphe.util.ResourceGroup
import app.morphe.util.copyResources
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import org.w3c.dom.Element

internal const val ONE_WEATHER_EXTENSION_PACKAGE = "Lapp/hxreborn/extension/oneweather/"
private const val PATCH_SETTINGS_CLASS = "${ONE_WEATHER_EXTENSION_PACKAGE}PatchSettings;"
private const val APPLIED_PATCHES_CLASS = "${ONE_WEATHER_EXTENSION_PACKAGE}settings/AppliedPatches;"
private const val SETTINGS_STYLE_CLASS = "${ONE_WEATHER_EXTENSION_PACKAGE}settings/SettingsStyle;"
private const val SETTINGS_ACTIVITY_CLASS = "${ONE_WEATHER_EXTENSION_PACKAGE}settings/PatchesSettingsActivity;"
private const val PATCHES_MENU_CLASS = "${ONE_WEATHER_EXTENSION_PACKAGE}settings/PatchesMenu;"
private const val SETTINGS_ACTIVITY = "app.hxreborn.extension.oneweather.settings.PatchesSettingsActivity"
private const val SETTINGS_ROW_KEY = "hx_patches"
private const val SETTINGS_ROW_TITLE = "hxreborn patches"
private const val SETTINGS_ROW_ICON = "hx_oneweather_ic_patches"
private const val SETTINGS_THEME = "SettingTheme"

private val settingsHostActivity = ComponentHost(
    "activity",
    "com.google.android.gms.common.api.GoogleApiActivity",
    mapOf("theme" to TRANSLUCENT_THEME),
)
private val hostedComponents = HostedComponents(CORE_COMPONENT_FACTORY)

internal fun markPatchApplied(key: String, patch: Patch) = addAppliedPatchMetadata(APPLIED_PATCHES_CLASS, key, patch)

internal fun skipWhenOff(key: String, label: String) = """
    const-string t0, "$key"
    invoke-static { t0 }, $PATCH_SETTINGS_CLASS->isEnabled(Ljava/lang/String;)Z
    move-result t0
    if-eqz t0, :$label
"""

private fun addSettingsRow(icon: Long) = SettingsRowsFingerprint.match().let { match ->
    val (_, _, addDivider, themeRow) = match.instructionMatches
    val divider = addDivider.getInstruction<FiveRegisterInstruction>()
    val items = "v${divider.registerC}"

    match.method.addInstructions(
        themeRow.index,
        """
            invoke-virtual/range { p0 .. p0 }, Landroidx/fragment/app/Fragment;->requireContext()Landroid/content/Context;
            move-result-object t0
            new-instance t1, $PATCHES_MENU_CLASS
            invoke-direct { t1, t0 }, $PATCHES_MENU_CLASS-><init>(Landroid/content/Context;)V
            const-string t0, "$SETTINGS_ROW_KEY"
            const t2, $icon
            const-string t3, "$SETTINGS_ROW_TITLE"
            new-instance t4, $SETTINGS_ROW_CLASS
            invoke-direct { t4, t0, t2, t3, t1 }, $SETTINGS_ROW_CLASS-><init>(Ljava/lang/String;ILjava/lang/String;Lkotlin/jvm/functions/Function0;)V
            invoke-interface { $items, t4 }, Ljava/util/List;->add(Ljava/lang/Object;)Z
            invoke-interface { $items, v${divider.registerD} }, Ljava/util/List;->add(Ljava/lang/Object;)Z
        """,
    )
}

internal val patchesSettingsPatch = patch {
    dependsOn(oneWeatherSettingsExtensionPatch, sharedPatchesAboutExtensionPatch, hostedComponents.patch)

    execute {
        hostedComponents.host(SETTINGS_ACTIVITY, settingsHostActivity)
        addAboutRow(AppCompatibilities.ONE_WEATHER)
        copyResources(
            "oneweather",
            ResourceGroup(
                "drawable",
                "hx_oneweather_ic_news.xml",
                "hx_oneweather_ic_prompts.xml",
                "hx_oneweather_ic_shorts.xml",
                "hx_oneweather_ic_skyla.xml",
                "hx_oneweather_ic_sponsored.xml",
                "hx_oneweather_ic_today_cards.xml",
                "hx_oneweather_ic_wildfire.xml",
                "$SETTINGS_ROW_ICON.xml",
            ),
        )
        mutableClassDefBy(SETTINGS_STYLE_CLASS)
            .replaceResourceIdStubs(ResourceType.DRAWABLE, mapOf("backIconDrawable" to "ic_arrow_back"))
        mutableClassDefBy(SETTINGS_ACTIVITY_CLASS)
            .replaceResourceIdStubs(ResourceType.STYLE, mapOf("settingsThemeStyle" to SETTINGS_THEME))
        addSettingsRow(declarePublicResources("drawable", listOf(SETTINGS_ROW_ICON)).getValue(SETTINGS_ROW_ICON))

        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0) as Element
            val activity = manifest.createElement("activity")
            activity.setAttribute("android:name", SETTINGS_ACTIVITY)
            activity.setAttribute("android:exported", "false")
            activity.setAttribute("android:theme", "@style/$SETTINGS_THEME")
            application.appendChild(activity)
        }
    }
}
