/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.tradingview.misc.rating

import app.morphe.patcher.Fingerprint

internal object LaunchRatingPromptFingerprint : Fingerprint(
    definingClass = "Lcom/tradingview/tradingviewapp/interactors/InAppScenariosInteractorImpl;",
    name = "checkForRateUsShouldBeShown",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Lkotlin/coroutines/Continuation;"),
)
