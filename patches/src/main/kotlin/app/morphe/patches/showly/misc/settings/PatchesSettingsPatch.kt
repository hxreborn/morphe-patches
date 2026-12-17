/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.showly.misc.settings

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.addAppliedPatchMetadata
import app.morphe.patches.shared.misc.extension.sharedPatchesAboutExtensionPatch
import app.morphe.patches.shared.misc.extension.showlySettingsExtensionPatch
import app.morphe.patches.shared.misc.glass.FLOATING_BAR_ICONS
import app.morphe.patches.shared.misc.hostedcomponents.CORE_COMPONENT_FACTORY
import app.morphe.patches.shared.misc.hostedcomponents.ComponentHost
import app.morphe.patches.shared.misc.hostedcomponents.HostedComponents
import app.morphe.patches.shared.misc.hostedcomponents.TRANSLUCENT_THEME
import app.morphe.patches.shared.misc.patchesmenu.addAboutRow
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import app.morphe.util.ResourceGroup
import app.morphe.util.asSequence
import app.morphe.util.copyResources
import org.w3c.dom.Element
import java.util.logging.Logger

private const val SHOWLY_EXTENSION_PACKAGE = "Lapp/hxreborn/extension/showly/"
private const val APPLIED_PATCHES_CLASS = "${SHOWLY_EXTENSION_PACKAGE}settings/AppliedPatches;"
private const val SETTINGS_STYLE_CLASS = "${SHOWLY_EXTENSION_PACKAGE}settings/SettingsStyle;"
private const val SETTINGS_ACTIVITY_CLASS = "${SHOWLY_EXTENSION_PACKAGE}settings/PatchesSettingsActivity;"
private const val NAVIGATION_PREVIEW_CLASS = "${SHOWLY_EXTENSION_PACKAGE}navigation/NavigationBarPreview;"
private const val SETTINGS_ACTIVITY = "app.hxreborn.extension.showly.settings.PatchesSettingsActivity"
private const val SETTINGS_ROW = "app.hxreborn.extension.showly.settings.PatchesMenuRow"
private const val SETTINGS_ROW_TITLE = "hxreborn patches"
private const val SETTINGS_ROW_SUMMARY = "Settings and details of the applied patches"
private const val SETTINGS_THEME = "AppTheme"
private const val MISC_SETTINGS_LAYOUT = "res/layout/fragment_settings_misc.xml"
private const val ANCHOR_ROW_ID = "@id/settingsDeleteCache"
private val ICON_RESOURCES = arrayOf(
    "hx_showly_ic_blur.xml",
    "hx_showly_ic_bottom_navigation.xml",
    "hx_showly_ic_labels.xml",
    "hx_showly_ic_opacity.xml",
    "hx_showly_ic_reset.xml",
    "hx_showly_ic_search.xml",
    "hx_showly_ic_tune.xml",
)
private val settingsHostActivity = ComponentHost(
    "activity",
    "com.google.android.gms.common.api.GoogleApiActivity",
    mapOf("theme" to TRANSLUCENT_THEME),
)
private val hostedComponents = HostedComponents(CORE_COMPONENT_FACTORY)

private val logger = Logger.getLogger("app.morphe.patches.showly.misc.settings")

internal fun markPatchApplied(key: String, patch: Patch) = addAppliedPatchMetadata(APPLIED_PATCHES_CLASS, key, patch)

internal val patchesSettingsPatch = patch {
    dependsOn(showlySettingsExtensionPatch, sharedPatchesAboutExtensionPatch, hostedComponents.patch)

    execute {
        hostedComponents.host(SETTINGS_ACTIVITY, settingsHostActivity)
        addAboutRow(AppCompatibilities.SHOWLY)
        copyResources(
            "showly",
            ResourceGroup("drawable", *ICON_RESOURCES, *FLOATING_BAR_ICONS.map { "hx_showly_ic_$it.xml" }.toTypedArray()),
        )
        mutableClassDefBy(SETTINGS_STYLE_CLASS).apply {
            replaceResourceIdStubs(ResourceType.COLOR, mapOf("accentColor" to "colorAccent"))
            replaceResourceIdStubs(ResourceType.DRAWABLE, mapOf("backIconDrawable" to "ic_arrow_back"))
        }
        mutableClassDefBy(SETTINGS_ACTIVITY_CLASS)
            .replaceResourceIdStubs(ResourceType.STYLE, mapOf("settingsThemeStyle" to SETTINGS_THEME))
        mutableClassDefBy(NAVIGATION_PREVIEW_CLASS).apply {
            replaceResourceIdStubs(ResourceType.DRAWABLE, mapOf("bottomMenuBackground" to "bg_bottom_menu"))
            replaceResourceIdStubs(ResourceType.DIMEN, mapOf("bottomMenuHeight" to "bottomNavigationHeight"))
        }

        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0) as Element
            val activity = manifest.createElement("activity")
            activity.setAttribute("android:name", SETTINGS_ACTIVITY)
            activity.setAttribute("android:exported", "false")
            activity.setAttribute("android:theme", "@style/$SETTINGS_THEME")
            application.appendChild(activity)
        }

        document(MISC_SETTINGS_LAYOUT).use { layout ->
            val anchor = layout.getElementsByTagName("*").asSequence().filterIsInstance<Element>()
                .singleOrNull { it.getAttribute("android:id") == ANCHOR_ROW_ID }
            if (anchor == null) {
                logger.warning("Skipped the patches settings row: $ANCHOR_ROW_ID is not in $MISC_SETTINGS_LAYOUT")
                return@use
            }
            val row = layout.createElement(SETTINGS_ROW)
            row.setAttribute("android:layout_width", "match_parent")
            row.setAttribute("style", "@style/Settings.ItemLayout")
            val title = layout.createElement("TextView")
            title.setAttribute("android:text", SETTINGS_ROW_TITLE)
            title.setAttribute("style", "@style/Settings.Title")
            row.appendChild(title)
            val summary = layout.createElement("TextView")
            summary.setAttribute("android:text", SETTINGS_ROW_SUMMARY)
            summary.setAttribute("style", "@style/Settings.Summary")
            row.appendChild(summary)
            anchor.parentNode.insertBefore(row, anchor.nextSibling)
        }
    }
}
