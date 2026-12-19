/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.chat.models

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patches.deepseek.misc.settings.patchesSettingsPatch
import app.morphe.patches.deepseek.shared.markPatchApplied
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.deepseekModelsExtensionPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val MODEL_PICKER_CLASS = "Lapp/hxreborn/extension/deepseek/models/ModelPicker;"

private const val STRING = "Ljava/lang/String;"

private const val SWITCHABLE_FIELD_ORDINAL = 2

@Suppress("unused")
val showExpertAndVisionModelsPatch: Patch = patch(
    name = "Show Expert and Vision models",
    description = "Lists the Expert and Vision models in the model picker.",
    default = false,
) {
    compatibleWith(*AppCompatibilities.DEEPSEEK_APPS)
    dependsOn(deepseekModelsExtensionPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("showExpertAndVisionModels", showExpertAndVisionModelsPatch)

        val match = ModelConfigConstructorFingerprint.match()
        val method = match.method
        val returnIndex = match.instructionMatches.last().index
        val assigned = method.implementation!!.instructions.mapNotNull { instruction ->
            instruction.getReference<FieldReference>()?.takeIf {
                instruction.opcode == Opcode.IPUT_OBJECT || instruction.opcode == Opcode.IPUT_BOOLEAN
            }?.let { instruction.opcode to it }
        }
        val modelType = assigned.firstOrNull { (opcode, field) -> opcode == Opcode.IPUT_OBJECT && field.type == STRING }
            ?.second
        val switchable = assigned.filter { it.first == Opcode.IPUT_BOOLEAN }
            .map { it.second }
            .distinct()
            .getOrNull(SWITCHABLE_FIELD_ORDINAL)
        if (modelType == null || switchable == null) {
            throw PatchException("Model config constructor does not assign the model type and switchable fields")
        }
        val owner = method.definingClass
        method.addInstructions(
            returnIndex,
            """
                iget-object v0, p0, $owner->${modelType.name}:$STRING
                iget-boolean v1, p0, $owner->${switchable.name}:Z
                invoke-static { v0, v1 }, $MODEL_PICKER_CLASS->isSwitchable(${STRING}Z)Z
                move-result v1
                iput-boolean v1, p0, $owner->${switchable.name}:Z
            """,
        )
    }
}
