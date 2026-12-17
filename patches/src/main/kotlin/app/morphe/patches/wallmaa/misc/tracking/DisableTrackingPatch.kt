/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.wallmaa.misc.tracking

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val disableTrackingPatch = patch(
    name = "Disable tracking",
    description = "Stops the LevelPlay ad mediation SDK and its ad networks from starting. " +
        "Ads no longer load.",
) {
    compatibleWith(AppCompatibilities.WALLMAA)

    execute {
        LevelPlayInitFingerprint.method.addInstructions(
            0,
            """
                const/4 t0, 0x0
                invoke-interface { p2, t0 }, Lio/flutter/plugin/common/MethodChannel${'$'}Result;->success(Ljava/lang/Object;)V
                return-void
            """,
        )
    }
}
