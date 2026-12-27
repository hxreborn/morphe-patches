/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.movieboxtv.misc.search

import app.morphe.patcher.Match.InstructionMatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.smali.addStaticMethod
import app.morphe.patches.shared.misc.smali.descriptor
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val INPUT_METHOD_MANAGER = "Landroid/view/inputmethod/InputMethodManager;"

private fun MutableMethod.replaceArgument(call: InstructionMatch, argument: String) = replaceInstruction(
    call.index,
    "invoke-virtual { v${call.getInstruction<FiveRegisterInstruction>().registerC}, $argument }, " +
        descriptor(call.methodReference),
)

@Suppress("unused")
val systemKeyboardSearchPatch = patch(
    name = "Search with system keyboard",
    description = "Opens the device's keyboard when you press OK on the search box. The on-screen letters still work.",
) {
    compatibleWith(AppCompatibilities.MOVIEBOX_TV)

    execute {
        val (_, blockKeyboard) = SearchWindowFingerprint.instructionMatches
        SearchWindowFingerprint.method.removeInstruction(blockKeyboard.index)

        val (showKeyboardOnFocus, allowClicks, showCursor) = SearchBoxSetupFingerprint.instructionMatches
        val enabled = allowClicks.getInstruction<FiveRegisterInstruction>().registerD
        listOf(showKeyboardOnFocus, showCursor).forEach {
            SearchBoxSetupFingerprint.method.replaceArgument(it, "v$enabled")
        }

        val (_, _, setFocusable, _, setFocusableInTouchMode) = SearchPanelFocusFingerprint.instructionMatches
        listOf(setFocusable, setFocusableInTouchMode).forEach {
            SearchPanelFocusFingerprint.method.replaceArgument(it, "p1")
        }

        val (_, topRowSize) = LetterKeyFingerprint.instructionMatches
        val sizeRegister = topRowSize.getInstruction<OneRegisterInstruction>().registerA
        LetterKeyFingerprint.method.replaceInstruction(topRowSize.index, "const/4 v$sizeRegister, 0x0")

        val showKeyboard = SearchBoxClickFingerprint.classDef.addStaticMethod(
            "showKeyboard",
            listOf("Landroid/view/View;"),
            "V",
            3,
            """
                invoke-virtual { p0 }, Landroid/view/View;->getContext()Landroid/content/Context;
                move-result-object v0
                const-string v1, "input_method"
                invoke-virtual { v0, v1 }, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;
                move-result-object v0
                check-cast v0, $INPUT_METHOD_MANAGER
                const/4 v1, 0x0
                invoke-virtual { v0, p0, v1 }, $INPUT_METHOD_MANAGER->showSoftInput(Landroid/view/View;I)Z
                return-void
            """,
        )
        SearchBoxClickFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p1 }, $showKeyboard
                return-void
            """,
        )

        val (submit) = SearchSubmitFingerprint.instructionMatches
        SearchSubmitFingerprint.method.addInstruction(
            submit.index,
            "invoke-virtual { p0 }, ${descriptor(HideKeyboardFingerprint.method)}",
        )
    }
}
