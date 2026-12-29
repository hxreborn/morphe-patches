/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.weather24.misc.settings

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.addAppliedPatchMetadata
import app.morphe.patches.shared.misc.extension.sharedPatchesAboutExtensionPatch
import app.morphe.patches.shared.misc.extension.weather24SettingsExtensionPatch
import app.morphe.patches.shared.misc.hostedcomponents.CORE_COMPONENT_FACTORY
import app.morphe.patches.shared.misc.hostedcomponents.ComponentHost
import app.morphe.patches.shared.misc.hostedcomponents.HostedComponents
import app.morphe.patches.shared.misc.hostedcomponents.TRANSLUCENT_THEME
import app.morphe.patches.shared.misc.hostedcomponents.declarePublicResources
import app.morphe.patches.shared.misc.patchesmenu.addAboutRow
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import app.morphe.util.ResourceGroup
import app.morphe.util.asSequence
import app.morphe.util.copyResources
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction3rc
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

private const val WEATHER24_EXTENSION_PACKAGE = "Lapp/hxreborn/extension/weather24/"
private const val PATCH_SETTINGS_CLASS = "${WEATHER24_EXTENSION_PACKAGE}PatchSettings;"
private const val APPLIED_PATCHES_CLASS = "${WEATHER24_EXTENSION_PACKAGE}settings/AppliedPatches;"
private const val SETTINGS_STYLE_CLASS = "${WEATHER24_EXTENSION_PACKAGE}settings/SettingsStyle;"
private const val SETTINGS_ACTIVITY_CLASS = "${WEATHER24_EXTENSION_PACKAGE}settings/PatchesSettingsActivity;"
private const val PATCHES_MENU_CLASS = "${WEATHER24_EXTENSION_PACKAGE}settings/PatchesMenu;"
private const val SETTINGS_ACTIVITY = "app.hxreborn.extension.weather24.settings.PatchesSettingsActivity"
private const val PATCHES_PREFERENCE = "app.hxreborn.extension.weather24.settings.PatchesPreference"
private const val SETTINGS_ROW_TITLE = "hxreborn patches"
private const val SETTINGS_ROW_ICON = "hx_weather24_ic_settings"
private const val SETTINGS_THEME = "WetterModern.Preferences"
private const val PREFERENCES_FILE = "res/xml/preferences.xml"
private const val FUNCTIONS_CATEGORY_KEY = "@string/prefs_key_functions"
private const val NAVIGATION_CLASS = "Lcom/wetter/shared/ui/SettingsEndContent\$Navigation;"
private const val COMPOSER_CLASS = "Landroidx/compose/runtime/Composer;"
private const val ITEM_CALL_REGISTERS = 13
private const val ITEM_DEFAULT_ARGUMENTS = 0x6d

internal const val HIDE_FORECAST_VIDEOS = "hide_forecast_videos"
internal const val HIDE_SKI_AREAS = "hide_ski_areas"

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

internal fun MutableMethod.clearArgument(argument: String, key: String) = addInstructionsWithLabels(
    0,
    """
        ${skipWhenOff(key, "stock")}
        const/4 $argument, 0x0
    """,
    ExternalLabel("stock", getInstruction(0)),
)

