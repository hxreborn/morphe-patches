/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.allvideoplayer.splash

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val skipSplashDelayPatch = patch(
    name = "Skip splash delay",
    description = "Opens the app without waiting on the splash screen.",
) {
    compatibleWith(AppCompatibilities.ALL_VIDEO_PLAYER)

    execute {
        SplashDelayFingerprint.match().apply {
            val (delay) = instructionMatches
            val register = delay.getInstruction<OneRegisterInstruction>().registerA
            method.replaceInstruction(delay.index, "const/4 v$register, 0x0")
        }
    }
}
