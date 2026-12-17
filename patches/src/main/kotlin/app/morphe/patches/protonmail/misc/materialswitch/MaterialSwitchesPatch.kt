/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonmail.misc.materialswitch

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.protonmail.misc.settings.patchesSettingsPatch
import app.morphe.patches.protonmail.misc.theme.webview.WebSettingsPageFinishedFingerprint
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.proton.MATERIAL_SWITCHES_CLASS
import app.morphe.patches.shared.misc.proton.PROTON_EXTENSION_PACKAGE
import app.morphe.patches.shared.misc.proton.drawSwitchAsView
import app.morphe.patches.shared.misc.proton.markFeaturePatched
import app.morphe.patches.shared.misc.proton.markPatchMetadata
import app.morphe.patches.shared.misc.extension.protonMaterialSwitchViewExtensionPatch
import app.morphe.patches.shared.misc.extension.protonWebMaterialSwitchExtensionPatch

private const val EXTENSION_CLASS = "${PROTON_EXTENSION_PACKAGE}materialswitch/WebMaterialSwitch;"
private const val COMPOSER_PARAMETER = 4

private fun drawNativeSwitchesAsViews() {
    val materialSwitch = MaterialSwitchFingerprint.originalMethod
    val switch = switchWrapperFingerprint(materialSwitch).method

    drawSwitchAsView(switch, COMPOSER_PARAMETER, null, ::androidViewFingerprint)
}

@Suppress("unused")
val materialSwitchesPatch: Patch = patch(
    name = "Material 3 switches",
    description = "Shows switches in the Material 3 style with check and close icons.",
) {
    dependsOn(protonMaterialSwitchViewExtensionPatch, protonWebMaterialSwitchExtensionPatch)
    compatibleWith(AppCompatibilities.PROTON_MAIL)
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchMetadata("materialSwitches", materialSwitchesPatch, withDescription = true)
        markFeaturePatched(MATERIAL_SWITCHES_CLASS)
        WebSettingsPageFinishedFingerprint.method.addInstructions(
            0,
            "invoke-static { p1 }, $EXTENSION_CLASS->restyleIfEnabled(Landroid/webkit/WebView;)V",
        )
        drawNativeSwitchesAsViews()
    }
}
