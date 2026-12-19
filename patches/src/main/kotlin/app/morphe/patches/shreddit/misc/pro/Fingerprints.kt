/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shreddit.misc.pro

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal object LifetimeTokenFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Ljava/lang/String;",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        string("pref.license.name"),
        string("pref.purchase.token"),
        methodCall(definingClass = "Landroid/content/SharedPreferences;", name = "getString"),
    ),
)

internal fun lifetimeLicenseCheckFingerprint(lifetimeTokenGetter: MethodReference) = Fingerprint(
    definingClass = lifetimeTokenGetter.definingClass,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        methodCall(reference = lifetimeTokenGetter),
        methodCall(definingClass = "Ljava/lang/String;", name = "isEmpty"),
    ),
)

internal object BillingConnectionFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Lcom/android/billingclient/api/BillingClientStateListener;"),
    filters = listOf(
        methodCall(definingClass = "Lcom/android/billingclient/api/BillingClient;", name = "startConnection"),
    ),
)
