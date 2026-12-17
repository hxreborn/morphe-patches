/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.idlefish.misc.fix.signature

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

internal object SecurityContextInitializerFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;", "Ljava/lang/String;", "Z", "[Ljava/lang/Object;"),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/alibaba/wireless/security/framework/utils/UserTrackMethodJniBridge;",
            name = "init",
            parameters = listOf("Landroid/content/Context;"),
            returnType = "V",
        ),
    ),
)
