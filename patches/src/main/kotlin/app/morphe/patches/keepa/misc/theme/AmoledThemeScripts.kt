/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.keepa.misc.theme

import app.morphe.patcher.patch.PatchException
import app.morphe.patches.keepa.misc.Edit
import app.morphe.patches.keepa.misc.MinifiedSource

private const val SWITCH = "globalThis.hxKeepaSwitches.amoled"
private const val BLACK = "#000000"
private const val SLATE = "#1e293b"
private const val NAVY = "#0f172a"
private const val STOCK_INPUT = "rgba(15, 23, 42, 0.5)"
private const val STARTUP_THEME_CLASS = "app.hxreborn.extension.keepa.theme.StartupTheme"

private const val DARK_CONTAINER_RULE =
    """{"type":"rule","selectors":[".ns-dark .card",".ns-dark .bg-card"],""" +
        """"declarations":[{"type":"declaration","property":"background-color","value":"var(--bg-app)"}]}"""

private fun choice(black: String, stock: String) = """($SWITCH?"$black":"$stock")"""

private fun cssChoice(black: String, stock: String) = "\"+${choice(black, stock)}+\""

private class ScriptAnchor(
    val label: String,
    val occurrences: Int,
    val pattern: Regex,
    val replacement: (MatchResult) -> String,
)

private val scriptAnchors = listOf(
    ScriptAnchor(
        "dark theme rule",
        1,
        Regex("""\{"type":"rule","selectors":\[".ns-dark"(?:,".ns-dark .ns-modal")?],"declarations":\[[^\]]*]\}"""),
    ) { "${it.value},...($SWITCH?[$DARK_CONTAINER_RULE]:[])" },
    ScriptAnchor(
        "dark app background",
        1,
        Regex(""""--bg-app","value":"$NAVY""""),
    ) { """"--bg-app","value":${choice(BLACK, NAVY)}""" },
    ScriptAnchor(
        "dark input background",
        1,
        Regex(""""--bg-input","value":"${Regex.escape(STOCK_INPUT)}""""),
    ) { """"--bg-input","value":${choice(SLATE, STOCK_INPUT)}""" },
    ScriptAnchor(
        "graph app background",
        4,
        Regex("""--bg-app: $NAVY;"""),
    ) { "--bg-app: ${cssChoice(BLACK, NAVY)};" },
    ScriptAnchor(
        "graph card background",
        4,
        Regex("""(\.graph-theme\.graph-dark\[_ngcontent-%COMP%] \{\\n\s*--bg-app: [^\\]*;\\n\s*--bg-card: )$SLATE"""),
    ) { it.groupValues[1] + cssChoice(BLACK, SLATE) },
    ScriptAnchor(
        "graph dark theme",
        4,
        Regex("""(theme\(e\)\{return e\?\{background:)"$SLATE"(,gridColor:"#cbd5e1",tickColor:"rgba\(203, 213, 225, 0\.11\)",symbolFill:)"$SLATE""""),
    ) { it.groupValues[1] + choice(BLACK, SLATE) + it.groupValues[2] + choice(BLACK, SLATE) },
    ScriptAnchor(
        "graph image background",
        4,
        Regex("""cBackground:"1e293b""""),
    ) { "cBackground:${choice("000000", "1e293b")}" },
)

internal fun switchableColors(scripts: Map<String, String>): Map<String, String> =
    scriptAnchors.fold(scripts) { sources, anchor ->
        val found = sources.values.sumOf { anchor.pattern.findAll(it).count() }
        if (found != anchor.occurrences) {
            throw PatchException("Expected ${anchor.occurrences} ${anchor.label} anchors in the scripts, found $found")
        }
        sources.mapValues { (_, source) -> anchor.pattern.replace(source, anchor.replacement) }
    }

internal fun selectThemeOnLaunch(vendor: String): String {
    val source = MinifiedSource(vendor, "vendor.mjs")
    source.splice(
        Edit(
            "theme on launch",
            """.metaData.getInt("SET_THEME_ON_LAUNCH",-1);-1!==@{theme}&&@{activity}.setTheme(@{theme})""",
            """.metaData.getInt("SET_THEME_ON_LAUNCH",-1);-1!==@{theme}&&@{activity}.setTheme((()=>{try{""" +
                """return java.lang.Class.forName("$STARTUP_THEME_CLASS").getMethod("select",""" +
                """[android.app.Activity.class,java.lang.Integer.TYPE])""" +
                """.invoke(null,[@{activity},java.lang.Integer.valueOf(@{theme})]).intValue()}""" +
                """catch(err){console.error("HX launch theme: "+err);return @{theme}}})())""",
        ),
    )
    return source.toString()
}
