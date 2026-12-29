/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.viber.layout.typingbanner

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.viber.misc.fix.signature.spoofSignaturePatch
import app.morphe.patches.viber.misc.premium.TypingPrivacyExperimentFingerprint
import app.morphe.patches.viber.misc.settings.patchesSettingsPatch
import app.morphe.patches.viber.shared.VIBER_SETTINGS_CLASS
import app.morphe.patches.viber.shared.addFilterCallAfter
import app.morphe.patches.viber.shared.markPatchApplied

@Suppress("unused")
val removeTypingPrivacyBannerPatch: Patch = patch(
    name = "Remove typing privacy banner",
    description = "Removes typing privacy promotions.",
) {
    compatibleWith(AppCompatibilities.VIBER)
    dependsOn(spoofSignaturePatch, patchesSettingsPatch)

    execute {
        markPatchApplied("removeTypingPrivacyBanner", removeTypingPrivacyBannerPatch)
        dismissTypingPrivacyBanner()
    }
}

internal fun dismissTypingPrivacyBanner() {
    typingPrivacyBannerFingerprint(TypingPrivacyExperimentFingerprint.method).match().apply {
        val (_, _, _, dismissed) = instructionMatches
        method.addFilterCallAfter(dismissed.index, "$VIBER_SETTINGS_CLASS->typingPrivacyBannerDismissed(Z)Z")
    }
}
