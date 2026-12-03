/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.quickcursor.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities

private const val LIFETIME_STATE = "lifetime"

@Suppress("unused")
val unlockProPatch = patch(
    name = "Unlock pro",
    description = "Unlocks trigger, tracker and edge actions, floating tracker and cursor customization.",
) {
    compatibleWith(AppCompatibilities.QUICK_CURSOR)

    execute {
        val getter = ProStateFingerprint.method
        val proStateType = getter.returnType

        fun loadLifetimeState(resultRegister: String) = """
            const-string t0, "$LIFETIME_STATE"
            invoke-static { t0 }, $proStateType->valueOf(Ljava/lang/String;)$proStateType
            move-result-object $resultRegister
        """

        getter.addInstructions(0, loadLifetimeState("t0") + "return-object t0")
        proStateDispatchFingerprint(proStateType).method.addInstructions(0, loadLifetimeState("p1"))
    }
}
