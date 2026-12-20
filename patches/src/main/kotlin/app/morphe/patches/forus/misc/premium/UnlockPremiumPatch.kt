/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 *
 * Ported from hxreborn/revanced-patches:
 * https://gitlab.com/hxreborn/revanced-patches/-/commit/2e1e79aff3c4d09d8264ca418ca684e32063552e
 * Commit 2e1e79aff3c4d09d8264ca418ca684e32063552e (2026-07-16),
 * patches/src/main/kotlin/app/revanced/patches/forus/misc/premium/UnlockPremiumPatch.kt
 */
package app.morphe.patches.forus.misc.premium

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks all premium features.",
) {
    dependsOn(spoofCertificateHeaderPatch)
    compatibleWith(AppCompatibilities.FORUS)

    execute {
        AppModuleHasAccessFingerprint.method.returnEarly(true)
    }
}
