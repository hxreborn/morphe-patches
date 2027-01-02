/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonvpn.misc.guest

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

private const val TV_QR_LOGIN_ACTIVITY = "Lcom/protonvpn/android/tv/login/TvQrLoginActivity;"

internal const val PHONE_APP_IDENTITY = "android-vpn"

internal object TvQrLoginOnCreateFingerprint : Fingerprint(
    definingClass = TV_QR_LOGIN_ACTIVITY,
    name = "onCreate",
    parameters = listOf("Landroid/os/Bundle;"),
    returnType = "V",
)

internal object AppIdentityFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    strings = listOf("android_tv-vpn", PHONE_APP_IDENTITY),
    filters = listOf(methodCall(definingClass = "Ljava/lang/String;", name = "concat")),
)

internal object ProtonDialogFingerprint : Fingerprint(
    definingClass = "Lme/proton/core/presentation/ui/",
    superclass = "Landroid/app/Dialog;",
    name = "onBackPressed",
    returnType = "V",
    parameters = listOf(),
)

internal object WelcomeScreenFingerprint : Fingerprint(
    definingClass = "Lme/proton/core/auth/presentation/ui/",
    isStatic = false,
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
    strings = listOf("terms"),
)
