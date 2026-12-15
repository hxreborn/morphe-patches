/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.hiddensettings.misc.settings

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patches.all.misc.resources.addAppResources
import app.morphe.patches.all.misc.resources.addResourcesPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.addAppliedPatchMetadata
import app.morphe.patches.shared.misc.extension.hiddenSettingsSettingsExtensionPatch
import app.morphe.patches.shared.misc.extension.sharedPatchesAboutExtensionPatch
import app.morphe.patches.shared.misc.hostedcomponents.declarePublicStyle
import app.morphe.patches.shared.misc.hostedcomponents.replaceThemeStub
import app.morphe.patches.shared.misc.patchesmenu.addAboutRow
import app.morphe.util.ResourceGroup
import app.morphe.util.adoptChild
import app.morphe.util.asSequence
import app.morphe.util.copyResources
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val EXTENSION = "Lapp/hxreborn/extension/hiddensettings/"
private const val APPLIED_PATCHES_CLASS = "${EXTENSION}settings/AppliedPatches;"
private const val ACTIVITY_CLASS = "${EXTENSION}settings/PatchesSettingsActivity;"
private const val ACTIVITY = "app.hxreborn.extension.hiddensettings.settings.PatchesSettingsActivity"
private const val LAUNCHER_ACTIVITY = "com.ceyhan.sets.MainActivity"
private const val MENU_STYLE = "hx_hiddensettings_menu"
private const val SHORTCUTS_RESOURCE = "hx_hiddensettings_shortcuts"
private const val APPLICATION_PREFERENCES_ACTION = "android.intent.action.APPLICATION_PREFERENCES"
private const val DEFAULT_CATEGORY = "android.intent.category.DEFAULT"
private val ICONS = arrayOf(
    "hx_hiddensettings_ic_back.xml",
    "hx_hiddensettings_ic_reset.xml",
    "hx_hiddensettings_ic_theme.xml",
)

internal fun markPatchApplied(key: String, patch: Patch) =
    addAppliedPatchMetadata(APPLIED_PATCHES_CLASS, key, patch, withDescription = false)

private fun addMenuStyle(qualifier: String, dark: Boolean) {
    val parent = if (dark) "Theme.DeviceDefault.NoActionBar" else "Theme.DeviceDefault.Light.NoActionBar"
    val background = if (dark) "#FF1E1F25" else "#FFF5F5F7"
    document("res/$qualifier/styles.xml").use { styles ->
        val style = styles.createElement("style")
        style.setAttribute("name", MENU_STYLE)
        style.setAttribute("parent", "@android:style/$parent")
        mapOf(
            "android:statusBarColor" to background,
            "android:navigationBarColor" to background,
            "android:windowLightStatusBar" to (!dark).toString(),
        ).forEach { (name, value) ->
            val item = styles.createElement("item")
            item.setAttribute("name", name)
            item.textContent = value
            style.appendChild(item)
        }
        styles.documentElement.appendChild(style)
    }
}

private fun shortcutsXml(packageName: String) = """
    <shortcuts xmlns:android="http://schemas.android.com/apk/res/android">
        <shortcut
            android:shortcutId="patches"
            android:enabled="true"
            android:shortcutShortLabel="@string/hx_hiddensettings_menu_shortcut">
            <intent
                android:action="android.intent.action.VIEW"
                android:targetPackage="$packageName"
                android:targetClass="$ACTIVITY" />
        </shortcut>
    </shortcuts>
""".trimIndent()

private fun Document.declareMenuActivity() {
    val activities = getElementsByTagName("activity").asSequence().filterIsInstance<Element>()
    val launcher = activities.singleOrNull { it.getAttribute("android:name") == LAUNCHER_ACTIVITY }
        ?: throw PatchException("Expected the $LAUNCHER_ACTIVITY launcher activity")
    launcher.adoptChild("meta-data") {
        setAttribute("android:name", "android.app.shortcuts")
        setAttribute("android:resource", "@xml/$SHORTCUTS_RESOURCE")
    }
    (getElementsByTagName("application").item(0) as Element).adoptChild("activity") {
        setAttribute("android:name", ACTIVITY)
        setAttribute("android:exported", "true")
        setAttribute("android:theme", "@style/$MENU_STYLE")
        adoptChild("intent-filter") {
            adoptChild("action") { setAttribute("android:name", APPLICATION_PREFERENCES_ACTION) }
            adoptChild("category") { setAttribute("android:name", DEFAULT_CATEGORY) }
        }
    }
}

internal val patchesSettingsPatch = patch {
    dependsOn(hiddenSettingsSettingsExtensionPatch, sharedPatchesAboutExtensionPatch, addResourcesPatch)

    execute {
        addAppResources("hiddensettings")
        addAboutRow(AppCompatibilities.HIDDEN_SETTINGS)
        copyResources("hiddensettings", ResourceGroup("drawable", *ICONS))
        addMenuStyle("values", dark = false)
        addMenuStyle("values-night", dark = true)
        mutableClassDefBy(ACTIVITY_CLASS).replaceThemeStub("menuTheme", declarePublicStyle(MENU_STYLE))
        resourceFile("res/xml/$SHORTCUTS_RESOURCE.xml")
            .writeText(shortcutsXml(checkNotNull(AppCompatibilities.HIDDEN_SETTINGS.packageName)))
        document("AndroidManifest.xml").use { it.declareMenuActivity() }
    }
}
