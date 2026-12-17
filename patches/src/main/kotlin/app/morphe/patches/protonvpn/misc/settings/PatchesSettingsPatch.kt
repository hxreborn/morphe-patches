/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonvpn.misc.settings

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patches.protonvpn.misc.anchors.resourceFieldsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.proton.SettingsRowIcon
import app.morphe.patches.shared.misc.patchesmenu.addAboutRow
import app.morphe.patches.shared.misc.proton.PROTON_SCOPE
import app.morphe.patches.shared.misc.proton.addSettingsRowMethod
import app.morphe.patches.shared.misc.proton.attachPatchContext
import app.morphe.patches.shared.misc.proton.injectAppCompatDefaultNightMode
import app.morphe.patches.shared.misc.proton.VPN_SETTINGS_CLASS
import app.morphe.patches.shared.misc.proton.patchesSettingsActivityPatch
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import java.util.logging.Logger
import app.morphe.patches.shared.misc.extension.morpheLibraryCoreExtensionPatch
import app.morphe.patches.shared.misc.extension.protonSettingsThemeExtensionPatch
import app.morphe.patches.shared.misc.extension.protonSettingsExtensionPatch
import app.morphe.patches.shared.misc.extension.protonVpnSettingsExtensionPatch
import app.morphe.patches.shared.misc.extension.sharedNightModeExtensionPatch
import app.morphe.patches.shared.misc.extension.sharedPatchesAboutExtensionPatch
import app.morphe.patches.shared.misc.extension.sharedProxyHandlerExtensionPatch

private const val HOST_ACTIVITY = "me.proton.core.devicemigration.presentation.DeviceMigrationActivity"
private const val APPLICATION_CLASS = "Lcom/protonvpn/android/ProtonApplicationHilt;"
private const val ICON_PARAMETER = 1
private const val TITLE_PARAMETER = 2
private const val ON_CLICK_PARAMETER = 8
private const val COMPOSER_PARAMETER = 9

private val logger = Logger.getLogger("app.morphe.patches.protonvpn.misc.settings")

private fun addPatchesSettingsRow() {
    val iconId = resourceId(ResourceType.DRAWABLE, "ic_proton_wrench")

    val match = WidgetSettingsRowFingerprint.match()
    val (_, widgetRowCall) = match.instructionMatches
    val rowIndex = widgetRowCall.index

    val settingsRowMethod = match.classDef.addSettingsRowMethod(
        match.method,
        rowIndex,
        TITLE_PARAMETER,
        ON_CLICK_PARAMETER,
        SettingsRowIcon(ICON_PARAMETER, iconId),
        COMPOSER_PARAMETER,
    )

    val row = match.method.getInstruction<RegisterRangeInstruction>(rowIndex)
    val composer = row.startRegister + COMPOSER_PARAMETER
    match.method.addInstructions(rowIndex + 1, "invoke-static { v$composer }, $settingsRowMethod")
}

internal val patchesSettingsPatch = patch {
    dependsOn(morpheLibraryCoreExtensionPatch, protonSettingsThemeExtensionPatch, protonSettingsExtensionPatch, protonVpnSettingsExtensionPatch, sharedNightModeExtensionPatch, sharedProxyHandlerExtensionPatch, sharedPatchesAboutExtensionPatch)
    dependsOn(resourceFieldsPatch, patchesSettingsActivityPatch("@style/ProtonTheme.Vpn.Mobile", HOST_ACTIVITY, VPN_SETTINGS_CLASS))
    execute {
        attachPatchContext(APPLICATION_CLASS)
        addAboutRow(AppCompatibilities.PROTON_VPN, AppCompatibilities.PROTON_VPN_FDROID, family = PROTON_SCOPE)
        try {
            injectAppCompatDefaultNightMode()
            addPatchesSettingsRow()
        } catch (ex: PatchException) {
            logger.warning("Skipped the patches settings row: ${ex.message}")
        }
    }
}
