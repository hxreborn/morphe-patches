/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.botim.misc.settings

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.util.getReference
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.addAppliedPatchMetadata
import app.morphe.patches.shared.misc.extension.botimSettingsExtensionPatch
import app.morphe.patches.shared.misc.extension.sharedPatchesAboutExtensionPatch
import app.morphe.patches.shared.misc.patchesmenu.addAboutRow
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import app.morphe.util.ResourceGroup
import app.morphe.util.copyResources
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val BOTIM_PATCH_SETTINGS_CLASS = "Lapp/hxreborn/extension/botim/PatchSettings;"
private const val SETTINGS_PACKAGE = "Lapp/hxreborn/extension/botim/settings/"
private const val APPLIED_PATCHES_CLASS = "${SETTINGS_PACKAGE}AppliedPatches;"
private const val PATCHES_MENU_CLASS = "${SETTINGS_PACKAGE}PatchesMenu;"
private const val SETTINGS_STYLE_CLASS = "${SETTINGS_PACKAGE}SettingsStyle;"
private const val APPLICATION_CLASS = "Lim/thebot/messenger/bot/BotApplication;"
private const val SETTINGS_PAGE = "assets/profile_main_page.json"
private val ICONS = listOf("ai", "all_tab", "home_sections", "home_tab", "logging", "navigation")
    .map { "hx_botim_ic_$it.xml" }

internal fun markPatchApplied(key: String, patch: Patch) = addAppliedPatchMetadata(APPLIED_PATCHES_CLASS, key, patch, withDescription = false)

private fun attachSettings() = mutableClassDefBy(APPLICATION_CLASS).methods
    .single { it.name == "onCreate" && it.parameterTypes.isEmpty() }
    .addInstruction(0, "invoke-static/range { p0 .. p0 }, $BOTIM_PATCH_SETTINGS_CLASS->attach(Landroid/app/Application;)V")

private fun addPatchesRowHandler() {
    val match = SettingsPageHandlersFingerprint.match()
    val callIndex = match.instructionMatches.last().index
    match.method.apply {
        val call = getInstruction<FiveRegisterInstruction>(callIndex)
        val addHandler = descriptor(call.getReference<MethodReference>()!!)
        val name = call.registerD
        val onClick = call.registerE
        addInstructions(
            callIndex + 1,
            """
                new-instance v$onClick, $PATCHES_MENU_CLASS
                invoke-direct { v$onClick, p0 }, $PATCHES_MENU_CLASS-><init>(Landroid/app/Activity;)V
                const-string v$name, "$PATCHES_ROW_HANDLER"
                invoke-virtual { v${call.registerC}, v$name, v$onClick }, $addHandler
            """,
        )
    }
}

private fun matchHostStyle() = mutableClassDefBy(SETTINGS_STYLE_CLASS).apply {
    replaceResourceIdStubs(
        ResourceType.COLOR,
        mapOf(
            "screenBackgroundColor" to "background_neutral_primary",
            "cardBackgroundColor" to "background_neutral_secondary",
            "primaryTextColor" to "text_icon_neutral_primary",
            "secondaryTextColor" to "text_icon_neutral_secondary",
            "switchOnColor" to "toggle_active_bg_selected",
        ),
    )
    replaceResourceIdStubs(ResourceType.FONT, mapOf("regularFont" to "inter_regular", "mediumFont" to "inter_medium"))
    replaceResourceIdStubs(ResourceType.DRAWABLE, mapOf("backIconDrawable" to "arrow_narrow_left_line"))
}

internal val patchesSettingsPatch = patch {
    dependsOn(botimSettingsExtensionPatch, sharedPatchesAboutExtensionPatch)

    execute {
        attachSettings()
        addAboutRow(AppCompatibilities.BOTIM)
        copyResources("botim", ResourceGroup("drawable", *ICONS.toTypedArray()))
        matchHostStyle()
        resourceFile(SETTINGS_PAGE).apply { writeText(addPatchesRow(readText())) }
        addPatchesRowHandler()
    }
}
