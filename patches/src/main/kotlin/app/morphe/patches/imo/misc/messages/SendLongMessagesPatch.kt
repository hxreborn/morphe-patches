/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.imo.misc.messages

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import app.morphe.patches.shared.misc.extension.imoSendLongMessagesExtensionPatch

private const val EXTENSION_CLASS = "Lapp/hxreborn/extension/imo/messages/LongTextMessages;"

@Suppress("unused")
val sendLongMessagesPatch = patch(
    name = "Send long messages",
    description = "Sends text longer than 2000 characters as consecutive messages. " +
        "Raises the chat input limit to 10000 characters. " +
        "Privacy Chat messages are cut at 2000 characters.",
) {
    dependsOn(imoSendLongMessagesExtensionPatch)
    compatibleWith(AppCompatibilities.IMO, AppCompatibilities.IMO_HD)

    execute {
        SendTextMessageFingerprint.method.apply {
            addInstructions(
                0,
                """
                    invoke-static { p1 }, $EXTENSION_CLASS->splitIfOverLimit(Ljava/lang/String;)[Ljava/lang/String;
                    move-result-object t0
                    if-eqz t0, :send_single
                    array-length t3, t0
                    invoke-static { p4, t3 }, $EXTENSION_CLASS->imdataPerPart(Lorg/json/JSONObject;I)[Lorg/json/JSONObject;
                    move-result-object t1
                    const/4 t2, 0x0
                    :send_part
                    if-ge t2, t3, :sent_all
                    aget-object p1, t0, t2
                    aget-object p4, t1, t2
                    if-eqz t2, :first_part
                    invoke-static { }, $EXTENSION_CLASS->skipNextSendInterval()V
                    :first_part
                    invoke-virtual/range { p0 .. p6 }, $definingClass->$name(${parameterTypes.joinToString("")})V
                    add-int/lit8 t2, t2, 0x1
                    goto :send_part
                    :sent_all
                    return-void
                """,
                ExternalLabel("send_single", getInstruction(0)),
            )
        }

        SendIntervalCheckFingerprint.method.apply {
            addInstructions(
                0,
                """
                    invoke-static { }, $EXTENSION_CLASS->consumeSkippedSendInterval()Z
                    move-result t0
                    if-eqz t0, :check_interval
                    return t0
                """,
                ExternalLabel("check_interval", getInstruction(0)),
            )
        }

        ChatInputLimitFingerprint.match().apply {
            val (_, setInputLimit) = instructionMatches
            val limitCall = setInputLimit.index
            val input = method.getInstruction<FiveRegisterInstruction>(limitCall).registerC
            method.replaceInstruction(
                limitCall,
                "invoke-static { v$input }, $EXTENSION_CLASS->raiseInputLimit(Landroid/widget/EditText;)V",
            )
        }
    }
}
