/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.networkflow.misc.premium

import app.morphe.patcher.Fingerprint

internal object ProStatusToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    strings = listOf("ProStatus(source="),
)

internal object ProStatusDefaultConstructorFingerprint : Fingerprint(
    classFingerprint = ProStatusToStringFingerprint,
    name = "<init>",
    returnType = "V",
    parameters = listOf("I"),
)
