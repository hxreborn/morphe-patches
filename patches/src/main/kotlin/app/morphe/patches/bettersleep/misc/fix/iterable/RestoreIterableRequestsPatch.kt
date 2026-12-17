/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.bettersleep.misc.fix.iterable

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pairip.removePairipVirtualizationPatch
import app.morphe.patches.shared.misc.smali.descriptor

val restoreIterableRequestsPatch = patch {
    compatibleWith(AppCompatibilities.BETTERSLEEP)

    dependsOn(removePairipVirtualizationPatch)

    execute {
        val executeRequest = ExecuteIterableRequestFingerprint.method
        val requestTask = mutableClassDefBy(executeRequest.definingClass)
        val requestType = executeRequest.parameterTypes.single().toString()
        val requestField = descriptor(requestTask.instanceFields.single { it.type == requestType })

        requestTask.methods.single { it.name == "doInBackground" && it.returnType == "Ljava/lang/Object;" }
            .addInstructions(
                0,
                """
                    if-eqz p1, :execute
                    array-length v0, p1
                    if-eqz v0, :execute
                    const/4 v0, 0x0
                    aget-object v0, p1, v0
                    check-cast v0, $requestType
                    iput-object v0, p0, $requestField
                    :execute
                    iget-object v0, p0, $requestField
                    invoke-static {v0}, ${descriptor(executeRequest)}
                    move-result-object v0
                    return-object v0
                """,
            )
    }
}
