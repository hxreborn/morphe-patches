/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonauthenticator.misc.theme

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.protonauthenticator.misc.settings.patchesSettingsPatch
import app.morphe.patches.protonauthenticator.shared.AndroidViewFingerprint
import app.morphe.patches.protonauthenticator.shared.modifierCompanionFingerprint
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.proton.MATERIAL_SWITCHES_CLASS
import app.morphe.patches.shared.misc.proton.drawSwitchAsView
import app.morphe.patches.shared.misc.proton.markFeaturePatched
import app.morphe.patches.shared.misc.proton.markPatchMetadata
import app.morphe.patches.shared.misc.extension.protonMaterialSwitchViewExtensionPatch
import com.android.tools.smali.dexlib2.AccessFlags

private const val ENABLED_SOURCE_PARAMETER = 4
private const val MODIFIER_PARAMETER = 2
private const val COMPOSER_PARAMETER_FROM_END = 3

@Suppress("unused")
val materialSwitchesPatch: Patch = patch(
    name = "Material 3 switches",
    description = "Adds check and close icons to switches.",
) {
    dependsOn(protonMaterialSwitchViewExtensionPatch)
    compatibleWith(AppCompatibilities.PROTON_AUTHENTICATOR)
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchMetadata("materialSwitches", materialSwitchesPatch, withDescription = true)
        markFeaturePatched(MATERIAL_SWITCHES_CLASS)
        val switch = MaterialSwitchFingerprint.method
        val modifierType = switch.parameterTypes[MODIFIER_PARAMETER].toString()
        val modifierCompanion = modifierCompanionFingerprint(modifierType).originalClassDef.let { companion ->
            listOf(classDefBy(modifierType), companion).flatMap { it.fields }
                .firstOrNull { AccessFlags.STATIC.isSet(it.accessFlags) && it.type == companion.type }
                ?: throw PatchException("No static ${companion.type} field")
        }
        val enabledParameter = switch.parameterTypes.drop(1).indexOfFirst { it.toString() == "Z" } + 1
        drawSwitchAsView(
            switch,
            switch.parameterTypes.size - COMPOSER_PARAMETER_FROM_END,
            modifierCompanion,
            { _, _, _ -> AndroidViewFingerprint },
            enabledParameter,
            ENABLED_SOURCE_PARAMETER,
        )
    }
}
