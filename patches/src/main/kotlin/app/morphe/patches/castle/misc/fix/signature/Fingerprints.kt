/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.castle.misc.fix.signature

import app.morphe.patcher.Fingerprint

internal object SignatureDigestFingerprint : Fingerprint(
    isStatic = true,
    parameters = listOf(SIGNATURE_CLASS, "Ljava/lang/String;"),
    returnType = "Ljava/lang/String;",
    strings = listOf(DIGEST_ERROR),
)
