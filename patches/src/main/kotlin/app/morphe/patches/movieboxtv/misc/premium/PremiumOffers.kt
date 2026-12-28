/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.movieboxtv.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.util.returnEarly
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.misc.smali.descriptor
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val VIEW = "Landroid/view/View;"
private const val VISIBILITY_GONE = 8

internal fun hidePremiumOffers() {
    TopBannerFingerprint.method.returnEarly()
    hidePremiumButton()
    focusFirstVisibleHeaderButton()
    hidePremiumShortcut()
}

private fun hidePremiumButton() {
    val (setScale) = PremiumButtonStyleFingerprint.instructionMatches
    val call = setScale.getInstruction<FiveRegisterInstruction>()
    PremiumButtonStyleFingerprint.method.addInstructions(
        setScale.index + 1,
        """
            const/16 v${call.registerD}, $VISIBILITY_GONE
            invoke-virtual { v${call.registerC}, v${call.registerD} }, $VIEW->setVisibility(I)V
        """,
    )
}

private fun focusFirstVisibleHeaderButton() {
    val (visibleButtons) = HeaderFocusTargetFingerprint.instructionMatches
    HeaderFocusTargetFingerprint.method.apply {
        addInstructions(
            0,
            """
                invoke-direct { p0 }, ${descriptor(visibleButtons.methodReference)}
                move-result-object v0
                invoke-interface { v0 }, $LIST->isEmpty()Z
                move-result v1
                if-nez v1, :stock
                const/4 v1, 0x0
                invoke-interface { v0, v1 }, $LIST->get(I)Ljava/lang/Object;
                move-result-object v0
                check-cast v0, $VIEW
                return-object v0
            """,
            ExternalLabel("stock", getInstruction(0)),
        )
    }
}

private fun hidePremiumShortcut() {
    val shortcutSetup = PremiumShortcutFingerprint.matchOrNull() ?: return
    val (shortcutRead, _, setupCall) = shortcutSetup.instructionMatches
    val focusOrder = shortcutFocusOrderFingerprint(shortcutRead.fieldReference)
    val (_, rootView, addToOrder) = focusOrder.instructionMatches
    focusOrder.method.removeInstruction(addToOrder.index)

    val shortcut = shortcutRead.getInstruction<TwoRegisterInstruction>().registerA
    shortcutSetup.method.addInstructions(
        setupCall.index + 1,
        """
            invoke-virtual { v$shortcut }, ${descriptor(rootView.methodReference)}
            move-result-object v0
            const/16 v1, $VISIBILITY_GONE
            invoke-virtual { v0, v1 }, $VIEW->setVisibility(I)V
        """,
    )
}
