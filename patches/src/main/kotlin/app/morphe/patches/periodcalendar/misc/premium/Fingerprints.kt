/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.periodcalendar.misc.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

private const val PRODUCT_CLASS = "Lcom/digitalchemy/foundation/applicationmanagement/market/Product;"
private const val OWNERSHIP_KEY_WINDOW = 4

internal object IsProFingerprint : Fingerprint(
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(string("Pro")),
)

internal object IsAdFreeFingerprint : Fingerprint(
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(string("Remove ads")),
)

internal object WorkbookPurchasedFingerprint : Fingerprint(
    filters = listOf(
        methodCall(
            parameters = listOf(PRODUCT_CLASS),
            returnType = "Z",
        ),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        string("isWorkbookPurchased", MatchAfterWithin(OWNERSHIP_KEY_WINDOW)),
    ),
)
