/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.udictionary.misc.tracking

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.AccessFlags

internal object AppsFlyerStartFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Landroid/app/Application;"),
    filters = listOf(
        methodCall(definingClass = "Lcom/appsflyer/AppsFlyerLib;", name = "init"),
        methodCall(definingClass = "Lcom/appsflyer/AppsFlyerLib;", name = "start"),
    ),
)
