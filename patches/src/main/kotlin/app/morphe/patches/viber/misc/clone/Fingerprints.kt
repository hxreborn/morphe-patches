/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.viber.misc.clone

import app.morphe.patcher.Fingerprint

internal object EntityContentUriFingerprint : Fingerprint(
    definingClass = "Lcom/viber/voip/core/db/legacy/entity/orm/manager/ViberEntityManager;",
    name = "getContentUri",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
    returnType = "Ljava/lang/String;",
)

internal object RingtoneProviderFingerprint : Fingerprint(
    definingClass = "Lcom/viber/voip/sound/RingtoneProvider;",
    name = "onCreate",
    returnType = "Z",
)
