/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.vpnify.misc.review

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.vpnify.misc.fix.server.optionalServerDomainPatch
import app.morphe.patches.vpnify.misc.fix.signature.spoofSignaturePatch

@Suppress("unused")
val disableRatingPromptPatch = patch(
    name = "Disable rating prompt",
    description = "Stops the Google Play rating prompt from appearing.",
) {
    compatibleWith(AppCompatibilities.VPNIFY)
    dependsOn(optionalServerDomainPatch, spoofSignaturePatch)

    execute {
        RequestReviewFingerprint.method.returnEarly()
    }
}
