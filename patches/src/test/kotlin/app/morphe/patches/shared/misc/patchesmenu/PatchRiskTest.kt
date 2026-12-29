/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.patchesmenu

import app.morphe.patches.ADDRESOURCES
import app.morphe.patches.BundlePatches
import app.morphe.patches.parseStrings
import app.morphe.patches.patchStringName
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private const val RISK_PREFIX = "hx_patch_risk_"

private const val MAX_SENTENCES = 2

private val SENTENCE_END = Regex("[.。]")

internal class PatchRiskTest {
    private fun risks(locale: String, app: String): Map<String, String> {
        val file = ADDRESOURCES.resolve("$locale/$app/strings.xml")
        if (!file.exists()) return emptyMap()
        return parseStrings(file.readText()).filterKeys { it.startsWith(RISK_PREFIX) }
    }

    private val apps = ADDRESOURCES.resolve("values").list().orEmpty().filter { risks("values", it).isNotEmpty() }

    private fun riskNames(app: String) = BundlePatches.declared.filter { it.source.startsWith("$app/") }
        .mapNotNull { it.patch.name }
        .map { patchStringName(RISK_PREFIX, it) }
        .toSet()

    @Test
    fun `every risk text belongs to a named patch of its app`() {
        assertTrue(apps.isNotEmpty())
        apps.forEach { app -> assertEquals(emptySet(), risks("values", app).keys - riskNames(app), app) }
    }

    @Test
    fun `a risk text has at most two sentences and no closing period`() {
        ADDRESOURCES.list().orEmpty().forEach { locale ->
            apps.forEach { app ->
                risks(locale, app).forEach { (name, text) ->
                    val sentences = text.split(SENTENCE_END)

                    assertTrue(sentences.size <= MAX_SENTENCES, "$locale $name")
                    assertTrue(sentences.all { it.isNotBlank() }, "$locale $name")
                }
            }
        }
    }

    @Test
    fun `every translation of an app has all its risk texts`() {
        ADDRESOURCES.list().orEmpty().forEach { locale ->
            apps.filter { ADDRESOURCES.resolve("$locale/$it/strings.xml").exists() }.forEach { app ->
                assertEquals(risks("values", app).keys, risks(locale, app).keys, "$locale $app")
            }
        }
    }
}
