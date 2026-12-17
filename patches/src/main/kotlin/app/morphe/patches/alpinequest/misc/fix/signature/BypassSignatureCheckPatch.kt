/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.alpinequest.misc.fix.signature

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities

val bypassSignatureCheckPatch = patch {
    compatibleWith(AppCompatibilities.ALPINEQUEST)

    execute {
        HasValidSignatureFingerprint.method.returnEarly(true)
    }
}
