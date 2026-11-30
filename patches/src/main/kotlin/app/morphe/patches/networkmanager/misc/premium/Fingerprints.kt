/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.networkmanager.misc.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

internal object PremiumOwnedFingerprint : Fingerprint(
    definingClass = "Lcom/eakteam/networkmanager/pro/activities/paneli_kryesor;",
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/eakteam/networkmanager/pro/klasatpublike/MerrTeDhenatCore;",
            name = "merrBlerjen",
        ),
        methodCall(definingClass = "Ljava/util/ArrayList;", name = "contains"),
    ),
)
