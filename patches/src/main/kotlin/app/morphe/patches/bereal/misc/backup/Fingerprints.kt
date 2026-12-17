/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.bereal.misc.backup

import app.morphe.patcher.Fingerprint

internal object RetrofitCreateFingerprint : Fingerprint(
    definingClass = "Lretrofit2/Retrofit;",
    name = "create",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Class;"),
)
