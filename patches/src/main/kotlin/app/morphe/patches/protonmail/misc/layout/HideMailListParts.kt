/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonmail.misc.layout

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.protonmail.misc.listposition.get
import app.morphe.patches.shared.misc.smali.argumentRegister
import app.morphe.patches.shared.misc.smali.descriptor
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val MAIL_LIST_PARTS_CLASS = "Lapp/hxreborn/extension/protonmail/layout/MailListParts;"
private const val IS_UNREAD_BUTTON_HIDDEN = "$MAIL_LIST_PARTS_CLASS->isUnreadButtonHidden(Z)Z"
private const val IS_SENDER_PICTURE_HIDDEN = "$MAIL_LIST_PARTS_CLASS->isSenderPictureHidden(Z)Z"

private const val PICTURE_COMPOSER_ARGUMENT = 8
private const val PICTURE_GROUP_KEY = 0x68785f70

internal fun hideUnreadButton() {
    val match = UnreadButtonFingerprint.match()
    val (loadedCheck, _, filterEnabledRead) = match.instructionMatches
    val check = loadedCheck.getInstruction<TwoRegisterInstruction>()
    val filterEnabled = filterEnabledRead.fieldReference
    val next = loadedCheck.index + 1
    match.method.addInstructions(
        next,
        """
            if-eqz v${check.registerA}, :shown
            move-object t0, v${check.registerB}
            check-cast t0, ${filterEnabled.definingClass}
            iget-boolean t0, t0, ${descriptor(filterEnabled)}
            invoke-static { t0 }, $IS_UNREAD_BUTTON_HIDDEN
            move-result t0
            if-eqz t0, :shown
            const/4 v${check.registerA}, 0x0
        """,
        ExternalLabel("shown", next),
    )
}

internal fun hideSenderPictures() {
    hidePictureInMailRow()
    hidePictureInLoadingRow()
}

private fun hidePictureInMailRow() {
    val match = MailRowFingerprint.match()
    val drawPicture = match[senderPictureCall]
    val selecting = match[selectingCheck].getInstruction<OneRegisterInstruction>().registerA
    val composer = drawPicture.getInstruction<Instruction>().argumentRegister(PICTURE_COMPOSER_ARGUMENT)
    val unpaddedText = match[textPaddingCall].getInstruction<Instruction>().argumentRegister(0)
    val paddedText = match[paddedTextResult].getInstruction<OneRegisterInstruction>().registerA
    val afterPadding = match[paddedTextResult].index + 1
    val afterPicture = drawPicture.index + 1

    match.method.addInstructions(
        afterPadding,
        """
            invoke-static { v$selecting }, $IS_SENDER_PICTURE_HIDDEN
            move-result t0
            if-eqz t0, :padded
            move-object v$paddedText, v$unpaddedText
        """,
        ExternalLabel("padded", afterPadding),
    )
    match.method.addInstructions(
        afterPicture,
        """
            const/4 t0, 0x0
            invoke-virtual { v$composer, t0 }, ${descriptor(match[rowGroupEnd].methodReference)}
        """,
    )
    match.method.addInstructions(
        drawPicture.index,
        """
            const t0, $PICTURE_GROUP_KEY
            invoke-virtual { v$composer, t0 }, ${descriptor(match[rowGroupStart].methodReference)}
            invoke-static { v$selecting }, $IS_SENDER_PICTURE_HIDDEN
            move-result t0
            if-nez t0, :hidden
        """,
        ExternalLabel("hidden", afterPicture),
    )
}

private fun hidePictureInLoadingRow() {
    val match = LoadingRowFingerprint.match()
    val (_, _, setPictureSize, _, addSpace) = match.instructionMatches
    match.method.addInstructions(
        setPictureSize.index,
        """
            const/4 t0, 0x0
            invoke-static { t0 }, $IS_SENDER_PICTURE_HIDDEN
            move-result t0
            if-nez t0, :text
        """,
        ExternalLabel("text", addSpace.index + 1),
    )
}
