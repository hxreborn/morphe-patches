/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.instaddr.ads

import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.ads.ConsentInfoUpdateFingerprint

@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Removes the banner and the ad consent form.",
) {
    compatibleWith(AppCompatibilities.INSTADDR)

    execute {
        ConsentInfoUpdateFingerprint.method.returnEarly()
        ShowBannerFingerprint.method.returnEarly()
        StartMobileAdsFingerprint.method.removeInstruction(
            StartMobileAdsFingerprint.instructionMatches.single().index,
        )
    }
}
