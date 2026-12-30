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
import app.morphe.patcher.patch.patch
import app.morphe.patches.deepseek.misc.settings.patchesSettingsPatch
import app.morphe.patches.deepseek.shared.ModelConfigDecoderFingerprint
import app.morphe.patches.deepseek.shared.fieldAssignedFrom
import app.morphe.patches.deepseek.shared.markPatchApplied
import app.morphe.patches.deepseek.shared.modelConfigParameter
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.deepseekModelsExtensionPatch
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.Opcode

private const val MODEL_PICKER_CLASS = "Lapp/hxreborn/extension/deepseek/models/ModelPicker;"

@Suppress("unused")
val showExpertAndVisionModelsPatch: Patch = patch(
    name = "Show Expert and Vision models",
    description = "Lists the Expert and Vision models in the model picker.",
) {
    compatibleWith(*AppCompatibilities.DEEPSEEK_APPS)
    dependsOn(deepseekModelsExtensionPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("showExpertAndVisionModels", showExpertAndVisionModelsPatch)

        val (constructorCall) = ModelConfigDecoderFingerprint.instructionMatches
        val constructor = constructorCall.getMethodCalled()
        val modelType = descriptor(constructor.fieldAssignedFrom(modelConfigParameter("model_type")))
        val switchable = descriptor(constructor.fieldAssignedFrom(modelConfigParameter("switchable")))
        constructor.addInstructions(
            constructor.indexOfFirstInstructionOrThrow(Opcode.RETURN_VOID),
            """
                iget-object v0, p0, $modelType
                iget-boolean v1, p0, $switchable
                invoke-static { v0, v1 }, $MODEL_PICKER_CLASS->isSwitchable(Ljava/lang/String;Z)Z
                move-result v1
                iput-boolean v1, p0, $switchable
            """,
        )
    }
}
