/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.onesec.misc.premium

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch

@Suppress("unused")
val unlockProPatch = patch(
    name = "Unlock Pro",
    description = "Unlocks Pro features, including blocking more than one app.",
) {
    compatibleWith(AppCompatibilities.ONE_SEC)
    dependsOn(removePairipProtectionPatch, spoofCertificateHeaderPatch)

    execute {
        EntitlementModelFingerprint.match().classDef.methods.single {
            it.returnType == "Z" && it.parameterTypes.isEmpty()
        }.returnEarly(true)
    }
}
