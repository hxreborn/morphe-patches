/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shreddit.misc.offline

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

internal object RemoteSettingsFetchFingerprint : Fingerprint(
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(methodCall(returnType = "Lcom/palmtronix/shreddit/v1/model/pojo/RemoteSettings;")),
)

internal object DonorStatusLookupFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(string("donator.php")),
)
