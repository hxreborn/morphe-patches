/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.pepper

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod

internal object WorkSuccessFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf("Success {mOutputData="),
)

internal fun returnSuccessFromWorkers(
    workerTypeSuffixes: List<String>,
    workerFingerprint: (successType: String) -> Fingerprint,
) {
    val successType = WorkSuccessFingerprint.match().classDef.type
    workerTypeSuffixes
        .mapNotNull { suffix -> classDefByOrNull { it.type.endsWith(suffix) } }
        .ifEmpty { throw PatchException("No worker class ends with any of $workerTypeSuffixes") }
        .forEach { workerFingerprint(successType).match(it).method.returnWorkSuccess(successType) }
}

private fun MutableMethod.returnWorkSuccess(successType: String) {
    addInstructions(
        0,
        """
            new-instance v0, $successType
            invoke-direct { v0 }, $successType-><init>()V
            return-object v0
        """,
    )
}
