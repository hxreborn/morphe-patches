/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.patchesmenu

import app.morphe.patcher.patch.Compatibility
import app.morphe.patches.BundlePatches
import app.morphe.patches.shared.compat.AppCompatibilities
import java.io.File
import kotlin.test.Test
import kotlin.test.assertTrue

private val KOTLIN_SOURCES = File("src/main/kotlin")
private val EXTENSION_SOURCES = File("../extensions")
private const val MARKERS = "markPatchApplied|addAppliedPatch|fillAppliedPatch|fillPatchMetadata|fillPatchDetails|" +
    "fillPatchNameIfPresent|addAppliedPatchMetadata|appliedPatchMarkerPatch|markPatchMetadata|markFeaturePatched"
private val MODULE_BY_SOURCE_DIRECTORY = mapOf(
    "protonauthenticator" to "proton",
    "protonmail" to "proton",
    "protonpass" to "proton",
    "protonvpn" to "proton",
)

internal class AppliedPatchMarkerTest {
    private val menuApps: List<Compatibility> = listOf(
        AppCompatibilities.ALIEXPRESS,
        AppCompatibilities.BEREAL,
        AppCompatibilities.BITTORRENT,
        AppCompatibilities.BOTIM,
        AppCompatibilities.DEEPSEEK,
        AppCompatibilities.DSEEK,
        AppCompatibilities.DUOLINGO,
        AppCompatibilities.HIDDEN_SETTINGS,
        AppCompatibilities.KEEPA,
        AppCompatibilities.KICK,
        AppCompatibilities.LIFTOFF,
        AppCompatibilities.NETWORK_ANALYZER,
        AppCompatibilities.ONE_WEATHER,
        AppCompatibilities.OUTLOOK,
        AppCompatibilities.PATREON,
        AppCompatibilities.PHOTO_EDITOR_PRO,
        AppCompatibilities.PROTON_AUTHENTICATOR,
        AppCompatibilities.PROTON_MAIL,
        AppCompatibilities.PROTON_PASS,
        AppCompatibilities.PROTON_PASS_FDROID,
        AppCompatibilities.PROTON_VPN,
        AppCompatibilities.PROTON_VPN_FDROID,
        AppCompatibilities.READERA,
        AppCompatibilities.REDREADER,
        AppCompatibilities.REDREADER_ALPHA,
        AppCompatibilities.RIDMIK_KEYBOARD,
        AppCompatibilities.SHOWLY,
        AppCompatibilities.SNAPSEED,
        AppCompatibilities.TERABOX,
        AppCompatibilities.TRADINGVIEW,
        AppCompatibilities.LOCALSEND,
        AppCompatibilities.MOVIEBOX,
        AppCompatibilities.ULTIMEA,
        AppCompatibilities.UTORRENT,
        AppCompatibilities.VIBER,
        AppCompatibilities.VPN_SUPER,
        AppCompatibilities.WEATHER24,
    ) + AppCompatibilities.PEPPER_APPS

    private val kotlinTexts: Map<File, String> by lazy {
        KOTLIN_SOURCES.walkTopDown().filter { it.extension == "kt" }.associateWith { it.readText() }
    }

    private val extensionTexts = mutableMapOf<String, List<String>>()

    private fun textsSeeing(declared: BundlePatches.Declared): List<String> {
        val packageDirectory = File(KOTLIN_SOURCES, "app/morphe/patches/${declared.source}").parentFile
        val import = "import ${declared.className.substringBeforeLast('.')}.${declared.field}"
        return kotlinTexts.filter { (file, text) -> file.parentFile == packageDirectory || text.contains(import) }
            .values.toList()
    }

    private fun reachesAMarker(declared: BundlePatches.Declared): Boolean {
        val field = Regex.escape(declared.field)
        val markerCall = Regex("""\b($MARKERS)\((?:[^()]|\((?:[^()]|\([^()]*\))*\))*?\b$field\b""")
        val nameRead = Regex("""\b$field\.name\b|\{\s*$field\s*}""")
        return textsSeeing(declared).any { text -> markerCall.containsMatchIn(text) || nameRead.containsMatchIn(text) }
    }

    private fun extensionModule(source: String): String {
        val directories = source.split('/')
        val directory = if (directories.first() == "shared") directories[2] else directories.first()
        return MODULE_BY_SOURCE_DIRECTORY[directory] ?: directory
    }

    private fun namedInExtension(declared: BundlePatches.Declared): Boolean {
        val literal = "\"${declared.patch.name}\""
        val module = extensionModule(declared.source)
        val texts = extensionTexts.getOrPut(module) {
            File(EXTENSION_SOURCES, "$module/src/main/java").walkTopDown().filter { it.extension == "java" }
                .map { it.readText() }.toList()
        }
        return texts.any { it.contains(literal) }
    }

    @Test
    fun `every named patch of a menu app reports itself to the patch status page`() {
        // given
        val packages = menuApps.mapNotNull { it.packageName }.toSet()

        // when
        val unreported = BundlePatches.declared
            .filter { declared -> declared.patch.name != null }
            .map { declared ->
                declared to declared.patch.compatibility.orEmpty().filter { it.packageName in packages }.map { it.name }
            }
            .filter { (declared, apps) -> apps.isNotEmpty() && !reachesAMarker(declared) && !namedInExtension(declared) }
            .map { (declared, apps) -> "${apps.distinct().joinToString("/")}: ${declared.patch.name} (${declared.source})" }
            .distinct()
            .sorted()

        // then
        assertTrue(unreported.isEmpty(), "Patches the menu never marks applied:\n" + unreported.joinToString("\n"))
    }
}
