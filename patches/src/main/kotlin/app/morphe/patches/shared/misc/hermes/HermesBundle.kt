/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.hermes

import app.morphe.patcher.patch.resourceFile
import app.morphe.patches.all.misc.hermes.HERMES_BUNDLE_PATH
import java.security.MessageDigest

private const val SHA1_LENGTH = 20

internal fun editHermesBundle(edit: (ByteArray) -> Unit) {
    val file = resourceFile(HERMES_BUNDLE_PATH, true)
    val bundle = file.readBytes()

    edit(bundle)

    val footerStart = bundle.size - SHA1_LENGTH
    MessageDigest.getInstance("SHA-1")
        .apply { update(bundle, 0, footerStart) }
        .digest()
        .copyInto(bundle, footerStart)
    file.writeBytes(bundle)
}
