/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.viber.misc.updates

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.viber.misc.fix.signature.spoofSignaturePatch
import app.morphe.patches.viber.misc.settings.patchesSettingsPatch
import app.morphe.patches.viber.shared.markPatchApplied
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val disableUpdatePromptsPatch: Patch = patch(
    name = "Disable update prompts",
    description = "Stops the Google Play update dialog, the suggested and required upgrade dialogs and the update " +
        "request on links this version can't open. Viber's servers can still stop serving an old version.",
) {
    compatibleWith(AppCompatibilities.VIBER)
    dependsOn(spoofSignaturePatch, patchesSettingsPatch)
    execute {
        markPatchApplied("disableUpdatePrompts", disableUpdatePromptsPatch)
        val configType = UpdatePromptConfigFingerprint.match().classDef.type
        updatePromptCheckFingerprint(configType).match().apply {
            val (timedCheck, updateLinkCheck, _) = instructionMatches
            listOf(updateLinkCheck, timedCheck).forEach {
                val flag = (it.instruction as TwoRegisterInstruction).registerA
                method.replaceInstruction(it.index, "const/4 v$flag, 0x0")
            }
        }
        ClientUpgradeFingerprint.method.returnEarly()
        UnsupportedLinkDialogFingerprint.match().apply {
            val (_, _, labelsCall, returnDialog) = instructionMatches
            val labels = labelsCall.instruction.getReference<MethodReference>()!!
            val (_, messageSetter, positiveSetter, negativeSetter) = dialogLabelsFingerprint(labels).match()
                .instructionMatches.map { it.instruction.getReference<MethodReference>()!! }
            val (positiveLabelWrite) = positiveLabelFingerprint(positiveSetter).match().instructionMatches
            val positiveLabel = positiveLabelWrite.instruction.getReference<FieldReference>()!!
            val dialog = (returnDialog.instruction as OneRegisterInstruction).registerA
            method.addInstructions(
                returnDialog.index,
                """
                    const t0, ${resourceId(ResourceType.STRING, "dialog_375_message")}
                    invoke-virtual {v$dialog, t0}, ${descriptor(messageSetter)}
                    const t0, ${resourceId(ResourceType.STRING, "dialog_button_ok")}
                    invoke-virtual {v$dialog, t0}, ${descriptor(negativeSetter)}
                    const/4 t0, 0x0
                    iput-object t0, v$dialog, ${descriptor(positiveLabel)}
                """,
            )
        }
    }
}
