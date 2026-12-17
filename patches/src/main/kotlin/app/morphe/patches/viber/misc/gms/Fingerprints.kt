/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.viber.misc.gms

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

internal object GmsAccountPickerIntentFingerprint : Fingerprint(
    returnType = "Landroid/content/Intent;",
    parameters = listOf(),
    filters = listOf(
        string("allowableAccountTypes"),
        string("setGmsCoreAccount"),
    ),
)

private val accountsByTypeCall = methodCall(definingClass = "Landroid/accounts/AccountManager;", name = "getAccountsByType")

internal object GoogleAccountListFingerprint : Fingerprint(
    returnType = "Ljava/util/List;",
    parameters = listOf(),
    filters = listOf(accountsByTypeCall),
)

internal object GoogleAccountCredentialFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(accountsByTypeCall),
)
