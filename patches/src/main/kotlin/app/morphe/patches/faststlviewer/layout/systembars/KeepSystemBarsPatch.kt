/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.faststlviewer.layout.systembars

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.faststlviewerKeepSystemBarsExtensionPatch
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val SYSTEM_BARS_CLASS = "Lapp/hxreborn/extension/faststlviewer/systembars/SystemBars;"
private const val VIEW_MENU = "0x1"
private const val FULL_SCREEN_ITEM = "0x12b"
private const val SELECT_ITEM = "$MENU_CLASS->SetSubMenuButtonSelected(IZ)V"

@Suppress("unused")
val keepSystemBarsPatch = patch(
    name = "Keep system bars",
    description = "Keeps the status bar and the Back and Home buttons on screen. " +
        "Hide them with View > Full screen.",
) {
    dependsOn(faststlviewerKeepSystemBarsExtensionPatch, spoofCertificateHeaderPatch)
    compatibleWith(AppCompatibilities.FAST_STL_VIEWER)

    execute {
        val hideSystemBars = HideSystemBarsFingerprint.method
        val (_, menuRead, modeMenuStart) = CreateMenuFingerprint.instructionMatches
        val (menu, viewer) = menuRead.getInstruction<TwoRegisterInstruction>().let { it.registerA to it.registerB }

        MenuItemClickFingerprint.method.addInstructions(
            0,
            """
                move/from16 t0, p1
                const/16 t1, $FULL_SCREEN_ITEM
                if-ne t0, t1, :other_item
                move-object/from16 t1, p0
                invoke-static { t1 }, $SYSTEM_BARS_CLASS->toggleFullScreen(Landroid/app/Activity;)Z
                move-result t2
                invoke-direct { t1 }, $hideSystemBars
                iget-object t1, t1, ${menuRead.fieldReference}
                invoke-virtual { t1, t0, t2 }, $SELECT_ITEM
                return-void
                :other_item
                nop
            """,
        )
        CreateMenuFingerprint.method.addInstructions(
            modeMenuStart.index,
            """
                const/4 t0, $VIEW_MENU
                const-string t1, "Full screen"
                const/16 t2, $FULL_SCREEN_ITEM
                invoke-virtual { v$menu, t0, t1, t2 }, $MENU_CLASS->AddSubMenu(ILjava/lang/String;I)V
                invoke-static { v$viewer }, $SYSTEM_BARS_CLASS->isFullScreen(Landroid/app/Activity;)Z
                move-result t0
                invoke-virtual { v$menu, t2, t0 }, $SELECT_ITEM
            """,
        )
        hideSystemBars.addInstructions(
            0,
            """
                invoke-static { p0 }, $SYSTEM_BARS_CLASS->keepVisible(Landroid/app/Activity;)Z
                move-result t0
                if-eqz t0, :hide
                return-void
                :hide
                nop
            """,
        )
    }
}
