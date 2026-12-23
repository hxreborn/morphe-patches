/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.keepa.misc.accounts

import app.morphe.patches.keepa.misc.KeepaScripts.node
import app.morphe.patches.keepa.misc.KeepaScripts.resource
import app.morphe.patches.keepa.misc.KeepaScripts.stockFile
import app.morphe.patches.keepa.misc.KeepaScripts.temp
import app.morphe.patches.keepa.misc.constsCount
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

internal class MultipleAccountsAnchorsTest {

    private val STOCK_MANAGE_CONSTS = 104

    private fun stock(name: String) = stockFile(name).readText()

    private fun editedBundle() = applyNetworkEdits(stock("bundle.mjs"), resource("accounts.js").readText())
    private fun editedSettings() = applySettingsEdits(stock("src_app_features_settings_settings_component_ts.mjs"))
    private fun editedManage() = applyManageEdits(stock("src_app_features_manage_manage_routes_ts.mjs"))

    @Test
    fun editedFilesPassNodeSyntaxCheck() {
        for (edited in listOf(editedBundle(), editedSettings(), editedManage())) {
            val (exit, output) = node("--check", temp(edited))
            assertEquals(0, exit, "node --check failed: $output")
        }
    }

    @Test
    fun manageConstsCountMatchesStock() {
        val manage = stock("src_app_features_manage_manage_routes_ts.mjs")
        assertEquals(STOCK_MANAGE_CONSTS, constsCount(manage, "ManageComponent"))
    }

    @Test
    fun editedTemplatesKeepIvySlotsConsistent() {
        val vendor = stockFile("vendor.mjs").absolutePath
        val checker = resource("ivy-slots.js").absolutePath
        for (edited in listOf(editedSettings(), editedManage())) {
            val (exit, output) = node(checker, vendor, temp(edited))
            assertEquals(0, exit, output)
        }
        val misnumbered = editedSettings().replace("s.eq3(13,hxAccountsRow", "s.eq3(12,hxAccountsRow")
        assertNotEquals(0, node(checker, vendor, temp(misnumbered)).first, "slot checker accepted a misnumbered binding")
    }

    @Test
    fun runtimeRoutesAcrossAccounts() {
        val (exit, output) = node(resource("accounts-harness.js").absolutePath, resource("accounts.js").absolutePath)
        assertEquals(0, exit, output)
    }
}
