/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.localsend.misc.settings

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patches.all.misc.resources.addAppResources
import app.morphe.patches.all.misc.resources.addResourcesPatch
import app.morphe.patches.localsend.misc.DEFAULT_CATEGORY
import app.morphe.patches.localsend.misc.MENU_STYLE
import app.morphe.patches.localsend.misc.NO_TASK_AFFINITY
import app.morphe.patches.localsend.misc.SHORTCUTS_RESOURCE
import app.morphe.patches.localsend.misc.application
import app.morphe.patches.localsend.misc.launcherActivity
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.addAppliedPatchMetadata
import app.morphe.patches.shared.misc.extension.localsendSettingsExtensionPatch
import app.morphe.patches.shared.misc.extension.sharedPatchesAboutExtensionPatch
import app.morphe.patches.shared.misc.hostedcomponents.declarePublicStyle
import app.morphe.patches.shared.misc.hostedcomponents.replaceThemeStub
import app.morphe.patches.shared.misc.patchesmenu.addAboutRow
import app.morphe.patches.shared.misc.requireStandardInstall
import app.morphe.util.ResourceGroup
import app.morphe.util.adoptChild
import app.morphe.util.copyResources

private const val EXTENSION = "Lapp/hxreborn/extension/localsend/"
private const val APPLIED_PATCHES_CLASS = "${EXTENSION}settings/AppliedPatches;"
private const val ACTIVITY_CLASS = "${EXTENSION}settings/PatchesSettingsActivity;"
private const val ACTIVITY = "app.hxreborn.extension.localsend.settings.PatchesSettingsActivity"
private const val APPLICATION_PREFERENCES_ACTION = "android.intent.action.APPLICATION_PREFERENCES"
private const val TILE_PREFERENCES_ACTION = "android.service.quicksettings.action.QS_TILE_PREFERENCES"
private val ICONS = arrayOf(
    "hx_localsend_ic_back.xml",
    "hx_localsend_ic_receive.xml",
    "hx_localsend_ic_timer.xml",
    "hx_localsend_ic_notification.xml",
    "hx_localsend_ic_text.xml",
    "hx_localsend_ic_clipboard.xml",
    "hx_localsend_ic_tile.xml",
    "hx_localsend_ic_pin.xml",
    "hx_localsend_ic_file_copy.xml",
    "hx_localsend_ic_light_mode.xml",
)

internal fun markPatchApplied(key: String, patch: Patch) = addAppliedPatchMetadata(APPLIED_PATCHES_CLASS, key, patch, withDescription = false)

private fun addMenuStyle(qualifier: String, dark: Boolean) {
    val parent = if (dark) "Theme.DeviceDefault.NoActionBar" else "Theme.DeviceDefault.Light.NoActionBar"
    val background = if (dark) "#FF121212" else "#FFF6F6F6"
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
            android:shortcutShortLabel="@string/hx_localsend_menu_shortcut">
            <intent
                android:action="android.intent.action.VIEW"
                android:targetPackage="$packageName"
                android:targetClass="$ACTIVITY" />
        </shortcut>
    </shortcuts>
""".trimIndent()

private fun org.w3c.dom.Document.declareMenuActivity() {
    launcherActivity().adoptChild("meta-data") {
        setAttribute("android:name", "android.app.shortcuts")
        setAttribute("android:resource", "@xml/$SHORTCUTS_RESOURCE")
    }
    val application = application()
    application.adoptChild("activity") {
        setAttribute("android:name", ACTIVITY)
        setAttribute("android:exported", "true")
        setAttribute("android:taskAffinity", NO_TASK_AFFINITY)
        setAttribute("android:theme", "@style/$MENU_STYLE")
        listOf(APPLICATION_PREFERENCES_ACTION, TILE_PREFERENCES_ACTION).forEach { action ->
            adoptChild("intent-filter") {
                adoptChild("action") { setAttribute("android:name", action) }
                adoptChild("category") { setAttribute("android:name", DEFAULT_CATEGORY) }
            }
        }
    }
}

internal val patchesSettingsPatch = patch {
    dependsOn(localsendSettingsExtensionPatch, sharedPatchesAboutExtensionPatch, addResourcesPatch)
    availability(requireStandardInstall)

    execute {
        addAppResources("localsend")
        addAboutRow(AppCompatibilities.LOCALSEND)
        copyResources("localsend", ResourceGroup("drawable", *ICONS))
        addMenuStyle("values", dark = false)
        addMenuStyle("values-night", dark = true)
        mutableClassDefBy(ACTIVITY_CLASS).replaceThemeStub("menuTheme", declarePublicStyle(MENU_STYLE))
        resourceFile("res/xml/$SHORTCUTS_RESOURCE.xml")
            .writeText(shortcutsXml(checkNotNull(AppCompatibilities.LOCALSEND.packageName)))
        document("AndroidManifest.xml").use { it.declareMenuActivity() }
    }
}
