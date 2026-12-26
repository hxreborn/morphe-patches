/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.patchesmenu

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.ijiami.ExtensionDex
import app.morphe.patches.shared.misc.smali.forwardStub
import com.android.tools.smali.util.StringUtils.escapeString

private const val ABOUT_INFO_CLASS = "Lapp/hxreborn/extension/shared/patchesmenu/about/AboutInfo;"
private const val MENU_ABOUT_ROWS_CLASS = "Lapp/hxreborn/extension/shared/patchesmenu/MenuAboutRows;"
private const val MENU_ABOUT_HOST_CLASS = "Lapp/hxreborn/extension/shared/patchesmenu/about/MenuAboutHost;"
private val ABOUT_ROWS_STUBS = listOf("add", "addPatchStatusRow", "addNotApplied")
private const val BUNDLE_VERSION_RESOURCE = "/bundle-version.txt"
private const val PATCH_CATALOG_RESOURCE = "/patch-catalog.tsv"
private const val CATALOG_FIELDS = 3
internal const val SHARED_SCOPE = "Shared"
private const val SUPPORTED = "SUPPORTED"
private const val EXPERIMENTAL = "EXPERIMENTAL"
private const val NOT_SUPPORTED = "NOT_SUPPORTED"
private const val LINE_SEPARATOR = "\n"
private const val FIELD_SEPARATOR = "\t"
internal const val PATCHES_MENU_SCOPE = "Patches menu"
private const val PEPPER_SCOPE = "Pepper"
internal const val PROTON_SCOPE = "Proton"
private const val REDREADER_SCOPE = "RedReader"

internal fun supportStateOf(versionName: String, targets: List<AppTarget>): String {
    val target = targets.firstOrNull { it.version == versionName } ?: return NOT_SUPPORTED
    return if (target.isExperimental) EXPERIMENTAL else SUPPORTED
}

internal fun newestSupportedVersion(targets: List<AppTarget>): String =
    targets.filter { !it.isExperimental && it.version != null }.maxOrNull()?.version.orEmpty()

private val SEPARATORS = Regex("[\t\r\n]+")

private fun String.withoutSeparators() = replace(SEPARATORS, " ")

internal fun encodeCatalog(entries: List<Pair<String, String>>): String =
    entries.sortedBy { it.first }.joinToString(LINE_SEPARATOR) { (name, description) ->
        "${name.withoutSeparators()}$FIELD_SEPARATOR${description.withoutSeparators()}"
    }

internal fun familyPatchNames(patchNames: List<String>): List<String> =
    (patchNames + PATCHES_MENU_SCOPE).distinct().sorted()

internal fun encodeScopes(scopes: List<String>): String =
    scopes.map { it.withoutSeparators() }.filter { it.isNotBlank() }.joinToString(LINE_SEPARATOR)

private object AboutInfoResources

private val bundleVersion: String by lazy {
    AboutInfoResources::class.java.getResourceAsStream(BUNDLE_VERSION_RESOURCE)?.bufferedReader()?.use {
        it.readText().trim()
    } ?: throw PatchException("Patch bundle version resource $BUNDLE_VERSION_RESOURCE is unavailable")
}

internal fun patchesBundleVersion(): String = bundleVersion

private val patchCatalogLines: List<String> by lazy {
    AboutInfoResources::class.java.getResourceAsStream(PATCH_CATALOG_RESOURCE)?.bufferedReader()?.use {
        it.readLines()
    } ?: throw PatchException("Patch catalog resource $PATCH_CATALOG_RESOURCE is unavailable")
}

internal fun parseCatalog(lines: List<String>, packageName: String): List<Pair<String, String>> =
    lines.mapNotNull { line ->
        val fields = line.split(FIELD_SEPARATOR, limit = CATALOG_FIELDS)
        if (fields.size < 2 || fields[0] != packageName || fields[1].isBlank()) return@mapNotNull null
        fields[1] to fields.getOrElse(2) { "" }
    }.distinctBy { it.first }

internal fun patchCatalog(packageName: String) = parseCatalog(patchCatalogLines, packageName)

