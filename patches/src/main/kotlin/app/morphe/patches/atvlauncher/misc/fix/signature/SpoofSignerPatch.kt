/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.atvlauncher.misc.fix.signature

import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.signature.stockSigningCertificate
import java.security.MessageDigest

private const val SIGNER_DIGEST_BYTES = 4

internal val spoofSignerPatch = patch {
    compatibleWith(AppCompatibilities.ATVLAUNCHER)

    execute {
        val stockSignerDigest = MessageDigest.getInstance("SHA-256")
            .digest(packageMetadata.stockSigningCertificate().encoded)
            .take(SIGNER_DIGEST_BYTES)
            .joinToString("") { "%02x".format(it) }

        SignerDigestFingerprint.method.returnEarly(stockSignerDigest)
    }
}
