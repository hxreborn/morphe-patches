/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.clone

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.patch.replaceStrings
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.encodedValue.MutableStringEncodedValue
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue

private const val CONTENT_URI_PREFIX = "content://"

internal fun cloneString(string: String, renames: Map<String, String>): String? {
    renames[string]?.let { return it }
    if (!string.startsWith(CONTENT_URI_PREFIX)) return null

    val authority = string.removePrefix(CONTENT_URI_PREFIX).substringBefore('/')
    return renames[authority]?.let { string.replaceFirst(authority, it) }
}

internal fun ClassDef.renameCloneStaticStrings(renames: Map<String, String>, resolveMutableClass: () -> MutableClass) {
    val mutableClass by lazy(resolveMutableClass)

    staticFields.forEach { field ->
        val string = (field.initialValue as? StringEncodedValue)?.value ?: return@forEach
        val clone = cloneString(string, renames) ?: return@forEach
        val mutableField = mutableClass.staticFields.single { it.name == field.name && it.type == field.type }
        (mutableField.initialValue as MutableStringEncodedValue).setValue(clone)
    }
}

internal fun renameCloneConstStrings(renames: Map<String, String>) {
    val filters = renames.keys.map { string(it) } + string(CONTENT_URI_PREFIX, StringComparisonType.STARTS_WITH)
    replaceStrings(filters) { _, _, value -> cloneString(value, renames) }
}
