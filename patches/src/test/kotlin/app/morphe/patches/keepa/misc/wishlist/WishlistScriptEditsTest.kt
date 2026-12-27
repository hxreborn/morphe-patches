/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.keepa.misc.wishlist

import app.morphe.patcher.patch.PatchException
import app.morphe.patches.keepa.misc.KeepaScripts.node
import app.morphe.patches.keepa.misc.KeepaScripts.resource
import app.morphe.patches.keepa.misc.KeepaScripts.stockFile
import app.morphe.patches.keepa.misc.KeepaScripts.temp
import app.morphe.patches.keepa.misc.accounts.applyManageEdits
import app.morphe.patches.keepa.misc.accounts.applyNetworkEdits
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

internal class WishlistScriptEditsTest {

    private fun stock(name: String) = stockFile(name).readText()

    private fun assertValidScript(text: String) {
        val (exit, output) = node("--check", temp(text))
        assertEquals(0, exit, output)
    }

    private fun checkSlots(edited: String) = node(
        resource("ivy-slots.js").absolutePath,
        stockFile("vendor.mjs").absolutePath,
        temp(edited),
    )

    private fun runHarness(harness: String, script: String) {
        val (exit, output) = node(resource(harness).absolutePath, resource(script).absolutePath)
        assertEquals(0, exit, output)
    }

    private fun wishlistBundle(bundle: String) = applyWishlistRuntime(bundle, resource("wishlist.js").readText())

    private fun accountsBundle(bundle: String) = applyNetworkEdits(bundle, resource("accounts.js").readText())

    @Test
    fun `runtime edit applies to the bundle with and without Multiple accounts in both orders`() {
        val bundle = stock("bundle.mjs")
        val alone = wishlistBundle(bundle)
        val wishlistFirst = accountsBundle(alone)
        val accountsFirst = wishlistBundle(accountsBundle(bundle))

        for (edited in listOf(alone, wishlistFirst, accountsFirst)) {
            assertValidScript(edited)
            assertTrue("globalThis.hxKeepaWishlist.attach(this," in edited)
            assertTrue("this.handleAppResume();globalThis.hxKeepaWishlist.resumed(this)" in edited)
        }
        for (edited in listOf(wishlistFirst, accountsFirst)) assertTrue("hxAccountsRuntime.attach(this," in edited)
        assertTrue("\"./src/app/services/network/web-socket-message.ts\"(" in bundle)
    }

    @Test
    fun `tracked list edit applies with and without Multiple accounts in both orders`() {
        val manage = stock("src_app_features_manage_manage_routes_ts.mjs")
        val alone = applyTrackedListEdit(manage)
        val wishlistFirst = applyManageEdits(alone)
        val accountsFirst = applyTrackedListEdit(applyManageEdits(manage))

        assertEquals(wishlistFirst, accountsFirst)
        assertValidScript(alone)
        assertValidScript(wishlistFirst)
    }

    @Test
    fun `browse edits keep the script valid and its template slots consistent`() {
        val browse = stock("src_app_features_browse_browse_routes_ts.mjs")
        val edited = applyBrowseEdits(browse)

        assertValidScript(edited)
        assertEquals(checkSlots(browse), checkSlots(edited))
        val misnumbered = edited.replace(
            """BrowseComponent_Conditional_7_Template,1,2,"Button",7)""",
            """BrowseComponent_Conditional_7_Template,1,1,"Button",7)""",
        )
        assertNotEquals(misnumbered, edited)
        assertTrue("BrowseComponent_Conditional_7_Template: vars 1, expected 2" in checkSlots(misnumbered).second)
    }

    @Test
    fun `browse edits fail closed on an edited chunk`() {
        val edited = applyBrowseEdits(stock("src_app_features_browse_browse_routes_ts.mjs"))

        assertFailsWith<PatchException> { applyBrowseEdits(edited) }
    }

    @Test
    fun `tracked list edit fails closed on an edited chunk`() {
        val edited = applyTrackedListEdit(stock("src_app_features_manage_manage_routes_ts.mjs"))

        assertFailsWith<PatchException> { applyTrackedListEdit(edited) }
    }

    @Test
    fun `runtime edit fails closed without the network module`() {
        val bundle = stock("bundle.mjs")
        val without = bundle.replace("\"./src/app/services/network/network.service.ts\"(", "\"./missing.ts\"(")

        assertNotEquals(bundle, without)
        assertFailsWith<PatchException> { wishlistBundle(without) }
    }

    @Test
    fun `runtime edit fails closed without the resume listener`() {
        val bundle = stock("bundle.mjs")
        val without = bundle.replace("this._resumeHandler=()=>this.handleAppResume();", "")

        assertNotEquals(bundle, without)
        assertFailsWith<PatchException> { wishlistBundle(without) }
    }

    @Test
    fun `runtime edit fails closed without the message class`() {
        val bundle = stock("bundle.mjs")
        val without = bundle.replace("()=>WebSocketMessage}", "()=>RenamedMessage}")

        assertNotEquals(bundle, without)
        assertFailsWith<PatchException> { wishlistBundle(without) }
    }

    @Test
    fun `wishlist runtime answers the sync requests`() {
        runHarness("wishlist-harness.js", "wishlist.js")
    }

    @Test
    fun `wishlist reader reads every page or says why not`() {
        runHarness("wishlist-read-harness.js", "wishlist-read.js")
    }
}
