/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.movieboxtv.misc.response

import app.morphe.patcher.Fingerprint

internal object CountryHeaderFingerprint : Fingerprint(
    strings = listOf("CountryIsoCodeHeader"),
)

internal object RequestToStringFingerprint : Fingerprint(
    name = "toString",
    strings = listOf("Request{method="),
)

internal object ResponseToStringFingerprint : Fingerprint(
    name = "toString",
    strings = listOf("Response{protocol="),
)
