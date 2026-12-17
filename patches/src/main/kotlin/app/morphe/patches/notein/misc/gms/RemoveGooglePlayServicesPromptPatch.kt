/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.notein.misc.gms

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val removeGooglePlayServicesPromptPatch = patch(
    name = "Remove Google Play services prompt",
    description = "Removes the prompt to enable or update Google Play services.",
) {
    compatibleWith(AppCompatibilities.NOTEIN)

    execute {
        MakeGooglePlayServicesAvailableFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                invoke-static {v0}, Lcom/google/android/gms/tasks/Tasks;->forResult(Ljava/lang/Object;)Lcom/google/android/gms/tasks/Task;
                move-result-object v0
                return-object v0
            """,
        )
    }
}
