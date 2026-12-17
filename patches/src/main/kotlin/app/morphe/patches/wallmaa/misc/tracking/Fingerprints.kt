/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.wallmaa.misc.tracking

import app.morphe.patcher.Fingerprint

internal object LevelPlayInitFingerprint : Fingerprint(
    definingClass = "Lcom/unity3d/flutter/LevelPlayMediationPlugin;",
    name = "init",
    returnType = "V",
    parameters = listOf(
        "Lio/flutter/plugin/common/MethodCall;",
        "Lio/flutter/plugin/common/MethodChannel\$Result;",
    ),
)
