/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.sygic.misc.units

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

internal object DistanceUnitsMismatchFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf("DistanceUnitsMismatch(userPreferredUnits="),
)

internal fun distanceUnitsComparisonFingerprint(mismatchClass: String) = Fingerprint(
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(methodCall(definingClass = mismatchClass, name = "<init>")),
)
