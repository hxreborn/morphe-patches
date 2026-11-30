/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.networkmanager.misc.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

internal object AdsRemovedOwnedFingerprint : Fingerprint(
    definingClass = "Lcom/eakteam/networkmanager/pro/activities/paneli_kryesor;",
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/eakteam/networkmanager/pro/klasatpublike/MerrTeDhenatCore;",
            name = "merrBlerjenNon",
        ),
        methodCall(definingClass = "Ljava/util/ArrayList;", name = "contains"),
    ),
)
