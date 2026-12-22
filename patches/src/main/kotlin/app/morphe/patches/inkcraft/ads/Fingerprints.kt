/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.inkcraft.ads

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

internal object InterstitialLoadFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    strings = listOf("Context cannot be null.", "AdUnitId cannot be null.", "AdRequest cannot be null."),
)

internal object EntitlementToStringFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    strings = listOf("Entitlement(adsRemoved=", ", premium="),
)

internal object EntitlementConstructorFingerprint : Fingerprint(
    classFingerprint = EntitlementToStringFingerprint,
    name = "<init>",
    parameters = listOf("Z", "Z"),
)
