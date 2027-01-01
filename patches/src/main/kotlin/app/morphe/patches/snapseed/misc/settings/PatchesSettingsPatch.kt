/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.snapseed.misc.settings

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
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
import app.morphe.patches.shared.misc.extension.snapseedSettingsExtensionPatch
import app.morphe.patches.shared.misc.hostedcomponents.CORE_COMPONENT_FACTORY
import app.morphe.patches.shared.misc.hostedcomponents.ComponentHost
import app.morphe.patches.shared.misc.hostedcomponents.HostedComponents
import app.morphe.patches.shared.misc.hostedcomponents.TRANSLUCENT_THEME
import app.morphe.patches.shared.misc.manifest.addPrivateActivity
import app.morphe.patches.shared.misc.patchesmenu.addAboutRow
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import app.morphe.util.ResourceGroup
import app.morphe.util.copyResources
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val SNAPSEED_EXTENSION_PACKAGE = "Lapp/hxreborn/extension/snapseed/"
private const val PATCH_SETTINGS_CLASS = "${SNAPSEED_EXTENSION_PACKAGE}PatchSettings;"
private const val APPLIED_PATCHES_CLASS = "${SNAPSEED_EXTENSION_PACKAGE}settings/AppliedPatches;"
private const val PATCHES_MENU_CLASS = "${SNAPSEED_EXTENSION_PACKAGE}settings/PatchesMenu;"
private const val SETTINGS_ACTIVITY_CLASS = "${SNAPSEED_EXTENSION_PACKAGE}settings/PatchesSettingsActivity;"
private const val SETTINGS_STYLE_CLASS = "${SNAPSEED_EXTENSION_PACKAGE}settings/SettingsStyle;"
private const val SETTINGS_ACTIVITY = "app.hxreborn.extension.snapseed.settings.PatchesSettingsActivity"
private const val SETTINGS_ROW_TITLE = "hxreborn patches"
private const val ON_CLICK_CLASS = "Lkotlin/jvm/functions/Function0;"

internal const val FILE_BROWSER = "file_browser"
internal const val RECENT_PHOTOS = "recent_photos"
internal const val CROP_RATIOS = "crop_ratios"
internal const val AUTO_BUTTON = "auto_button"
internal const val EXPORT_FOLDER = "export_folder"
internal const val EXPORT_SIZES = "export_sizes"
internal const val HIDDEN_FEATURES = "hidden_features"
internal const val MISSING_FEATURES = "missing_features"
internal const val PLAIN_FONT = "plain_font"
internal const val DISABLE_PROMPTS = "disable_prompts"
internal const val DISABLE_ANALYTICS = "disable_analytics"

private val settingsHostActivity = ComponentHost(
    "activity",
    "com.google.android.gms.common.api.GoogleApiActivity",
    mapOf("theme" to TRANSLUCENT_THEME),
)
private val hostedComponents = HostedComponents(CORE_COMPONENT_FACTORY)

internal fun markPatchApplied(key: String, patch: Patch) = addAppliedPatchMetadata(APPLIED_PATCHES_CLASS, key, patch)

internal fun skipWhenOff(setting: String, register: String, offLabel: String) = """
    const-string $register, "$setting"
    invoke-static { $register }, $PATCH_SETTINGS_CLASS->isEnabled(Ljava/lang/String;)Z
    move-result $register
    if-eqz $register, :$offLabel
"""

internal fun MutableMethod.returnEarlyWhenOn(settings: List<String>, value: Int, returnInstruction: String = "return") =
    addInstructionsWithLabels(
        0,
        """
            ${settings.joinToString("\n") { skipWhenOff(it, "v0", "host") }}
            const/4 v0, $value
            $returnInstruction v0
        """,
        ExternalLabel("host", getInstruction(0)),
    )

private fun addSettingsRow() {
    val method = ToolsSectionFingerprint.method
    val (_, row) = ToolsSectionFingerprint.instructionMatches
    val title = row.getInstruction<RegisterRangeInstruction>().startRegister
    val rowMethod = row.instruction.getReference<MethodReference>()!!
    val onClick = title + rowMethod.parameterTypes.indexOfFirst { it.toString() == ON_CLICK_CLASS }
    method.addInstructions(
        row.index + 1,
        """
            const-string v$title, "$SETTINGS_ROW_TITLE"
            const-class v$onClick, $ON_CLICK_CLASS
            invoke-static { v$onClick }, $PATCHES_MENU_CLASS->settingsRowOnClick(Ljava/lang/Class;)Ljava/lang/Object;
            move-result-object v$onClick
            check-cast v$onClick, $ON_CLICK_CLASS
            invoke-static/range { v$title .. v${title + rowMethod.parameterTypes.size - 1} }, $rowMethod
        """,
    )
}

internal val patchesSettingsPatch = patch {
    dependsOn(snapseedSettingsExtensionPatch, sharedPatchesAboutExtensionPatch, hostedComponents.patch)

    execute {
        hostedComponents.host(SETTINGS_ACTIVITY, settingsHostActivity)
        addAboutRow(AppCompatibilities.SNAPSEED)
        copyResources(
            "snapseed",
            ResourceGroup(
                "drawable",
                "hx_snapseed_ic_analytics.xml",
                "hx_snapseed_ic_auto.xml",
                "hx_snapseed_ic_crop.xml",
                "hx_snapseed_ic_export_sizes.xml",
                "hx_snapseed_ic_folder.xml",
                "hx_snapseed_ic_folder_open.xml",
                "hx_snapseed_ic_font.xml",
                "hx_snapseed_ic_hidden_features.xml",
                "hx_snapseed_ic_missing_features.xml",
                "hx_snapseed_ic_prompts.xml",
                "hx_snapseed_ic_recent_photos.xml",
            ),
        )
        mutableClassDefBy(SETTINGS_STYLE_CLASS)
            .replaceResourceIdStubs(ResourceType.DRAWABLE, mapOf("backIconDrawable" to "gs_arrow_back_vd_theme_24"))
        document("AndroidManifest.xml").use {
            it.addPrivateActivity(SETTINGS_ACTIVITY, "@android:style/Theme.DeviceDefault.NoActionBar")
        }
        addSettingsRow()
        SettingsScreenFingerprint.method.addInstruction(
            SettingsScreenFingerprint.instructionMatches.single().index + 1,
            "invoke-static { p0 }, $SETTINGS_ACTIVITY_CLASS->rememberNightMode(Landroid/content/Context;)V",
        )
    }
}
