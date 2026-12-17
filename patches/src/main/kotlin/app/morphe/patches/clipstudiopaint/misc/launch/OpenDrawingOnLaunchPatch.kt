/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.clipstudiopaint.misc.launch

import app.morphe.patcher.patch.patch
import app.morphe.patches.clipstudiopaint.misc.rewriteNativeLibrary
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.arm64.Arm64.NOP
import app.morphe.patches.shared.misc.requireArm64

@Suppress("unused")
val openDrawingOnLaunchPatch = patch(
    name = "Open drawing on launch",
    description = "Opens the selected Studio or Simple Mode workspace on launch.",
) {
    compatibleWith(AppCompatibilities.CLIP_STUDIO_PAINT)
    availability(requireArm64)

    execute {
        rewriteNativeLibrary { buffer ->
            buffer.putInt(StartupHomeFingerprint.match(buffer), NOP)
        }
    }
}
