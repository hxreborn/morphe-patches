/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.chat.models

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.deepseek.misc.settings.patchesSettingsPatch
import app.morphe.patches.deepseek.shared.ModelConfigDecoderFingerprint
import app.morphe.patches.deepseek.shared.markPatchApplied
import app.morphe.patches.deepseek.shared.modelConfigParameter
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.deepseekModelsExtensionPatch
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.parameterRegisterNumber
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val MODEL_PICKER_CLASS = "Lapp/hxreborn/extension/deepseek/models/ModelPicker;"

private fun MutableMethod.fieldAssignedFrom(element: String): FieldReference {
    val parameter = parameterRegisterNumber(modelConfigParameter(element))
    return instructions.firstOrNull {
        it is TwoRegisterInstruction && it.registerA == parameter &&
            (it.opcode == Opcode.IPUT_OBJECT || it.opcode == Opcode.IPUT_BOOLEAN)
    }?.getReference<FieldReference>()
        ?: throw PatchException("Model config constructor does not store $element")
}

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

        val (constructorCall) = ModelConfigDecoderFingerprint.instructionMatches
        val constructor = constructorCall.getMethodCalled()
        val modelType = descriptor(constructor.fieldAssignedFrom("model_type"))
        val switchable = descriptor(constructor.fieldAssignedFrom("switchable"))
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
