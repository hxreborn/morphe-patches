/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.iototoy.misc.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.methodCall

private const val PRODUCT_LIST_TO_CONTAINS_WINDOW = 2

internal object IsProductPurchasedFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(
        methodCall(parameters = emptyList(), returnType = "Ljava/util/ArrayList;"),
        methodCall(definingClass = "Ljava/util/ArrayList;", name = "contains", location = MatchAfterWithin(PRODUCT_LIST_TO_CONTAINS_WINDOW)),
    ),
)
