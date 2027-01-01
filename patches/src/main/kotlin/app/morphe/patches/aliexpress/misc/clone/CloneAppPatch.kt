/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.aliexpress.misc.clone

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.decode
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.replaceStrings
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.string
import app.morphe.patcher.xml.ResourceXml
import app.morphe.patches.aliexpress.misc.settings.markPatchApplied
import app.morphe.patches.aliexpress.misc.settings.patchesSettingsPatch
import app.morphe.patches.aliexpress.misc.signin.spoofSignaturePatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.clone.CloneOptions
import app.morphe.patches.shared.misc.clone.STRING_REFERENCE
import app.morphe.patches.shared.misc.clone.cloneOptions
import app.morphe.patches.shared.misc.clone.cloneString
import app.morphe.patches.shared.misc.clone.renameCloneConstStrings
import app.morphe.patches.shared.misc.clone.renameCloneManifest
import app.morphe.patches.shared.misc.requireStandardInstall
import app.morphe.util.asSequence
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val FACEBOOK_PROVIDER_PREFIX = "com.facebook.app.FacebookContentProvider"

private val PACKAGE_BOUND_XML_FILES = arrayOf(
    "res/xml*/shortcuts.xml",
    "res/xml/orderlist_searchable.xml",
)

private fun Document.elements(tag: String) = getElementsByTagName(tag).asSequence().filterIsInstance<Element>()

internal fun Document.renameCloneAttributes(renames: Map<String, String>) =
    elements("*").forEach { element ->
        (0 until element.attributes.length).map(element.attributes::item).forEach { attribute ->
            cloneString(attribute.nodeValue, renames)?.let { attribute.nodeValue = it }
        }
    }

internal fun ResourceXml.renameCloneStringResources(
    options: CloneOptions,
    stringReferences: Set<String>,
    renames: MutableMap<String, String>,
) = stringReferences.forEach { reference ->
    val string = resource(reference.removePrefix(STRING_REFERENCE))
    val clone = options.cloneName(string.text)
    renames[string.text] = clone
    string.text = clone
}

@Suppress("unused")
val cloneAppPatch: Patch = patch(
    name = "Clone app",
    description = "Changes the app package name to allow installing AliExpress multiple times. " +
        "By default \".clone1\" is appended to the package name. " +
        "Each cloned install must use a unique package name.",
    default = false,
) {
    compatibleWith(AppCompatibilities.ALIEXPRESS)
    availability(requireStandardInstall)

    val clone = cloneOptions(AppCompatibilities.ALIEXPRESS, "AliExpress")

    val renames = mutableMapOf<String, String>()

    dependsOn(
        patchesSettingsPatch,
        spoofSignaturePatch,
        patch {
            execute {
                renames.clear()
                renames[clone.originalPackageName] = clone.clonePackageName
                renames[FACEBOOK_PROVIDER_PREFIX] = clone.cloneName(FACEBOOK_PROVIDER_PREFIX)

                val stringReferences = mutableSetOf<String>()
                document("res/xml/authenticator.xml").use {
                    stringReferences += it.documentElement.getAttribute("android:accountType")
                }

                document("AndroidManifest.xml").use { manifest ->
                    stringReferences += manifest.elements("provider")
                        .map { it.getAttribute("android:authorities") }
                        .filter { it.startsWith(STRING_REFERENCE) }

                    val appLabel = manifest.elements("application").single().getAttribute("android:label")
                    manifest.renameCloneManifest(clone, setOf(appLabel), renames)
                }

                resourceXml("res/values/strings.xml").use { it.renameCloneStringResources(clone, stringReferences, renames) }

                decode(*PACKAGE_BOUND_XML_FILES).forEach { path ->
                    document(path).use { it.renameCloneAttributes(renames) }
                }
            }
        },
    )

    execute {
        markPatchApplied("cloneApp", cloneAppPatch)
    }

    finalize {
        renameCloneConstStrings(renames)

        val renamedCount = replaceStrings(
            string("${clone.originalPackageName}:", StringComparisonType.STARTS_WITH),
        ) { _, _, name -> clone.cloneName(name) }
        if (renamedCount == 0) throw PatchException("No ${clone.originalPackageName} process name found to rename")
    }
}
