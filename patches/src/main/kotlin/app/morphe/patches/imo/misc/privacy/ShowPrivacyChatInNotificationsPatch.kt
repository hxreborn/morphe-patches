/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.imo.misc.privacy

import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.findInstructionIndicesReversedOrThrow

@Suppress("unused")
val showPrivacyChatInNotificationsPatch = patch(
    name = "Show Privacy Chat in notifications",
    description = "Shows Privacy Chat messages in notifications instead of \"You have a new message\". Anyone who sees your screen can read them.",
    default = false,
) {
    compatibleWith(AppCompatibilities.IMO, AppCompatibilities.IMO_HD)

    execute {
        NotificationPrivacyCheckFingerprint.matchAll(1..2).forEach { match ->
            val privacyFlagRead = methodCall(match.instructionMatches.first().methodReference)
            match.method.apply {
                findInstructionIndicesReversedOrThrow(privacyFlagRead).forEach { index -> forceFalseResult(index) }
            }
        }
    }
}
