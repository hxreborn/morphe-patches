/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.clone

import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.Option
import app.morphe.patcher.patch.PatchBuilder
import app.morphe.patcher.patch.stringOption
import app.morphe.util.asSequence
import org.w3c.dom.Document
import org.w3c.dom.Element

internal const val STRING_REFERENCE = "@string/"

private const val QUERIES_TAG = "queries"
private const val CLONE_COUNT = 5
private const val PACKAGE_SEPARATORS = ".:"
private val PACKAGE_NAME_PATTERN = Regex("^[a-z]\\w*(\\.[a-z]\\w*)+$")

internal class CloneOptions(
    val originalPackageName: String,
    private val packageName: Option<String>,
    private val appName: Option<String>,
) {
    val clonePackageName get() = packageName.value!!

    val cloneLabel get() = appName.value?.trim()?.takeIf { it.isNotEmpty() }

    fun cloneName(name: String) =
        if (name == originalPackageName || PACKAGE_SEPARATORS.any { name.startsWith("$originalPackageName$it") }) {
            clonePackageName + name.removePrefix(originalPackageName)
        } else {
            "${clonePackageName}_$name"
        }
}

internal fun PatchBuilder<*>.cloneOptions(
    compatibility: Compatibility,
    fitOriginalLength: Boolean = false,
): CloneOptions {
    val originalPackageName = compatibility.packageName!!
    val maxPackageNameLength = if (fitOriginalLength) originalPackageName.length else Int.MAX_VALUE

    fun cloneNameOf(suffix: String) =
        if (fitOriginalLength) originalPackageName.dropLast(suffix.length) + suffix else "$originalPackageName.$suffix"

    val cloneNames = (1..CLONE_COUNT).associate { "Clone $it" to cloneNameOf(if (it == 1) "hx" else "hx$it") }
    val oldCloneNames = (1..CLONE_COUNT).associate {
        "Clone $it (old name)" to cloneNameOf(if (fitOriginalLength) "$it" else "clone$it")
    }

    val packageName = stringOption(
        key = "packageName",
        default = cloneNames.values.first(),
        values = cloneNames + oldCloneNames,
        title = "Package name",
        description = "Package name of this copy." +
            if (fitOriginalLength) " At most ${originalPackageName.length} characters." else "",
        required = true,
    ) {
        it!!.matches(PACKAGE_NAME_PATTERN) && it != originalPackageName && it.length <= maxPackageNameLength
    }

    val appName = stringOption(
        key = "appName",
        title = "App name",
        description = "Name shown on the launcher, in recent apps and in Settings. " +
            "Leave empty to keep the original name.",
    ) {
        it.isNullOrBlank() || it.trim().first() !in "@?"
    }

    return CloneOptions(originalPackageName, packageName, appName)
}

internal fun Document.renameCloneManifest(
    options: CloneOptions,
    originalLabels: Set<String>,
    renames: MutableMap<String, String> = mutableMapOf(),
) {
    documentElement.setAttribute("package", options.clonePackageName)

    fun rename(tag: String, attribute: String, prefixedOnly: Boolean) =
        getElementsByTagName(tag).asSequence()
            .filterIsInstance<Element>()
            .filter { it.parentNode.nodeName != QUERIES_TAG }
            .filter { !it.getAttribute(attribute).startsWith(STRING_REFERENCE) }
            .filter { !prefixedOnly || it.getAttribute(attribute).startsWith("${options.originalPackageName}.") }
            .forEach {
                val name = it.getAttribute(attribute)
                val clone = options.cloneName(name)
                renames[name] = clone
                it.setAttribute(attribute, clone)
            }

    rename("provider", "android:authorities", prefixedOnly = false)
    rename("permission", "android:name", prefixedOnly = true)
    rename("uses-permission", "android:name", prefixedOnly = true)

    val cloneLabel = options.cloneLabel ?: return
    getElementsByTagName("*").asSequence()
        .filterIsInstance<Element>()
        .filter { it.getAttribute("android:label") in originalLabels }
        .forEach { it.setAttribute("android:label", cloneLabel) }
}
