/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.pepper.price

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

internal const val API_PACKAGE = "Lcom/pepper/network/apirepresentation"
internal const val SHIPPING_COSTS_DISPLAY = "getShippingCostsDisplay"

internal class ThreadMapperFingerprint(threadRepresentation: String) : Fingerprint(
    definingClass = "$API_PACKAGE/${threadRepresentation}Kt;",
    name = "toData",
    isStatic = true,
    parameters = listOf("$API_PACKAGE/$threadRepresentation;", "L", "L", "L"),
    filters = listOf(
        methodCall(definingClass = "$API_PACKAGE/$threadRepresentation;", name = SHIPPING_COSTS_DISPLAY),
    ),
)
