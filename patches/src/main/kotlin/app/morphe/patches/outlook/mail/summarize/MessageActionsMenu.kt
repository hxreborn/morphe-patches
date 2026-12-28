/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.outlook.mail.summarize

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

internal fun passMessageActionsMenuTo(menuMethod: String) {
    MessageActionsMenuFingerprint.match().apply {
        val inflateCall = instructionMatches[1]
        val menuRegister = (inflateCall.instruction as? FiveRegisterInstruction)?.registerE
            ?: throw PatchException("$MESSAGE_ACTIONS_MENU is inflated by a range call")
        method.addInstructions(
            inflateCall.index + 1,
            "invoke-static { v$menuRegister }, $menuMethod(Landroid/view/Menu;)V",
        )
    }
}
