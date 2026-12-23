/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.cx.misc.premium

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch

private const val STRING_CLASS = "Ljava/lang/String;"
private const val LICENSE_CHECK_COUNT = 2

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks premium and removes ads.",
) {
    dependsOn(spoofCertificateHeaderPatch)
    compatibleWith(AppCompatibilities.CX_FILE_EXPLORER)

    execute {
        val licenseChecks = LicenseHolderFingerprint.match().classDef.methods.filter {
            it.returnType == "Z" &&
                it.parameterTypes.map(CharSequence::toString) == listOf(STRING_CLASS)
        }

        if (licenseChecks.size != LICENSE_CHECK_COUNT) {
            throw PatchException(
                "Expected $LICENSE_CHECK_COUNT licence checks, found ${licenseChecks.size}",
            )
        }

        licenseChecks.forEach { it.returnEarly(true) }
    }
}
