/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonpass.misc.theme

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patches.protonpass.misc.loadingindicator.AndroidViewFingerprint
import app.morphe.patches.protonpass.misc.modifierCompanion
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import app.morphe.patches.protonpass.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.proton.MATERIAL_SWITCHES_CLASS
import app.morphe.patches.shared.misc.proton.drawSwitchAsView
import app.morphe.patches.shared.misc.proton.markFeaturePatched
import app.morphe.patches.shared.misc.proton.markPatchMetadata
import app.morphe.patches.shared.misc.extension.protonMaterialSwitchViewExtensionPatch

private const val MODIFIER_PARAMETER = 2
private const val SWITCH_COLOR_REGISTERS = 2 * SWITCH_COLOR_COUNT
private const val COMPOSER_PARAMETER = 5

@Suppress("unused")
val materialSwitchesPatch: Patch = patch(
    name = "Material 3 switches",
    description = "Shows switches in the Material 3 style with check and close icons.",
) {
    dependsOn(protonMaterialSwitchViewExtensionPatch)
    compatibleWith(AppCompatibilities.PROTON_PASS, AppCompatibilities.PROTON_PASS_FDROID)
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchMetadata("materialSwitches", materialSwitchesPatch, withDescription = true)
        markFeaturePatched(MATERIAL_SWITCHES_CLASS)

        val match = MaterialSwitchFingerprint.match()
        val modifierType = match.method.parameterTypes[MODIFIER_PARAMETER].toString()
        val colorsType = match.method.parameterTypes[SWITCH_COLORS_PARAMETER].toString()

        drawSwitchAsView(
            match.method,
            COMPOSER_PARAMETER,
            match.method.modifierCompanion(modifierType),
            { _, _, _ -> AndroidViewFingerprint },
            colorsParameter = SWITCH_COLORS_PARAMETER,
            checkedThumbColorField = checkedThumbColorField(colorsType),
        )
    }
}

private fun checkedThumbColorField(colorsType: String): String {
    val constructor = classDefBy(colorsType).methods.single { it.name == "<init>" && it.parameterTypes.size == SWITCH_COLOR_COUNT }
    val firstColorRegister = constructor.implementation!!.registerCount - SWITCH_COLOR_REGISTERS
    return constructor.instructions.first { instruction ->
        instruction.opcode == Opcode.IPUT_WIDE && (instruction as TwoRegisterInstruction).registerA == firstColorRegister
    }.getReference<FieldReference>()!!.name
}
