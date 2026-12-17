/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.tradingview.misc.signin

import app.morphe.patcher.Fingerprint

internal object GoogleSignInEnabledFingerprint : Fingerprint(
    definingClass = "Lcom/tradingview/tradingviewapp/feature/auth/impl/base/interactor/GoogleSignInInteractorImpl;",
    name = "isGoogleSignInEnabled",
    returnType = "Z",
)
