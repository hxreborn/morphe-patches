/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.castle.misc.fix.signature

import app.morphe.patcher.Fingerprint

internal object SignatureDigestFingerprint : Fingerprint(
    isStatic = true,
    parameters = listOf(SIGNATURE_CLASS, "Ljava/lang/String;"),
    returnType = "Ljava/lang/String;",
    strings = listOf(DIGEST_ERROR),
)
