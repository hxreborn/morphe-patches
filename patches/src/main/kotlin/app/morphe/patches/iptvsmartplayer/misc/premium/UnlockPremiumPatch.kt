/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.iptvsmartplayer.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patches.iptvsmartplayer.ads.removeAdsPatch
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks unlimited playlists and playlist passcodes, and removes ads and upgrade screens.",
) {
    dependsOn(removeAdsPatch)
    compatibleWith(AppCompatibilities.IPTV_SMART_PLAYER)

    execute {
        SetPremiumFingerprint.method.addInstruction(0, "const/4 p1, 0x1")
    }
}
