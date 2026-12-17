/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.poe.misc.fix.signature

import app.morphe.patcher.patch.patch
import app.morphe.patches.poe.misc.pairip.restoreDownloadReceiverPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.pairip.removePairipVirtualizationPatch
import app.morphe.patches.shared.misc.signature.spoofSignature
import app.morphe.patches.shared.misc.extension.sharedSignatureExtensionPatch

private const val APPLICATION_CLASS = "Lcom/pairip/application/Application;"

val spoofSignaturePatch = patch(
    name = "Spoof signature",
    description = "Enables push notifications.",
) {
    dependsOn(sharedSignatureExtensionPatch)
    compatibleWith(AppCompatibilities.POE)

    dependsOn(
        removePairipVirtualizationPatch,
        removePairipProtectionPatch,
        restoreDownloadReceiverPatch,
    )

    execute {
        spoofSignature(APPLICATION_CLASS)
    }
}
