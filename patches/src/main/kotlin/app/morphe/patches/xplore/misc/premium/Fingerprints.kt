/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.xplore.misc.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

internal object BillingInitializerFingerprint : Fingerprint(
    name = "<clinit>",
    strings = listOf("X-plore shop"),
)

internal object HasDonationFingerprint : Fingerprint(
    classFingerprint = BillingInitializerFingerprint,
    isStatic = true,
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        methodCall(definingClass = "Ljava/util/Collection;", name = "isEmpty"),
        opcode(Opcode.XOR_INT_LIT8),
    ),
)

internal object FeatureRestrictionFingerprint : Fingerprint(
    classFingerprint = BillingInitializerFingerprint,
    isStatic = true,
    returnType = "Z",
    parameters = listOf("L"),
    filters = listOf(
        methodCall(definingClass = "Ljava/util/EnumMap;", name = "get"),
        methodCall(definingClass = "Ljava/util/EnumMap;", name = "remove"),
    ),
)
