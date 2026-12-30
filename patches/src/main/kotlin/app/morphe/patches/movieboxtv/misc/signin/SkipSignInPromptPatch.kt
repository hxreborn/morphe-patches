/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.movieboxtv.misc.signin

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val SETTINGS_SCREEN = "Lcom/transsion/subroom/fragment/SettingsFragment;"

private object SignInPromptStateFingerprint : Fingerprint(
    definingClass = SETTINGS_SCREEN,
    isStatic = false,
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(
        string("settings_entry_login_consumed"),
        fieldAccess(definingClass = SETTINGS_SCREEN, type = "Z", opcode = Opcode.IPUT_BOOLEAN),
    ),
)

@Suppress("unused")
val skipSignInPromptPatch = patch(
    name = "Skip sign-in prompt",
    description = "Opens Settings without the sign-in window. The Log in button still opens it.",
) {
    compatibleWith(AppCompatibilities.MOVIEBOX_TV)

    execute {
        val (_, promptShownWrite) = SignInPromptStateFingerprint.instructionMatches
        val promptShown = promptShownWrite.getInstruction<TwoRegisterInstruction>().registerA
        SignInPromptStateFingerprint.method.addInstructionsAtControlFlowLabel(
            promptShownWrite.index,
            "const/4 v$promptShown, 0x1",
        )
    }
}
