/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.terabox.misc.clone

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.clone.cloneOptions
import app.morphe.patches.shared.misc.clone.renameCloneConstStrings
import app.morphe.patches.shared.misc.clone.renameCloneManifest
import app.morphe.patches.shared.misc.clone.renameCloneStaticStrings
import app.morphe.patches.shared.misc.requireStandardInstall
import app.morphe.patches.terabox.misc.settings.markPatchApplied
import app.morphe.patches.terabox.misc.settings.patchesSettingsPatch

private const val ACCOUNT_TYPE = "com.dubox.drive.jkeng.account_type"

private val ACCOUNT_XML_FILES = listOf("res/xml/authenticator.xml", "res/xml/sync_adapter.xml")

private val APP_LABELS = setOf("TeraBox", "@string/app_name")

internal fun renameCloneDexStrings(renames: Map<String, String>) {
    classDefForEach { classDef ->
        classDef.renameCloneStaticStrings(renames) { mutableClassDefBy(classDef) }
    }
    renameCloneConstStrings(renames)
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