private val VARIANT_SUFFIX = Regex("""\s+\([^()]*\)$""")

private val CHANGELOG_SCOPE_ALIASES = mapOf(
    "BitTorrent" to listOf("Torrent menus"),
    "RedReader Alpha" to listOf("RedReader"),
    "VPN Super Unlimited Proxy" to listOf("VPN Super"),
    "µTorrent" to listOf("Torrent menus"),
)

private fun appScope(compatibility: Compatibility) =
    compatibility.name?.replace(VARIANT_SUFFIX, "")?.takeIf { it.isNotBlank() }

internal fun changelogScopes(compatibility: Compatibility): List<String> =
    appScope(compatibility)?.let { listOf(it) + CHANGELOG_SCOPE_ALIASES[it].orEmpty() }.orEmpty()

internal fun changelogAliases(compatibility: Compatibility): List<String> =
    changelogScopes(compatibility).filterNot { it == compatibility.name }

internal val CHANGELOG_FAMILIES: Map<String, List<Compatibility>> = mapOf(
    PEPPER_SCOPE to AppCompatibilities.PEPPER_APPS.toList(),
    PROTON_SCOPE to AppCompatibilities.PROTON_APPS.toList(),
    REDREADER_SCOPE to AppCompatibilities.REDREADER_APPS.toList(),
)

internal fun changelogFamily(packageName: String): String? =
    CHANGELOG_FAMILIES.entries.firstOrNull { (_, members) -> members.any { it.packageName == packageName } }?.key

internal fun familyScopes(family: String?) = listOfNotNull(SHARED_SCOPE, family)

internal fun fillAboutInfo(
    compatibility: Compatibility,
    updateCheckEnabled: Boolean = true,
    methods: List<MutableMethod> = mutableClassDefBy(ABOUT_INFO_CLASS).methods.toList(),
) {
    val name = compatibility.name.orEmpty()
    val packageName = compatibility.packageName
        ?: throw PatchException("Compatibility $name has no package name for its patch catalog")
    val entries = patchCatalog(packageName)

    fun fill(method: String, value: String) = methods.single { it.name == method }.returnEarly(escapeString(value))

    fill("appName", name)
    fill("bundleVersion", patchesBundleVersion())
    fill("supportState", supportStateOf(packageMetadata.versionName, compatibility.targets))
    fill("targetVersion", newestSupportedVersion(compatibility.targets))
    fill("catalog", encodeCatalog(entries))
    fill("changelogScopes", encodeScopes(changelogScopes(compatibility)))
    fill("familyScopes", encodeScopes(familyScopes(changelogFamily(packageName))))
    fill("familyPatchNames", encodeScopes(familyPatchNames(entries.map { it.first })))
    methods.single { it.name == "updateCheckEnabled" }.returnEarly(updateCheckEnabled)
}

private fun patchedCompatibility(compatibilities: Array<out Compatibility>): Compatibility {
    val packageName = packageMetadata.packageName
    return compatibilities.firstOrNull { it.packageName == packageName }
        ?: throw PatchException("No compatibility of ${compatibilities.map { it.name }} has package $packageName")
}

internal fun MutableClass.forwardAboutRows() =
    ABOUT_ROWS_STUBS.forEach { forwardStub(it, MENU_ABOUT_HOST_CLASS, targetName = it) }

internal fun addAboutRow(
    vararg compatibilities: Compatibility,
    updateCheckEnabled: Boolean = true,
) {
    val compatibility = patchedCompatibility(compatibilities)
    mutableClassDefBy(MENU_ABOUT_ROWS_CLASS).forwardAboutRows()
    fillAboutInfo(compatibility, updateCheckEnabled)
}

internal fun addAboutRow(dex: ExtensionDex, vararg compatibilities: Compatibility) {
    val compatibility = patchedCompatibility(compatibilities)
    dex.classDef(MENU_ABOUT_ROWS_CLASS).forwardAboutRows()
    fillAboutInfo(compatibility, methods = dex.classDef(ABOUT_INFO_CLASS).methods.toList())
}
