/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.readera.shared

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.decode
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.readera.misc.fullscreen.RootPreferencesFingerprint
import app.morphe.patches.readera.misc.highlightcolors.QuoteColorIconFingerprint
import app.morphe.patches.readera.misc.highlightcolors.prefsReloadFingerprint
import app.morphe.patches.readera.misc.highlightcolors.prefsStoreFingerprint
import app.morphe.patches.shared.misc.hostedcomponents.CORE_COMPONENT_FACTORY
import app.morphe.patches.shared.misc.hostedcomponents.ComponentHost
import app.morphe.patches.shared.misc.hostedcomponents.HostedComponents
import app.morphe.patches.shared.misc.hostedcomponents.addStyle
import app.morphe.patches.shared.misc.hostedcomponents.replaceThemeStub
import app.morphe.patches.shared.misc.smali.replaceMethod
import app.morphe.util.asSequence
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element
import app.morphe.patches.shared.misc.extension.readeraSettingsExtensionPatch
import app.morphe.patches.shared.misc.extension.sharedPatchesAboutExtensionPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.patchesmenu.addAboutRow

internal const val READERA_SETTINGS = "Lapp/hxreborn/extension/readera/PatchSettings;"
private const val SETTINGS_ACTIVITY = "app.hxreborn.extension.readera.settings.PatchesSettingsActivity"
private const val SETTINGS_ACTIVITY_TYPE = "Lapp/hxreborn/extension/readera/settings/PatchesSettingsActivity;"
private const val SETTINGS_STYLE = "hx_readera_settings"
private const val SETTINGS_THEME = "@android:style/Theme.DeviceDefault.NoActionBar"
private const val PREFERENCES_ACTIVITY = "org.readera.pref.PrefsActivity"
internal val readEraScreenHost = ComponentHost("activity", "org.readera.AboutAppActivity")
internal val readEraHostedComponents = HostedComponents(CORE_COMPONENT_FACTORY)
private const val GENERAL_CATEGORY_TITLE = "General"
private val appliedExplanations = sortedMapOf<String, String>()
private val drawables = listOf(
    "back", "check", "share", "switch_thumb", "switch_thumb_on", "switch_thumb_off", "switch_track",
    "ic_contrast", "ic_palette", "ic_lock", "ic_notes", "ic_view_agenda", "ic_format_strikethrough", "ic_fullscreen",
    "ic_restart_alt", "ic_headphones", "ic_format_quote", "ic_content_copy",
    "ic_font_download", "ic_dictionary", "ic_format_color_text", "ic_description", "ic_view_module", "ic_toggle_on",
    "ic_bedtime", "ic_pin", "ic_photo_library", "ic_sticky_note_2", "ic_record_voice_over", "ic_notifications",
    "ic_hearing", "ic_do_not_disturb_on", "ic_search", "ic_graphic_eq", "ic_speed", "ic_fullscreen_exit",
)

internal fun registerReadEraPatch(name: String, explanation: String) {
    appliedExplanations[name] = explanation
}

internal val patchesSettingsPatch = patch {
    dependsOn(readeraSettingsExtensionPatch, sharedPatchesAboutExtensionPatch)
    dependsOn(
        disableSignatureChecksPatch,
        readEraHostedComponents.patch,
        patch {
            execute {
                val generalTitleName = stringNameByEnglishText(GENERAL_CATEGORY_TITLE)
                val screen = decode("res/xml/*.xml").single { path ->
                    resourceFile(path).readText().contains("<org.readera.pref.AboutReadEraPref")
                }
                document(screen).use { document ->
                    val general = document.documentElement.childNodes.asSequence().filterIsInstance<Element>()
                        .firstOrNull { it.tagName == "PreferenceCategory" }
                        ?: throw PatchException("No settings category in $screen")
                    val firstCategoryTitle = general.getAttribute("android:title")
                    if (firstCategoryTitle != "@string/$generalTitleName") {
                        throw PatchException(
                            "First settings category of $screen has title $firstCategoryTitle, " +
                                "expected @string/$generalTitleName ($GENERAL_CATEGORY_TITLE)",
                        )
                    }
                    val about = document.getElementsByTagName("org.readera.pref.AboutReadEraPref").asSequence().single() as Element
                    val row = document.createElement("Preference")
                    row.setAttribute("android:title", "hxreborn patches")
                    row.setAttribute("android:key", "hx_readera_patches_menu")
                    (0 until about.attributes.length).map { about.attributes.item(it) }.filter { it.nodeName.startsWith("app:") }.forEach {
                        row.setAttribute(it.nodeName, it.nodeValue)
                    }
                    val intent = document.createElement("intent")
                    intent.setAttribute("android:targetPackage", "org.readera")
                    intent.setAttribute("android:targetClass", SETTINGS_ACTIVITY)
                    row.appendChild(intent)
                    general.insertBefore(row, general.firstChild)
                }
                document("AndroidManifest.xml").use { document ->
                    val activity = document.createElement("activity")
                    activity.setAttribute("android:name", SETTINGS_ACTIVITY)
                    activity.setAttribute("android:exported", "false")
                    activity.setAttribute("android:theme", "@style/$SETTINGS_STYLE")
                    document.getElementsByTagName("application").item(0).appendChild(activity)
                }
                mutableClassDefBy(SETTINGS_ACTIVITY_TYPE)
                    .replaceThemeStub("menuTheme", addStyle(SETTINGS_STYLE, SETTINGS_THEME))
                drawables.forEach { name ->
                    val path = "readera/drawable/hx_readera_${name.lowercase()}.xml"
                    SettingsResources::class.java.getResourceAsStream("/$path")!!.use { input ->
                        resourceFile("res/drawable/hx_readera_${name.lowercase()}.xml").outputStream().use(input::copyTo)
                    }
                }
            }
        },
    )
    execute {
        appliedExplanations.clear()
        addAboutRow(AppCompatibilities.READERA)
        readEraHostedComponents.host(SETTINGS_ACTIVITY, readEraScreenHost)
        readEraHostedComponents.routeLaunchesFrom(PREFERENCES_ACTIVITY)
        RootPreferencesFingerprint.matchAll(1..1)
        val (settingsAccessor) = QuoteColorIconFingerprint.matchAll(1..1).single().instructionMatches
        val settingsClass = settingsAccessor.instruction.getReference<MethodReference>()!!.definingClass
        val store = prefsStoreFingerprint(settingsClass).matchAll(1..1).single().method
        val reload = prefsReloadFingerprint(settingsClass).matchAll(1..1).single().method
        mutableClassDefBy(READERA_SETTINGS).apply {
            replaceMethod(
                "nativePreferences", 1,
                """
                    invoke-static { }, $store
                    move-result-object v0
                    return-object v0
                """,
            )
            replaceMethod(
                "reloadNativeSettings", 0,
                """
                    invoke-static { }, $reload
                    return-void
                """,
            )
        }
    }

    finalize {
        mutableClassDefBy(READERA_SETTINGS).methods.single { it.name == "appliedPatches" }
            .returnEarly(appliedExplanations.entries.joinToString("\\n") { (name, explanation) -> "$name\\t$explanation" })
    }
}

private object SettingsResources
