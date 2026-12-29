/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.botim.misc.signin

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.botim.misc.settings.markPatchApplied
import app.morphe.patches.botim.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.sharedSignatureExtensionPatch
import app.morphe.patches.shared.misc.signature.spoofSignature

private const val APPLICATION_CLASS = "Lim/thebot/messenger/bot/BotApplication;"

@Suppress("unused")
val spoofSignaturePatch: Patch = patch(
    name = "Spoof signature",
    description = "Lets a new phone number receive the verification code and sign in.",
) {
    dependsOn(sharedSignatureExtensionPatch, patchesSettingsPatch)
    compatibleWith(AppCompatibilities.BOTIM)

    execute {
        markPatchApplied("spoofSignature", spoofSignaturePatch)

        spoofSignature(APPLICATION_CLASS)
    }
}
