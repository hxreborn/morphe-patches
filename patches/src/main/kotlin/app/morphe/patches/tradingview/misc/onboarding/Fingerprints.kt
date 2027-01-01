/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.tradingview.misc.onboarding

import app.morphe.patcher.Fingerprint

internal object OnboardingAvailabilityFingerprint : Fingerprint(
    definingClass = "Lcom/tradingview/tradingviewapp/feature/onboarding/impl/interactor/OnboardingAvailabilityInteractorImpl;",
    name = "needShowOnboarding",
    returnType = "Ljava/lang/Object;",
)

internal object StartupSignInRequiredFingerprint : Fingerprint(
    definingClass = "/InAppScenariosInteractorImpl;",
    name = "isSignInRequired",
    returnType = "Ljava/lang/Object;",
)
