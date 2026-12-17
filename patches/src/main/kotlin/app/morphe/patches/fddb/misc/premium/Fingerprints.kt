/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.fddb.misc.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal object HasPremiumFingerprint : Fingerprint(
    name = "getHasPremium",
    returnType = "Z",
    parameters = emptyList(),
)

internal fun premiumMembershipCheckFingerprint(hasPremiumGetter: MethodReference) = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf(hasPremiumGetter.definingClass),
    filters = listOf(methodCall(hasPremiumGetter)),
)
