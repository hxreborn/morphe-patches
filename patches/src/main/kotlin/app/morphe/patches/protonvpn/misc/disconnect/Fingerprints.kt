/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonvpn.misc.disconnect

import app.morphe.patcher.Fingerprint
import app.morphe.patches.protonvpn.misc.connection.ConnectionManagerConnectFingerprint

internal fun disconnectBlockingFingerprint(triggerType: String) = Fingerprint(
    classFingerprint = ConnectionManagerConnectFingerprint,
    isStatic = false,
    returnType = "Ljava/lang/Object;",
    parameters = listOf(triggerType, "L", "L"),
)
