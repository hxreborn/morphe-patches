/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.all.misc.resources

import app.morphe.patches.BundlePatches
import app.morphe.patches.elements
import app.morphe.patches.parseManifest
import app.morphe.patches.shared.compat.AppCompatibilities
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

private const val VIBER_PACKAGE = "com.viber.voip"

private const val ALIEXPRESS_PACKAGE = "com.alibaba.aliexpresshd"

private val DEEPSEEK_PACKAGES = AppCompatibilities.DEEPSEEK_APPS.mapNotNull { it.packageName }.toSet()

private const val PATCH_DESCRIPTION_PREFIX = "hx_patch_description_"

private const val PATCH_NAME_PREFIX = "hx_patch_name_"

private val ADDRESOURCES = File("src/main/resources/addresources")

private val APP_IDS = ADDRESOURCES.resolve("values").list().orEmpty().sorted()

private val FORMAT_SPECIFIER = Regex("%(\\d+\\$)?[sd]")

private val UNESCAPED_QUOTE = Regex("(?<!\\\\)['\"]")

private val NAME_SEPARATORS = Regex("[^a-z0-9]+")

private val ALL_LOCALES = (localesBulgarianRussian + localesDeepSeek + localesAliExpress).distinct()

private val TRANSLATED_LOCALES = ALL_LOCALES.filterNot { it.isDefaultLocale() }

internal class AddResourcesTest {
    private fun strings(locale: AppLocale, appId: String): Map<String, String>? {
        val file = ADDRESOURCES.resolve("${locale.getSrcLocaleFolderName()}/$appId/strings.xml")
        if (!file.isFile) return null
        return parseStrings(file.readText())
    }

    private fun parseStrings(xml: String) =
        parseManifest(xml).elements("string").associate { it.getAttribute("name") to it.textContent }

    private fun defaultStrings(appId: String) = checkNotNull(strings(localesEnglish.single(), appId)) { appId }

    private fun unescaped(text: String) = text.replace("\\'", "'").replace("\\\"", "\"").replace("\\\\", "\\")

    @Test
    fun `translate only strings the default locale has, with the same format arguments`() {
        APP_IDS.forEach { appId ->
            val defaults = defaultStrings(appId)
            TRANSLATED_LOCALES.forEach { locale ->
                strings(locale, appId)?.forEach { (name, text) ->
                    val english = checkNotNull(defaults[name]) { "$locale $appId has extra $name" }
                    assertEquals(
                        FORMAT_SPECIFIER.findAll(english).map { it.value }.sorted().toList(),
                        FORMAT_SPECIFIER.findAll(text).map { it.value }.sorted().toList(),
                        "$locale $appId $name",
                    )
                }
            }
        }
    }

    @Test
    fun `escape every quote in bundled strings`() {
        APP_IDS.forEach { appId ->
            ALL_LOCALES.forEach { locale ->
                strings(locale, appId)?.forEach { (name, text) ->
                    assertTrue(!UNESCAPED_QUOTE.containsMatchIn(text), "$locale $appId $name")
                }
            }
        }
    }

    @Test
    fun `bundle every translation as converted JSON`() {
        APP_IDS.forEach { appId ->
            TRANSLATED_LOCALES.forEach { locale ->
                val translated = strings(locale, appId) ?: return@forEach
                val json = javaClass.getResourceAsStream(
                    "/addresources-json/${locale.getSrcLocaleFolderName()}/$appId.json",
                )
                assertNotNull(json, "$locale $appId")
                val text = json.use { it.readBytes().decodeToString() }
                translated.keys.forEach { name -> assertTrue("\"$name\":" in text, "$locale $appId $name") }
            }
        }
    }

    private fun hostLabels(locale: AppLocale): Map<String, String> {
        val path = "/deepseek/${locale.getSrcLocaleFolderName()}/strings.xml"
        val labels = checkNotNull(javaClass.getResourceAsStream(path)) { path }.use { it.readBytes().decodeToString() }
        return parseStrings(labels)
    }

    @Test
    fun `translate every DeepSeek menu string without a closing period`() {
        localesDeepSeek.filterNot { it.isDefaultLocale() }.forEach { locale ->
            listOf("deepseek", "patchesmenu").forEach { appId ->
                val translated = checkNotNull(strings(locale, appId)) { "$locale $appId" }
                val labels = if (appId == "deepseek") hostLabels(locale) else emptyMap()

                assertEquals(defaultStrings(appId).keys - translated.keys, labels.keys, "$locale $appId")
                (translated + labels).forEach { (name, text) ->
                    assertTrue(!text.endsWith(".") && !text.endsWith("。"), "$locale $appId $name")
                    assertTrue(!UNESCAPED_QUOTE.containsMatchIn(text), "$locale $appId $name")
                }
            }
        }
    }

    private fun namedPatches(packages: Set<String>) = BundlePatches.declared.map { it.patch }
        .filter { patch -> patch.name != null && patch.compatibility.orEmpty().any { it.packageName in packages } }

    private val viberPatches = namedPatches(setOf(VIBER_PACKAGE))

    private val deepSeekPatches = namedPatches(DEEPSEEK_PACKAGES)

    private val aliExpressPatches = namedPatches(setOf(ALIEXPRESS_PACKAGE))

    private fun resourceName(prefix: String, patchName: String) =
        prefix + NAME_SEPARATORS.replace(patchName.lowercase(), "_").trim('_')

    private fun bundledStrings(appId: String, prefix: String) =
        defaultStrings(appId).filterKeys { it.startsWith(prefix) }.mapValues { unescaped(it.value) }

    @Test
    fun `keep Viber patch descriptions in step with the patches`() {
        val expected = viberPatches.associate { resourceName(PATCH_DESCRIPTION_PREFIX, it.name!!) to it.description.orEmpty() }

        assertEquals(expected, bundledStrings("viber", PATCH_DESCRIPTION_PREFIX))
    }

    @Test
    fun `keep Viber patch names in step with the patches`() {
        val expected = viberPatches.associate { resourceName(PATCH_NAME_PREFIX, it.name!!) to it.name!! }

        assertEquals(expected, bundledStrings("viber", PATCH_NAME_PREFIX))
    }

    @Test
    fun `keep AliExpress patch names and descriptions in step with the patches`() {
        val names = aliExpressPatches.associate { resourceName(PATCH_NAME_PREFIX, it.name!!) to it.name!! }
        val descriptions =
            aliExpressPatches.associate { resourceName(PATCH_DESCRIPTION_PREFIX, it.name!!) to it.description.orEmpty() }

        assertEquals(names, bundledStrings("aliexpress", PATCH_NAME_PREFIX))
        assertEquals(descriptions, bundledStrings("aliexpress", PATCH_DESCRIPTION_PREFIX))
    }

    @Test
    fun `keep DeepSeek patch names in step with the patches`() {
        val expected = deepSeekPatches.associate { resourceName(PATCH_NAME_PREFIX, it.name!!) to it.name!! }

        assertEquals(expected, bundledStrings("deepseek", PATCH_NAME_PREFIX))
    }

    @Test
    fun `describe every DeepSeek patch in the menu`() {
        val expected = deepSeekPatches.map { resourceName(PATCH_DESCRIPTION_PREFIX, it.name!!) }.toSet()

        assertEquals(expected, bundledStrings("deepseek", PATCH_DESCRIPTION_PREFIX).keys)
    }
}
