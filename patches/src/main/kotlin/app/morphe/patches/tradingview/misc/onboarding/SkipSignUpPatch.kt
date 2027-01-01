/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.tradingview.misc.onboarding

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.tradingview.misc.settings.addInstructionsWhenSwitchOn
import app.morphe.patches.tradingview.misc.settings.markPatchApplied
import app.morphe.patches.tradingview.misc.settings.patchesSettingsPatch

private const val SKIP_SIGN_UP_KEY = "skip_sign_up"
private const val WELCOME_SCREEN_FORM =
    "Lcom/tradingview/tradingviewapp/feature/onboarding/api/model/WelcomeScreenForm;"

@Suppress("unused")
val skipSignUpPatch: Patch = patch(
    name = "Skip sign-up screen",
    description = "Opens the app without signing in. Sign in later from the menu.",
) {
    compatibleWith(AppCompatibilities.TRADINGVIEW)
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchApplied("skipSignUp", skipSignUpPatch)
        val startupSignInCheck = if (classDefByOrNull(WELCOME_SCREEN_FORM) != null) {
            StartupSignInRequiredFingerprint.method
        } else {
            null
        }
        listOfNotNull(OnboardingAvailabilityFingerprint.method, startupSignInCheck).forEach { signUpCheck ->
            signUpCheck.addInstructionsWhenSwitchOn(
                SKIP_SIGN_UP_KEY,
                """
                    sget-object t0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                    return-object t0
                """,
            )
        }
    }
}
