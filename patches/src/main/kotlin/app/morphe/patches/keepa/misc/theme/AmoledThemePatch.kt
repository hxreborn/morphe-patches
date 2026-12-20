/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.keepa.misc.theme

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.decode
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.util.findElementByAttributeValueOrThrow

private const val BLACK = "#000000"
private const val SLATE = "#1e293b"
private const val DAY_COLORS = "res/values/colors.xml"
private const val NIGHT_COLORS = "res/values-night/colors.xml"
private val NIGHT_NATIVE_COLORS = listOf("ns_background", "ns_splash")
private const val DIALOG_COLOR = "ns_card_dark"
private const val ASSETS = "assets/app"
private const val BUNDLE = "bundle.mjs"

private val chunkAppBackground = Regex("""--bg-app: #0f172a;""")
private val graphCardBackground = Regex("""(\.graph-theme\.graph-dark\[_ngcontent-%COMP%] \{\\n\s*--bg-app: #000000;\\n\s*--bg-card: )#1e293b""")
private val graphDarkTheme = Regex("""(theme\(e\)\{return e\?\{background:)"#1e293b"(,gridColor:"#cbd5e1",tickColor:"rgba\(203, 213, 225, 0\.11\)",symbolFill:)"#1e293b"""")
private val graphImageBackground = Regex("""cBackground:"1e293b"""")
private val bundleAppBackground = Regex(""""--bg-app","value":"#0f172a"""")
private val bundleInputBackground = Regex(""""--bg-input","value":"rgba\(15, 23, 42, 0\.5\)"""")
private val bundleDarkRule = Regex("""\{"type":"rule","selectors":\[".ns-dark"(?:,".ns-dark .ns-modal")?],"declarations":\[[^\]]*\]\}""")
private const val DARK_CONTAINER_RULE =
    """,{"type":"rule","selectors":[".ns-dark .card",".ns-dark .bg-card"],""" +
        """"declarations":[{"type":"declaration","property":"background-color","value":"var(--bg-app)"}]}"""

@Suppress("unused")
val amoledThemePatch = patch(
    name = "AMOLED dark theme",
    description = "Replaces the dark theme background with pure black.",
) {
    compatibleWith(AppCompatibilities.KEEPA)
    dependsOn(removePairipProtectionPatch)

    execute {
        document(NIGHT_COLORS).use { document ->
            val colors = document.getElementsByTagName("color")

            NIGHT_NATIVE_COLORS.forEach { name ->
                colors.findElementByAttributeValueOrThrow("name", name).textContent = BLACK
            }
        }

        document(DAY_COLORS).use { document ->
            document.getElementsByTagName("color")
                .findElementByAttributeValueOrThrow("name", DIALOG_COLOR)
                .textContent = BLACK
        }

        decode("$ASSETS/*.mjs")
        val scripts = resourceFile(ASSETS).listFiles { file -> file.extension == "mjs" }
            ?: throw PatchException("Could not read the application bundle directory.")

        scripts.forEach { script ->
            val source = script.readText()
            val updated = if (script.name == BUNDLE) {
                if (bundleAppBackground.findAll(source).count() != 1) {
                    throw PatchException("Could not uniquely find the dark app background in $BUNDLE.")
                }
                val darkRule = bundleDarkRule.findAll(source).singleOrNull()
                    ?: throw PatchException("Could not uniquely find the dark theme rule in $BUNDLE.")
                source.replace(darkRule.value, darkRule.value + DARK_CONTAINER_RULE)
                    .replace(bundleAppBackground, """"--bg-app","value":"$BLACK"""")
                    .replace(bundleInputBackground, """"--bg-input","value":"$SLATE"""")
            } else {
                source.replace(chunkAppBackground, "--bg-app: $BLACK;")
                    .replace(graphCardBackground, "$1$BLACK")
                    .replace(graphDarkTheme, """$1"$BLACK"$2"$BLACK"""")
                    .replace(graphImageBackground, """cBackground:"000000"""")
            }
            if (updated != source) script.writeText(updated)
        }
    }
}
