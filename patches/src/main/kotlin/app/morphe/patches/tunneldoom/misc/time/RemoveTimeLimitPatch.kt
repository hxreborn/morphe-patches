/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.tunneldoom.misc.time

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch

@Suppress("unused")
val removeTimeLimitPatch = patch(
    name = "Remove time limit",
    description = "Keeps the VPN connected without adding time by watching ads.",
) {
    compatibleWith(AppCompatibilities.TUNNELDOOM_VPN)

    dependsOn(removePairipProtectionPatch)

    execute {
        CountdownStartFingerprint.method.addInstruction(0, "return-object p0")
    }
}
