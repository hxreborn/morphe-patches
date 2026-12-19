/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.aliexpress.misc.checkout

import app.morphe.patcher.Fingerprint

private const val MTOP_REQUEST = "Lmtopsdk/mtop/domain/MtopRequest;"

internal object MtopRequestGetApiNameFingerprint : Fingerprint(
    definingClass = MTOP_REQUEST,
    name = "getApiName",
    isStatic = false,
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
)

internal object MtopRequestSetDataFingerprint : Fingerprint(
    definingClass = MTOP_REQUEST,
    name = "setData",
    isStatic = false,
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
)
