/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.overpeak.shared

import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.arm64.Arm64
import app.morphe.patches.shared.misc.arm64.MaskedPattern
import app.morphe.patches.shared.misc.il2cpp.editIl2Cpp

private val STORE_AD_BLOCKER_VERDICT = MaskedPattern(
    "store the ad blocker verdict",
    """
        ?? ?? 00 39
        c0 03 5f d6
    """,
)

internal val disableAdBlockerCheckPatch = patch {
    compatibleWith(AppCompatibilities.OVERPEAK)

    execute {
        editIl2Cpp {
            val adBlockerVerdict = nestedTypeWithField(topLevelType("SplashScreenManager"), "blocked")
            val storeVerdict = instanceMethodOffset(adBlockerVerdict, 1, STORE_AD_BLOCKER_VERDICT)
            writeInstructions(storeVerdict, Arm64.withTransferRegister(readInstruction(storeVerdict), Arm64.ZERO_REGISTER))
        }
    }
}
