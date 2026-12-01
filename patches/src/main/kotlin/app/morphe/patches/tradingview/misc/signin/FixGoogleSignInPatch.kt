/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.tradingview.misc.signin

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.tradingview.misc.settings.markPatchApplied
import app.morphe.patches.tradingview.misc.settings.patchesSettingsPatch

@Suppress("unused")
val fixGoogleSignInPatch: Patch = patch(
    name = "Fix Google sign-in",
    description = "Signs in with Google through a web page.",
) {
    compatibleWith(AppCompatibilities.TRADINGVIEW)
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchApplied("fixGoogleSignIn", fixGoogleSignInPatch)
        GoogleSignInEnabledFingerprint.method.returnEarly(false)
    }
}
