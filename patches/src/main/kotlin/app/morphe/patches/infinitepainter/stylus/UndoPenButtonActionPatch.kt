/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.infinitepainter.stylus

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.pairip.removePairipVirtualizationPatch
import app.morphe.patches.shared.misc.requireArm64
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val UNDO_ACTION = 6
private val UNDO_REDO_TOGGLES = 3..3

@Suppress("unused")
val undoPenButtonActionPatch = patch(
    name = "Undo pen button action",
    description = "Adds Undo to the pen button actions in the stylus settings. " +
        "Each press takes back one more stroke.",
) {
    compatibleWith(AppCompatibilities.INFINITE_PAINTER)

    dependsOn(removePairipVirtualizationPatch, removePairipProtectionPatch, spoofCertificateHeaderPatch)

    availability(requireArm64)

    execute {
        UndoRedoToggleFingerprint.matchAll(UNDO_REDO_TOGGLES).forEach { match ->
            val undoBranchIndex = match.instructionMatches.last().index
            match.method.apply {
                addInstructions(
                    0,
                    """
                        const/4 t0, $UNDO_ACTION
                        if-eq p${parameterTypes.size}, t0, :undo
                    """,
                    ExternalLabel("undo", getInstruction(undoBranchIndex)),
                )
            }
        }

        val dropdown = DropdownLabelsFingerprint.match()
        val (_, labels) = dropdown.instructionMatches
        val labelsRegister = labels.getInstruction<OneRegisterInstruction>().registerA
        dropdown.method.addInstructions(
            labels.index + 1,
            """
                const t0, ${resourceId(ResourceType.ARRAY, "stylusButtonArray")}
                if-ne p2, t0, :keep_labels
                const/4 t0, ${UNDO_ACTION + 1}
                invoke-static { v$labelsRegister, t0 }, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;
                move-result-object v$labelsRegister
                check-cast v$labelsRegister, [Ljava/lang/String;
                iget-object t0, p0, ${dropdown.method.definingClass}->inflater:Landroid/view/LayoutInflater;
                invoke-virtual { t0 }, Landroid/view/LayoutInflater;->getContext()Landroid/content/Context;
                move-result-object t0
                const t1, ${resourceId(ResourceType.STRING, "undo")}
                invoke-virtual { t0, t1 }, Landroid/content/Context;->getString(I)Ljava/lang/String;
                move-result-object t0
                const/4 t1, $UNDO_ACTION
                aput-object t0, v$labelsRegister, t1
                :keep_labels
                nop
            """,
        )
    }
}
