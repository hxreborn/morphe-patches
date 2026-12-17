/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.misc.shumei.nativechecks

private const val PROC_MOUNTS = "/proc/mounts"
private const val EMPTY_FILE = "/dev/null"
private const val PROC_MOUNTS_COPIES = 2

internal fun ByteArray.withMountsReadFromEmptyFile(): ByteArray {
    val copies = requireEncryptedStrings(PROC_MOUNTS, PROC_MOUNTS_COPIES)
    val patched = copyOf()
    copies.forEach { patched.overwrite(it, EMPTY_FILE) }
    return patched
}
