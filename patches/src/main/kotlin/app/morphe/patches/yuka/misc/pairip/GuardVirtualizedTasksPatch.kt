/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.yuka.misc.pairip

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pairip.removePairipVirtualizationPatch
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch

val guardVirtualizedTasksPatch = patch {
    compatibleWith(AppCompatibilities.YUKA)

    dependsOn(removePairipVirtualizationPatch, spoofCertificateHeaderPatch)

    execute {
        val offlineStorageResult = OfflineStorageResultFingerprint.method
        offlineStorageResult.addInstructions(
            0,
            """
                if-nez p1, :post
                return-void
            """,
            ExternalLabel("post", offlineStorageResult.getInstruction(0)),
        )

        SecurityProviderTaskFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                invoke-static { v0 }, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
                move-result-object v0
                return-object v0
            """,
        )
    }
}
