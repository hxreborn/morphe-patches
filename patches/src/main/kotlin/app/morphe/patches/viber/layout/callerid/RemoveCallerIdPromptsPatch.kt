/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.viber.layout.callerid

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.viber.misc.fix.signature.spoofSignaturePatch
import app.morphe.patches.viber.shared.markPatchApplied

@Suppress("unused")
val removeCallerIdPromptsPatch: Patch = patch(
    name = "Remove Caller ID prompts",
    description = "Removes Caller ID introduction sheets and the Calls tab banner.",
) {
    compatibleWith(AppCompatibilities.VIBER)
    dependsOn(spoofSignaturePatch)

    execute {
        markPatchApplied("removeCallerIdPrompts", removeCallerIdPromptsPatch)
        CallerIdIntroductionFingerprint.method.returnEarly()
        CallerIdCallLogIntroductionFingerprint.method.returnEarly()
        CallerIdBannerEligibilityFingerprint.method.returnEarly(false)
    }
}
