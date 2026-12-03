/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.alpinequest.misc.activation

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patches.alpinequest.misc.fix.signature.bypassSignatureCheckPatch
import app.morphe.patches.shared.compat.AppCompatibilities

private const val ACTIVATED_STATUS = 'R'

@Suppress("unused")
val unlockFullVersionPatch = patch(
    name = "Unlock full version",
    description = "Unlocks the Off-Road Explorer features.",
) {
    dependsOn(bypassSignatureCheckPatch)
    compatibleWith(AppCompatibilities.ALPINEQUEST)

    execute {
        val restoreActivation = RestoreActivationFingerprint.match()
        val statusField = restoreActivation.classDef.fields.single { it.type == "C" }

        restoreActivation.method.addInstructions(
            0,
            """
                const/16 t0, ${ACTIVATED_STATUS.code}
                iput-char t0, p0, ${restoreActivation.classDef.type}->${statusField.name}:C
                return-void
            """,
        )
    }
}
