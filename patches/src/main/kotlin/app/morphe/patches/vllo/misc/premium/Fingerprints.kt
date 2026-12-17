/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.vllo.misc.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal object EntitlementEnumFingerprint : Fingerprint(
    name = "<clinit>",
    strings = listOf("REMOVE_ADS", "WATERMARK"),
    filters = listOf(
        fieldAccess(opcode = Opcode.SPUT_OBJECT),
    ),
)

internal fun premiumEntitlementCheckFingerprint(entitlementClass: String, allFeaturesField: String) = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(definingClass = entitlementClass, name = allFeaturesField, opcode = Opcode.SGET_OBJECT),
        methodCall(name = "contains"),
    ),
)
