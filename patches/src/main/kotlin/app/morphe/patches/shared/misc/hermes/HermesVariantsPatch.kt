/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.hermes

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.hermes.HERMES_BUNDLE_PATH
import app.morphe.util.byteArrayOf

internal fun hermesVariantsPatch(vararg variants: Set<Pair<String, String>>) = patch {
    execute {
        editHermesBundle { bundle ->
            val bundleText = bundle.toString(Charsets.ISO_8859_1)

            val replacements = variants.firstOrNull { variant ->
                variant.all { (pattern, _) -> pattern.hexToLatin1() in bundleText }
            } ?: throw PatchException("No replacement set matches every pattern in $HERMES_BUNDLE_PATH")

            replacements.forEach { (pattern, replacement) ->
                byteArrayOf(replacement).copyInto(bundle, bundleText.indexOf(pattern.hexToLatin1()))
            }
        }
    }
}

private fun String.hexToLatin1() = byteArrayOf(this).toString(Charsets.ISO_8859_1)
