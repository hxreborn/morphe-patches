/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonmail.misc.conversation

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.protonmail.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.proton.MAIL_SETTINGS_CLASS
import app.morphe.patches.shared.misc.proton.markPatchApplied
import app.morphe.patches.shared.misc.smali.argumentRegister
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val ENTIRE_MESSAGE_CLASS = "Lapp/hxreborn/extension/protonmail/conversation/EntireMessage;"

@Suppress("unused")
val alwaysShowEntireMessagePatch: Patch = patch(
    name = "Always show entire message",
    description = "Opens long messages in full, without tapping View entire message.",
    default = false,
) {
    compatibleWith(AppCompatibilities.PROTON_MAIL)
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchApplied(MAIL_SETTINGS_CLASS, "entireMessage", alwaysShowEntireMessagePatch)

        val uiModel = MessageBodyUiModelFingerprint.match()
        val (bodyName, saveOwnScreen, createBody) = uiModel.instructionMatches
        val opensOnItsOwnScreen = saveOwnScreen.getInstruction<TwoRegisterInstruction>().registerA
        val limited = createBody.getInstruction<Instruction>().argumentRegister(3)
        uiModel.method.addInstructions(
            bodyName.index + 1,
            """
                invoke-static { v$limited, v$opensOnItsOwnScreen }, $ENTIRE_MESSAGE_CLASS->limitsHeight(ZZ)Z
                move-result v$limited
            """,
        )

        CutMessageBodyFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p3 }, $ENTIRE_MESSAGE_CLASS->cutsBody(Z)Z
                move-result p3
            """,
        )

        val webView = MessageWebViewHeightLimitFingerprint.match()
        val appLimit = webView.instructionMatches.first()
        val heightLimit = appLimit.getInstruction<OneRegisterInstruction>().registerA
        webView.method.addInstructions(
            appLimit.index + 1,
            """
                invoke-static { v$heightLimit }, $ENTIRE_MESSAGE_CLASS->heightLimit(I)I
                move-result v$heightLimit
            """,
        )

        val measure = MessageWebViewMeasureFingerprint.match()
        val returnVoidIndex = measure.instructionMatches.last().index
        measure.method.addInstructionsWithLabels(
            returnVoidIndex,
            """
                invoke-virtual { p0 }, Landroid/view/View;->getMeasuredHeight()I
                move-result v0
                invoke-static { v0 }, $ENTIRE_MESSAGE_CLASS->heightSafeForLayer(I)I
                move-result v1
                if-eq v0, v1, :measured
                invoke-virtual { p0 }, Landroid/view/View;->getMeasuredWidth()I
                move-result v0
                invoke-virtual { p0, v0, v1 }, Landroid/view/View;->setMeasuredDimension(II)V
            """,
            ExternalLabel("measured", returnVoidIndex),
        )
    }
}
