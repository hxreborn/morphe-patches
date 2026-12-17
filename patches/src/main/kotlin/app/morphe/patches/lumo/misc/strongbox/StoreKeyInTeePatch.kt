/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.lumo.misc.strongbox

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patches.lumo.misc.pairip.restoreVirtualizedMethodsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.pairip.removePairipVirtualizationPatch
import app.morphe.patches.shared.misc.requireArm64

private const val STRONGBOX_BACKED_PARAMETER = "p2"

@Suppress("unused")
val storeKeyInTeePatch = patch(
    name = "Store encryption key in TEE",
    description = "Stores the local encryption key in the TEE instead of StrongBox. " +
        "Prevents the Encryption error on devices whose StrongBox rejects the key.",
) {
    compatibleWith(AppCompatibilities.LUMO)
    dependsOn(removePairipVirtualizationPatch, removePairipProtectionPatch, restoreVirtualizedMethodsPatch)
    availability(requireArm64)

    execute {
        GenerateMasterKeyFingerprint.method.addInstruction(0, "const/4 $STRONGBOX_BACKED_PARAMETER, 0x0")
    }
}
