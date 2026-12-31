/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.imo.misc.viewonce

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.imo.misc.privacy.forceFalseResult
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.smali.addStaticMethod
import app.morphe.patches.shared.misc.smali.argumentRegister
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.util.findInstructionIndicesReversedOrThrow
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val LIST = "Ljava/util/List;"

@Suppress("unused")
val downloadViewOnceMediaPatch = patch(
    name = "Download view-once media",
    description = "Adds the Download button to view-once photos and videos.",
) {
    compatibleWith(AppCompatibilities.IMO, AppCompatibilities.IMO_HD)

    execute {
        val viewerButtons = ViewerButtonsFingerprint.match()
        val viewOnceCheck = viewerButtons.instructionMatches.first()
        val shareCheck = viewerButtons.instructionMatches[4]
        val isViewOnce = viewOnceCheck.methodReference
        val canDownload = viewerButtons.instructionMatches.last().methodReference

        val showsDownload = viewerButtons.classDef.addStaticMethod(
            "hxShowsDownload",
            listOf(VIEWER, MEDIA_ACTIONS),
            "Z",
            3,
            showsDownloadSmali(isViewOnce, canDownload),
        )
        viewerButtons.method.apply {
            findInstructionIndicesReversedOrThrow(methodCall(canDownload)).forEach { index ->
                val actions = getInstruction(index).argumentRegister(0)
                replaceInstruction(index, "invoke-static { p0, v$actions }, $showsDownload")
            }
            keepShareSpace(shareCheck.index, isViewOnce)
            forceFalseResult(viewOnceCheck.index)
        }

        DownloadTapFingerprint.match().apply {
            val (mediaLog, shownMedia, _, _, save) = instructionMatches
            val viewer = shownMedia.instruction.argumentRegister(0)
            val tapCheck = method.findInstructionIndicesReversedOrThrow(methodCall(isViewOnce))
                .first { it < mediaLog.index }
            if (method.getInstruction(tapCheck + 2).opcode != Opcode.IF_EQZ) {
                throw PatchException("View-once check of the Download tap is not followed by if-eqz")
            }
            val ignoredTap = tapCheck + 3
            method.addInstructions(
                ignoredTap,
                """
                    invoke-virtual { v$viewer }, ${descriptor(shownMedia.methodReference)}
                    move-result-object t0
                    if-eqz t0, :ignored
                    invoke-interface { t0 }, ${descriptor(save.methodReference)}
                """,
                ExternalLabel("ignored", method.getInstruction(ignoredTap)),
            )
        }
    }
}

private fun MutableMethod.keepShareSpace(shareCheck: Int, isViewOnce: MethodReference) {
    val canShare = getInstruction<OneRegisterInstruction>(shareCheck + 1).registerA
    addInstructions(
        shareCheck + 2,
        """
            if-nez v$canShare, :checked
            invoke-virtual { p0 }, ${descriptor(isViewOnce)}
            move-result v$canShare
        """,
        ExternalLabel("checked", getInstruction(shareCheck + 2)),
    )
}

private fun showsDownloadSmali(isViewOnce: MethodReference, canDownload: MethodReference): String {
    val unavailableActions = classDefBy(MEDIA_ACTIONS).fields.single {
        it.type == LIST && AccessFlags.FINAL.isSet(it.accessFlags)
    }
    return """
        invoke-virtual { p1 }, ${descriptor(canDownload)}
        move-result v0
        if-nez v0, :result
        invoke-virtual { p0 }, ${descriptor(isViewOnce)}
        move-result v0
        if-eqz v0, :result
        iget-object v0, p1, ${descriptor(unavailableActions)}
        invoke-interface { v0 }, $LIST->isEmpty()Z
        move-result v0
        :result
        return v0
    """
}
