/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.clipstudiopaint.misc.statusbar

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities

private const val INSETS_CONTROLLER = "Landroid/view/WindowInsetsController;"
private const val STATUS_BARS = "0x1"
private const val NAVIGATION_BARS = "0x2"
private const val SHOW_TRANSIENT_BARS_BY_SWIPE = "0x2"

@Suppress("unused")
val hideStatusBarPatch = patch(
    name = "Hide status bar",
    description = "Gives the canvas the space of the status bar. Swipe down from the top to see the bar for a moment. " +
        "On phones with a camera cutout, only landscape gains space.",
    default = false,
) {
    compatibleWith(AppCompatibilities.CLIP_STUDIO_PAINT)

    execute {
        ImmersiveModeFingerprint.method.addInstructionsWithLabels(
            0,
            """
                invoke-virtual { p0 }, Landroid/app/Activity;->getWindow()Landroid/view/Window;
                move-result-object t0
                invoke-virtual { t0 }, Landroid/view/Window;->getInsetsController()$INSETS_CONTROLLER
                move-result-object t0
                const/4 t1, $STATUS_BARS
                invoke-virtual { p0 }, Landroid/app/Activity;->isInMultiWindowMode()Z
                move-result t2
                if-nez t2, :multi_window
                invoke-interface { t0, t1 }, $INSETS_CONTROLLER->hide(I)V
                const/4 t1, $SHOW_TRANSIENT_BARS_BY_SWIPE
                invoke-interface { t0, t1 }, $INSETS_CONTROLLER->setSystemBarsBehavior(I)V
                const/4 t1, $NAVIGATION_BARS
                if-eqz p1, :keep_navigation_bar
                invoke-interface { t0, t1 }, $INSETS_CONTROLLER->hide(I)V
                return-void
                :keep_navigation_bar
                invoke-interface { t0, t1 }, $INSETS_CONTROLLER->show(I)V
                return-void
                :multi_window
                invoke-interface { t0, t1 }, $INSETS_CONTROLLER->show(I)V
            """,
        )
    }
}
