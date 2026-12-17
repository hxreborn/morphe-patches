/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.terabox.misc.clone

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.string
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.replaceStrings
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.encodedValue.MutableStringEncodedValue
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.clone.cloneOptions
import app.morphe.patches.shared.misc.clone.renameCloneManifest
import app.morphe.patches.shared.misc.requireStandardInstall
import app.morphe.patches.terabox.misc.settings.markPatchApplied
import app.morphe.patches.terabox.misc.settings.patchesSettingsPatch
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue

private const val CONTENT_URI_PREFIX = "content://"
private const val ACCOUNT_TYPE = "com.dubox.drive.jkeng.account_type"

private val ACCOUNT_XML_FILES = listOf("res/xml/authenticator.xml", "res/xml/sync_adapter.xml")

private val APP_LABELS = setOf("TeraBox", "@string/app_name")

private fun cloneString(string: String, renames: Map<String, String>): String? {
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

internal fun renameCloneDexStrings(renames: Map<String, String>) {
    classDefForEach { classDef ->
        classDef.renameCloneStaticStrings(renames) { mutableClassDefBy(classDef) }
    }
    val filters = renames.keys.map { string(it) } + string(CONTENT_URI_PREFIX, StringComparisonType.STARTS_WITH)
    replaceStrings(filters) { _, _, value -> cloneString(value, renames) }
}

@Suppress("unused")
val cloneAppPatch: Patch = patch(
    name = "Clone app",
    description = "Installs TeraBox as a separate app alongside the original, with its own account. " +
        "Each copy needs a different clone number.",
    default = false,
) {
    compatibleWith(AppCompatibilities.TERABOX)
    availability(requireStandardInstall)

    val clone = cloneOptions(AppCompatibilities.TERABOX, "TeraBox")

    val renames = mutableMapOf<String, String>()

    dependsOn(
        patchesSettingsPatch,
        patch {
            execute {
                renames.clear()
                renames[clone.originalPackageName] = clone.clonePackageName
                renames[ACCOUNT_TYPE] = clone.cloneName(ACCOUNT_TYPE)

                document("AndroidManifest.xml").use { it.renameCloneManifest(clone, APP_LABELS, renames) }

                ACCOUNT_XML_FILES.forEach { path ->
                    document(path).use { document ->
                        val element = document.documentElement
                        listOf("android:accountType", "android:contentAuthority").forEach { attribute ->
                            renames[element.getAttribute(attribute)]?.let { element.setAttribute(attribute, it) }
                        }
                    }
                }
            }
        },
    )

    execute {
        markPatchApplied("cloneApp", cloneAppPatch)
    }

    finalize {
        renameCloneDexStrings(renames)
    }
}
