/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.perplexity.layout.home

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val hideDiscoverButtonPatch = patch(
    name = "Hide Discover button",
    description = "Hides the Discover button on the Home screen and turns off the swipe that opens the news page. " +
        "Links and the widget still open it.",
    default = false,
) {
    compatibleWith(AppCompatibilities.PERPLEXITY)

    execute {
        DiscoverButtonFingerprint.match().apply {
            val wideLayoutCheck = instructionMatches.first()
            val wideLayoutRegister = (wideLayoutCheck.instruction as OneRegisterInstruction).registerA
            method.addInstructionsAtControlFlowLabel(wideLayoutCheck.index, "const/4 v$wideLayoutRegister, 0x1")
        }

        HomePagerDragFingerprint.match().apply {
            val swipeLimit = instructionMatches.last()
            val minimumRegister = (swipeLimit.instruction as FiveRegisterInstruction).registerD
            method.addInstructionsAtControlFlowLabel(swipeLimit.index, "const/4 v$minimumRegister, 0x0")
        }

        SidebarNavigationFingerprint.method.addInstruction(0, "const/16 p1, 0x0")
    }
}
