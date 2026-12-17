/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.viber.layout.calls

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.util.getReference
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.viberShowWhoCalledInGroupsExtensionPatch
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import app.morphe.patches.viber.misc.fix.signature.spoofSignaturePatch
import app.morphe.patches.viber.shared.markPatchApplied
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS = "Lapp/hxreborn/extension/viber/calls/GroupCallers;"
private const val CALL_TYPE_COMPARE_FILTER = 5
private val HIDE_VIEW_PARAMETERS = listOf("I", "Landroid/view/View;")

@Suppress("unused")
val showWhoCalledInGroupsPatch: Patch = patch(
    name = "Show who called in groups",
    description = "Shows the caller's name under missed and answered calls in group chats.",
) {
    dependsOn(viberShowWhoCalledInGroupsExtensionPatch, spoofSignaturePatch)
    compatibleWith(AppCompatibilities.VIBER)

    execute {
        markPatchApplied("showWhoCalledInGroups", showWhoCalledInGroupsPatch)
        mutableClassDefBy(EXTENSION_CLASS).replaceResourceIdStubs(
            ResourceType.STRING,
            mapOf("callerFormat" to "conference_call_from_initiator"),
        )
        CallSubtitleBindFingerprint.match().apply {
            val (conversationTypeRead, groupCheck, _, groupBranch) = instructionMatches
            val callTypeCompare = instructionMatches[CALL_TYPE_COMPARE_FILTER]
            val conversationType = conversationTypeRead.instruction.getReference<FieldReference>()!!
            val messageRegister = (conversationTypeRead.instruction as TwoRegisterInstruction).registerB
            val callTypeRegister = (callTypeCompare.instruction as FiveRegisterInstruction).registerD
            val hideSubtitleIndex = method.getInstruction<BuilderOffsetInstruction>(groupBranch.index)
                .target.location.index
            val hideCall = method.getInstruction<FiveRegisterInstruction>(hideSubtitleIndex)
            if (hideCall.getReference<MethodReference>()?.parameterTypes?.map(CharSequence::toString) !=
                HIDE_VIEW_PARAMETERS
            ) {
                throw PatchException("Group call branch does not start by hiding the subtitle")
            }
            val senderName = senderNameFingerprint(conversationType.definingClass).method
            method.addInstructions(
                method.indexOfFirstInstructionOrThrow(hideSubtitleIndex, Opcode.RETURN_VOID),
                """
                    iget-object t0, v$messageRegister, ${descriptor(conversationType)}
                    invoke-virtual { t0 }, ${descriptor(groupCheck.instruction.getReference<MethodReference>()!!)}
                    move-result t0
                    invoke-virtual { v$messageRegister }, ${descriptor(senderName)}
                    move-result-object t1
                    invoke-static { v${hideCall.registerD}, v$callTypeRegister, t0, t1 }, $EXTENSION_CLASS->showCaller(Landroid/widget/TextView;Ljava/lang/String;ZLjava/lang/String;)V
                """,
            )
        }
    }
}
