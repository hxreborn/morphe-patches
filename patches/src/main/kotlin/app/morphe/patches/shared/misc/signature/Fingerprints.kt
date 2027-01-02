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

internal const val CERTIFICATE_HEADER = "X-Android-Cert"
internal val HEADER_SETTERS = listOf("addRequestProperty", "setRequestProperty")
private const val CERTIFICATE_HASH_CALL_GAP = 2
private const val ANDROID_PACKAGE_HEADER_WINDOW = 4

internal object CertificateHeaderFingerprint : Fingerprint(
    filters = listOf(
        string(CERTIFICATE_HEADER),
        anyInstruction(
            *HEADER_SETTERS.map { methodCall(name = it) }.toTypedArray(),
            location = MatchAfterWithin(CERTIFICATE_HASH_CALL_GAP),
        ),
    ),
)

internal object AndroidPackageHeaderFingerprint : Fingerprint(
    filters = listOf(
        string("X-Android-Package"),
        methodCall(
            definingClass = "Ljava/net/URLConnection;",
            parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
            returnType = "V",
            location = MatchAfterWithin(ANDROID_PACKAGE_HEADER_WINDOW),
        ),
    ),
)
