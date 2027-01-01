/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.movieboxtv.misc.downloads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall

internal object PlayInfoRequestFingerprint : Fingerprint(
    definingClass = "Lcom/transsion/tvui/viewmodel/DetailPlayerViewModel;",
    filters = listOf(
        methodCall(
            parameters = listOf("Ljava/lang/String;", "Ljava/lang/Integer;", "Ljava/lang/Integer;", "L"),
            returnType = "Ljava/lang/Object;",
        ),
    ),
)

internal object DetailButtonsFingerprint : Fingerprint(
    definingClass = "Lcom/transsion/tvui/fragment/DetailFragment;",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        fieldAccess(name = "btnCollection", type = "I"),
        methodCall(name = "setNextFocusDownId"),
    ),
)
