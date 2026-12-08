/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.overpeak.shared

import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.arm64.Arm64
import app.morphe.patches.shared.misc.arm64.MaskedPattern
import app.morphe.patches.shared.misc.il2cpp.editIl2Cpp

private val COUNT_BLOCKED_REQUEST = MaskedPattern(
    "count a blocked ad request",
    """
        81 00 00 36
        08 10 40 b9
        08 05 00 11
        08 10 00 b9
        c0 03 5f d6
    """,
)

internal val disableAdBlockerCheckPatch = patch {
    compatibleWith(AppCompatibilities.OVERPEAK)

    execute {
        editIl2Cpp {
            val blockedRequestCounter = nestedTypeWithField(topLevelType("InternetChecker"), "failureCount")
            writeInstructions(instanceMethodOffset(blockedRequestCounter, 1, COUNT_BLOCKED_REQUEST), Arm64.RETURN)
        }
    }
}
