/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.signature

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.anyInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

private const val CERTIFICATE_HASH_CALL_GAP = 2

internal object CertificateHeaderFingerprint : Fingerprint(
    filters = listOf(
        string("X-Android-Cert"),
        anyInstruction(
            methodCall(name = "addRequestProperty"),
            methodCall(name = "setRequestProperty"),
            location = MatchAfterWithin(CERTIFICATE_HASH_CALL_GAP),
        ),
    ),
)
