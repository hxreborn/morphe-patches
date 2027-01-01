/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.what3words.misc.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal object SubscriptionRepositoryFingerprint : Fingerprint(
    filters = listOf(string("Fetch subscription error")),
)

internal object UpdatePlanInfoFingerprint : Fingerprint(
    classFingerprint = SubscriptionRepositoryFingerprint,
    isStatic = false,
    returnType = "V",
    parameters = listOf("L"),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET_OBJECT, name = "FREE"),
        fieldAccess(opcode = Opcode.SGET_OBJECT, name = "PRO_ANNUAL"),
    ),
)
