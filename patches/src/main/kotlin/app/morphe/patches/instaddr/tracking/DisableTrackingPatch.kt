/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.instaddr.tracking

import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.smali.addOverride
import com.android.tools.smali.dexlib2.AccessFlags

private const val TAG_MANAGER_HOST = "www.googletagmanager.com"
private const val WEB_VIEW = "Landroid/webkit/WebView;"
private const val WEB_RESOURCE_REQUEST = "Landroid/webkit/WebResourceRequest;"
private const val WEB_RESOURCE_RESPONSE = "Landroid/webkit/WebResourceResponse;"

@Suppress("unused")
val disableTrackingPatch = patch(
    name = "Disable tracking",
    description = "Stops Google Analytics on the app's pages.",
) {
    compatibleWith(AppCompatibilities.INSTADDR)

    execute {
        PageClientFingerprint.classDef.addOverride(
            "shouldInterceptRequest",
            listOf(WEB_VIEW, WEB_RESOURCE_REQUEST),
            WEB_RESOURCE_RESPONSE,
            AccessFlags.PUBLIC,
            5,
            """
                invoke-interface { p2 }, $WEB_RESOURCE_REQUEST->getUrl()Landroid/net/Uri;
                move-result-object v0
                invoke-virtual { v0 }, Landroid/net/Uri;->getHost()Ljava/lang/String;
                move-result-object v0
                const-string v1, "$TAG_MANAGER_HOST"
                invoke-virtual { v1, v0 }, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :load
                new-instance v0, $WEB_RESOURCE_RESPONSE
                const/4 v1, 0x0
                invoke-direct { v0, v1, v1, v1 }, $WEB_RESOURCE_RESPONSE-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/io/InputStream;)V
                return-object v0
                :load
                const/4 v0, 0x0
                return-object v0
            """,
        )
    }
}
