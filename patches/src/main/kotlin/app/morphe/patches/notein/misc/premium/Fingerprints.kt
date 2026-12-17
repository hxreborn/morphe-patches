/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.notein.misc.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

internal object MembershipToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    filters = listOf(string("Membership(uid=")),
)

internal object MembershipGetTierFingerprint : Fingerprint(
    classFingerprint = MembershipToStringFingerprint,
    name = "getTier",
    parameters = emptyList(),
)
