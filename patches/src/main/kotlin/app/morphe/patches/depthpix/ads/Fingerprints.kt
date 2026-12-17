/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.depthpix.ads

import app.morphe.patcher.Fingerprint

internal object AppAdConfigToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    strings = listOf("AppAdConfig(adsEnabled="),
)

internal object AppAdConfigConstructorFingerprint : Fingerprint(
    classFingerprint = AppAdConfigToStringFingerprint,
    name = "<init>",
    custom = { method, _ -> method.parameterTypes.firstOrNull() == "Z" },
)
