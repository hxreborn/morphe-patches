/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.candycrushsaga.misc.slots

import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.candycrushsaga.shared.candyCrushModifiersPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.requireArmStandardInstall
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch
import app.morphe.patches.shared.misc.smali.replaceStub

private const val MODIFIERS = "Lapp/hxreborn/extension/candycrushsaga/modifiers/GameModifiers;"

@Suppress("unused")
val unlockBoosterSlotsPatch = patch(
    name = "Unlock booster slots",
    description = "Unlocks all booster slots from the first level.",
) {
    compatibleWith(AppCompatibilities.CANDY_CRUSH_SAGA, AppCompatibilities.CANDY_CRUSH_SODA_SAGA)
    availability(requireArmStandardInstall)
    dependsOn(candyCrushModifiersPatch, spoofCertificateHeaderPatch)

    execute {
        mutableClassDefBy(MODIFIERS).replaceStub("slotsEnabled", 1, """
            const/4 v0, 0x1
            return v0
        """)
    }
}
