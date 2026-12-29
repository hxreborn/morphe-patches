/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.chat.newchatswipe

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.getReference
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.replaceStub
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val START_STUB_REGISTERS = 1

internal fun captureNewChatButton(observerClass: String, starterClass: String) {
    val button = NewChatButtonFingerprint.method
    val (_, _, _, clickCast) = NewChatButtonFingerprint.instructionMatches
    val clickType = clickCast.instruction.getReference<TypeReference>()!!.type
    val click = classDefBy(clickType).methods.singleOrNull { AccessFlags.ABSTRACT.isSet(it.accessFlags) }
    if (click == null || !click.hasShape("Ljava/lang/Object;")) {
        throw PatchException("The new chat button passes $clickType, expected a function without parameters")
    }
    val clickRegister = button.getInstruction<OneRegisterInstruction>(clickCast.index).registerA
    button.addInstructions(
        clickCast.index + 1,
        "invoke-static { v$clickRegister }, $observerClass->onNewChatButton(Ljava/lang/Object;)V",
    )
    mutableClassDefBy(starterClass).replaceStub(
        "startNewChat",
        START_STUB_REGISTERS,
        """
            check-cast p0, $clickType
            invoke-interface { p0 }, ${descriptor(click)}
            return-void
        """,
    )
}