private fun addComposeSettingsRow(icon: Long) {
    val method = FunctionsCardRowsFingerprint.method
    val lastItem = method.instructions.withIndex().last { (_, instruction) ->
        val called = instruction.getReference<MethodReference>()
        called?.definingClass == SETTINGS_ITEM_CLASS && called.name.startsWith("SettingsItem-")
    }
    val call = lastItem.value as Instruction3rc
    check(call.registerCount == ITEM_CALL_REGISTERS) { "The settings row takes ${call.registerCount} registers" }
    val itemCall = call.getReference<MethodReference>()
    val divider = method.instructions.firstNotNullOf { instruction ->
        instruction.getReference<MethodReference>()?.takeIf { it.name.startsWith("SettingsDividerItem-") }
    }
    val first = call.startRegister
    val composer = "v${first + 10}"
    fun argument(position: Int) = "v${first + position}"
    method.addInstructions(
        lastItem.index + 1,
        """
            const-wide/16 ${argument(0)}, 0x0
            const/4 ${argument(2)}, 0x0
            const/4 ${argument(3)}, 0x1
            invoke-static { ${argument(0)}, ${argument(1)}, $composer, ${argument(2)}, ${argument(3)} }, $divider
            invoke-static { }, Landroidx/compose/ui/platform/AndroidCompositionLocals_androidKt;->getLocalContext()Landroidx/compose/runtime/ProvidableCompositionLocal;
            move-result-object ${argument(0)}
            invoke-interface { $composer, ${argument(0)} }, $COMPOSER_CLASS->consume(Landroidx/compose/runtime/CompositionLocal;)Ljava/lang/Object;
            move-result-object ${argument(0)}
            check-cast ${argument(0)}, Landroid/content/Context;
            new-instance ${argument(9)}, $PATCHES_MENU_CLASS
            invoke-direct { ${argument(9)}, ${argument(0)} }, $PATCHES_MENU_CLASS-><init>(Landroid/content/Context;)V
            const/4 ${argument(0)}, 0x0
            new-instance ${argument(8)}, $NAVIGATION_CLASS
            invoke-direct { ${argument(8)}, ${argument(0)} }, $NAVIGATION_CLASS-><init>(Ljava/lang/String;)V
            const ${argument(1)}, $icon
            invoke-static { ${argument(1)} }, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
            move-result-object ${argument(1)}
            const/4 ${argument(2)}, 0x0
            const-wide/16 ${argument(3)}, 0x0
            const-string ${argument(5)}, "$SETTINGS_ROW_TITLE"
            const/4 ${argument(6)}, 0x0
            const/4 ${argument(7)}, 0x0
            const/4 ${argument(11)}, 0x0
            const/16 ${argument(12)}, $ITEM_DEFAULT_ARGUMENTS
            invoke-static/range { ${argument(0)} .. ${argument(12)} }, $itemCall
        """,
    )
}

internal val patchesSettingsPatch = patch {
    dependsOn(weather24SettingsExtensionPatch, sharedPatchesAboutExtensionPatch, hostedComponents.patch)

    execute {
        hostedComponents.host(SETTINGS_ACTIVITY, settingsHostActivity)
        addAboutRow(AppCompatibilities.WEATHER24)
        copyResources(
            "weather24",
            ResourceGroup(
                "drawable",
                "hx_weather24_ic_history.xml",
                "hx_weather24_ic_video.xml",
                "$SETTINGS_ROW_ICON.xml",
            ),
        )
        mutableClassDefBy(SETTINGS_STYLE_CLASS)
            .replaceResourceIdStubs(ResourceType.DRAWABLE, mapOf("backIconDrawable" to "ic_arrow_back_black_24"))
        mutableClassDefBy(SETTINGS_ACTIVITY_CLASS)
            .replaceResourceIdStubs(ResourceType.STYLE, mapOf("settingsThemeStyle" to SETTINGS_THEME))
        addComposeSettingsRow(declarePublicResources("drawable", listOf(SETTINGS_ROW_ICON)).getValue(SETTINGS_ROW_ICON))

        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0) as Element
            val activity = manifest.createElement("activity")
            activity.setAttribute("android:name", SETTINGS_ACTIVITY)
            activity.setAttribute("android:exported", "false")
            activity.setAttribute("android:theme", "@style/$SETTINGS_THEME")
            application.appendChild(activity)
        }

        document(PREFERENCES_FILE).use { preferences ->
            val functions = preferences.getElementsByTagName("PreferenceCategory").asSequence()
                .filterIsInstance<Element>().single { it.getAttribute("android:key") == FUNCTIONS_CATEGORY_KEY }
            val row = preferences.createElement(PATCHES_PREFERENCE)
            row.setAttribute("android:title", SETTINGS_ROW_TITLE)
            functions.appendChild(row)
        }
    }
}
