/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.notesnook.theme

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

internal object MmkvInstallFingerprint : Fingerprint(
    name = "install",
    returnType = "Z",
    filters = listOf(
        methodCall(
            name = "nativeInstall",
            parameters = listOf("J", "Ljava/lang/String;"),
            returnType = "V",
        ),
    ),
)
