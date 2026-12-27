/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.keepa.misc.wishlist

import app.morphe.patches.keepa.misc.Edit
import app.morphe.patches.keepa.misc.MinifiedSource
import app.morphe.patches.keepa.misc.settings.insertAfterBundleImport

private const val MESSAGE_MODULE = "./src/app/services/network/web-socket-message.ts"
private const val NETWORK_MODULE = "./src/app/services/network/network.service.ts"

internal fun applyWishlistRuntime(bundle: String, runtime: String): String {
    val source = MinifiedSource(bundle, "bundle.mjs")
    source.find("message class", """"$MESSAGE_MODULE"(@{a},@{b},@{c}){@{c}.d(@{b},{@{key}:()=>WebSocketMessage})""")
    source.find("network module header", """"$NETWORK_MODULE"(@{module},@{exports},@{require}){""")
    source.splice(
        Edit(
            "NetworkService constructor end",
            """this.reconnect(!0);this.listenForTurnstileEvents()}""",
            """globalThis.hxKeepaWishlist.attach(this,@{require});this.reconnect(!0);this.listenForTurnstileEvents()}""",
        ),
    )
    source.splice(
        Edit(
            "NetworkService resume listener",
            """this._resumeHandler=()=>this.handleAppResume();""",
            """this._resumeHandler=()=>{this.handleAppResume();globalThis.hxKeepaWishlist.resumed(this)};""",
        ),
    )
    return insertAfterBundleImport(source.toString(), runtime)
}

internal fun applyBrowseEdits(chunk: String): String {
    val source = MinifiedSource(chunk, "browse chunk")
    browseEdits.forEach(source::splice)
    return source.toString()
}

internal fun applyTrackedListEdit(chunk: String): String {
    val source = MinifiedSource(chunk, "manage chunk")
    source.splice(
        Edit(
            "tracked list reload flag",
            """this._reloadWhenShown=!1;this._trackingsChangedSubscription=""",
            """this._reloadWhenShown=!1;globalThis.hxKeepaWishlist.watchTrackedList(this);""" +
                """this._trackingsChangedSubscription=""",
        ),
    )
    return source.toString()
}

private val browseEdits = listOf(
    Edit(
        "Browse start address",
        """this.webViewSrc=this._urlService.getAmazon(this._domainId);""",
        """this.webViewSrc=this._urlService.getAmazon(this._domainId)+globalThis.hxKeepaWishlist.takeBrowsePath();""",
    ),
    Edit(
        "overview button tap",
        """return @{core}.@{resetView}(@{tapped}.openOverview())""",
        """return @{core}.@{resetView}(@{tapped}.webViewCurrentUrlIsAsin?@{tapped}.openOverview():""" +
            """globalThis.hxKeepaWishlist.selectList(@{tapped}))""",
    ),
    Edit(
        "overview button icon",
        """@{i}.@{property}("text",@{shown}.icons.table_view)""",
        """@{i}.@{property}("text",@{shown}.webViewCurrentUrlIsAsin?@{shown}.icons.table_view:"\uE627")""" +
            """("col",@{shown}.webViewCurrentUrlIsAsin?2:3)""",
    ),
    Edit(
        "overview button vars",
        """BrowseComponent_Conditional_7_Template,1,1,"Button",7)""",
        """BrowseComponent_Conditional_7_Template,1,2,"Button",7)""",
    ),
    Edit(
        "overview button condition",
        """(@{page}.webViewCurrentUrlIsAsin?7:-1)""",
        """(@{page}.webViewCurrentUrlIsAsin||globalThis.hxKeepaWishlist.isListPage(@{page}.webViewCurrentUrl)?7:-1)""",
    ),
)
