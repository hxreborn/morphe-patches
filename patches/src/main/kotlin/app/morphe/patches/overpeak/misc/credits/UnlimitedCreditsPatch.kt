/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.overpeak.misc.credits

import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.arm64.Arm64
import app.morphe.patches.shared.misc.il2cpp.editIl2Cpp
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.requireArm64StandardInstall

private const val CREDIT_BALANCE = 999_999

@Suppress("unused")
val unlimitedCreditsPatch = patch(
    name = "Unlimited credits",
    description = "Sets credits to 999,999 and makes purchases free.",
) {
    compatibleWith(AppCompatibilities.OVERPEAK)
    availability(requireArm64StandardInstall)
    dependsOn(removePairipProtectionPatch)

    execute {
        editIl2Cpp {
            val wallet = topLevelTypeDeclaring("get_Credits", "CanSpend", "SpendCredits")
            writeInstructions(methodOffset(wallet, "get_Credits"), *Arm64.moveImmediate32(0, CREDIT_BALANCE), Arm64.RETURN)
            listOf("CanSpend", "SpendCredits").forEach {
                writeInstructions(methodOffset(wallet, it, 1), Arm64.moveWideZero(0, 1), Arm64.RETURN)
            }
        }
    }
}
