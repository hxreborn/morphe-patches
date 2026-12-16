/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.deepseek.misc.shumei.nativechecks

private const val UNSET_PROPERTY_PREFIX = 'x'

private val ROOT_PROPERTY_COPIES = mapOf(
    "ro.debuggable" to 2,
    "ro.secure" to 1,
    "service.adb.root" to 1,
    "init.svc.su_kpbs_daemon" to 1,
)

internal fun ByteArray.withRootPropertiesRenamed(): ByteArray {
    val patched = copyOf()
    ROOT_PROPERTY_COPIES.forEach { (name, copies) ->
        requireEncryptedStrings(name, copies).forEach { patched.overwrite(it, UNSET_PROPERTY_PREFIX + name.drop(1)) }
    }
    return patched
}
