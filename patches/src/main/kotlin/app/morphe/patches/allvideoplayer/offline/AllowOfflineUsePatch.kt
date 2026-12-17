/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.allvideoplayer.offline

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val allowOfflineUsePatch = patch(
    name = "Allow offline use",
    description = "Opens the app without an internet connection.",
) {
    compatibleWith(AppCompatibilities.ALL_VIDEO_PLAYER)

    execute {
        val startNextActivity = StartNextActivityFingerprint.method
        ShowOfflineDialogFingerprint.method.addInstructions(
            0,
            """
                invoke-virtual { p0 }, $startNextActivity
                return-void
            """,
        )
    }
}
