/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.keepa.misc.settings

import app.morphe.patcher.patch.PatchException
import app.morphe.patches.keepa.misc.KeepaScripts.node
import app.morphe.patches.keepa.misc.KeepaScripts.resource
import app.morphe.patches.keepa.misc.KeepaScripts.stockFile
import app.morphe.patches.keepa.misc.KeepaScripts.temp
import app.morphe.patches.keepa.misc.accounts.applySettingsEdits
import app.morphe.patches.keepa.misc.offercount.applyOfferCountFlags
import app.morphe.patches.keepa.misc.offercount.applyOverviewRows
import app.morphe.patches.keepa.misc.priceincrease.applyDropOptionsGate
import app.morphe.patches.keepa.misc.theme.selectThemeOnLaunch
import app.morphe.patches.keepa.misc.theme.switchableColors
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals

internal class MenuScriptEditsTest {

    private fun stockChunks(marker: String) =
        stockFile("bundle.mjs").parentFile.listFiles { file -> file.extension == "mjs" }!!
            .filter { it.name != "vendor.mjs" && it.readText().contains(marker) }
            .also { check(it.isNotEmpty()) { "No stock chunk contains $marker" } }

    private fun runNode(vararg args: String): String {
        val (exit, output) = node(*args)
        assertEquals(0, exit, output)
        return output
    }

    private fun checkSlots(edited: String) = node(
        resource("ivy-slots.js").absolutePath,
        stockFile("vendor.mjs").absolutePath,
        temp(edited),
    )

    private fun assertValidScript(text: String) {
        runNode("--check", temp(text))
    }

    private fun evaluatePrelude(bridge: String): String {
        val script = """
            console.error = () => {};
            const calls = [];
            globalThis.android = { content: { Context: { class: "Context" } } };
            globalThis.com = { tns: { NativeScriptApplication: { getInstance: () => "application" } } };
            globalThis.java = { lang: { Class: { forName: () => ({ getMethod: (name) => ({ invoke: (target, args) => {
              calls.push(name + ":" + args[0]);
              $bridge
            } }) }) } } };
        """.trimIndent() + "\n" + resource("switches.js").readText() +
            "\nhxKeepaOpenMenu();console.log(JSON.stringify([hxKeepaSwitches, calls]));"
        return runNode("-e", script)
    }

    @Test
    fun `menu row edits apply to stock with and without Multiple accounts`() {
        val stock = stockFile("src_app_features_settings_settings_component_ts.mjs").readText()
        val menuOnly = applyMenuRowEdits(stock)
        val menuFirst = applySettingsEdits(menuOnly)
        val accountsFirst = applyMenuRowEdits(applySettingsEdits(stock))

        assertEquals(menuFirst, accountsFirst)
        for (edited in listOf(menuOnly, menuFirst)) {
            assertValidScript(edited)
            assertEquals(0, checkSlots(edited).first, checkSlots(edited).second)
        }
        assertNotEquals(0, checkSlots(menuOnly.replace("decls:54,vars:70", "decls:52,vars:70")).first)
    }

    @Test
    fun `menu row edits fail closed on an edited chunk`() {
        val edited = applyMenuRowEdits(stockFile("src_app_features_settings_settings_component_ts.mjs").readText())

        assertFailsWith<PatchException> { applyMenuRowEdits(edited) }
    }

    @Test
    fun `switches prelude goes right after the bundle import`() {
        val bundle = """import*as g from"~/package.json";export const a=1;"""

        assertEquals(
            """import*as g from"~/package.json";prelude;export const a=1;""",
            insertAfterBundleImport(bundle, "prelude;"),
        )
        assertFailsWith<PatchException> { insertAfterBundleImport("export const a=1;", "prelude;") }
    }

    @Test
    fun `switches prelude reads the saved switches and opens the menu`() {
        val saved = """return JSON.stringify({ amoled: false, offerCounts: false, priceIncrease: true });"""

        assertEquals(
            """[{"amoled":false,"offerCounts":false,"priceIncrease":true},["switches:application","openMenu:application"]]""",
            evaluatePrelude(saved),
        )
    }

    @Test
    fun `switches prelude turns everything on when the read fails`() {
        assertEquals(
            """[{"amoled":true,"offerCounts":true,"priceIncrease":true},["switches:application","openMenu:application"]]""",
            evaluatePrelude("""throw new Error("unavailable");"""),
        )
    }

    @Test
    fun `offer count edits follow the switch`() {
        val flags = applyOfferCountFlags(
            "const t={COUNT_NEW:{index:11,isRestricted:!0},COUNT_USED:{index:12,isRestricted:!0}};",
        )
        val rows = applyOverviewRows(
            "const u=[r?m:ListItemUtil.getCsvType(e,16,o),c?m:this.getListItemCsvTypeWithStats(e,9)," +
                "ListItemUtil.getAsin()];",
            "fixture",
        )
        val script = """
            const r=false,c=false,m="",e={},o={};
            const ListItemUtil={getCsvType:(a,type)=>type,getAsin:()=>"asin"};
            for(const offerCounts of [true,false]){
              globalThis.hxKeepaSwitches={offerCounts};
              $flags
              const build={getListItemCsvTypeWithStats:(a,type)=>type,run(){$rows return u}};
              console.log(JSON.stringify([t.COUNT_NEW.isRestricted,t.COUNT_USED.isRestricted,build.run()]));
            }
        """

        assertEquals(
            "[false,false,[16,9,11,12,\"asin\"]]\n[true,true,[16,9,\"asin\"]]",
            runNode("-e", script),
        )
    }

    @Test
    fun `price increase edit keeps the stock gate when switched off`() {
        val gate = applyDropOptionsGate("!this.hasData&&this.isDropSelected||(this.showDropOptions=!0);", "fixture")
        val script = """
            for(const priceIncrease of [true,false]){
              globalThis.hxKeepaSwitches={priceIncrease};
              const shown=[[false,true],[false,false],[true,true]].map(([hasData,isDropSelected])=>
                !!(function(){$gate return this.showDropOptions}).call({hasData,isDropSelected}));
              console.log(JSON.stringify(shown));
            }
        """

        assertEquals("[true,true,true]\n[false,true,true]", runNode("-e", script))
    }

    @Test
    fun `launch theme comes from the extension and falls back to stock`() {
        val launch = selectThemeOnLaunch(
            """var n=t.metaData.getInt("SET_THEME_ON_LAUNCH",-1);-1!==n&&e.setTheme(n)""",
        )
        val script = """
            console.error = () => {};
            globalThis.android = { app: { Activity: { class: "Activity" } } };
            const themes = [];
            const t = { metaData: { getInt: () => 1 } }, e = { setTheme: (theme) => themes.push(theme) };
            for (const invoke of [() => ({ intValue: () => 2 }), () => { throw new Error("unavailable"); }]) {
              globalThis.java = { lang: {
                Integer: { TYPE: "int", valueOf: (value) => value },
                Class: { forName: () => ({ getMethod: () => ({ invoke }) }) },
              } };
              (() => { $launch })();
            }
            console.log(JSON.stringify(themes));
        """

        assertEquals("[2,1]", runNode("-e", script))
        assertFailsWith<PatchException> { selectThemeOnLaunch(launch) }
    }

    @Test
    fun `black theme colors pass the syntax check on stock`() {
        val stock = stockFile("bundle.mjs").parentFile.listFiles { file -> file.extension == "mjs" }!!
            .associate { it.name to it.readText() }
        val switched = switchableColors(stock)

        switched.filter { it.value != stock[it.key] }.values.forEach(::assertValidScript)
        assertFailsWith<PatchException> { switchableColors(stock - "bundle.mjs") }
    }

    @Test
    fun `launch theme edit passes the syntax check on stock`() {
        assertValidScript(selectThemeOnLaunch(stockFile("vendor.mjs").readText()))
    }

    @Test
    fun `switched product edits pass the syntax check on stock`() {
        assertValidScript(applyOfferCountFlags(stockFile("bundle.mjs").readText()))
        stockChunks("getListItemCsvTypeWithStats").forEach { assertValidScript(applyOverviewRows(it.readText(), it.name)) }
        stockChunks("showDropOptions").forEach { assertValidScript(applyDropOptionsGate(it.readText(), it.name)) }
    }

    @Test
    fun `switches prelude passes the syntax check on the stock bundle`() {
        val prelude = resource("switches.js").readText()

        assertValidScript(insertAfterBundleImport(stockFile("bundle.mjs").readText(), prelude))
    }
}
