/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.simkl.links

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.requireStandardInstall
import app.morphe.util.adoptChild
import app.morphe.util.findElementByAttributeValueOrThrow
import org.w3c.dom.Element

private const val MAIN_ACTIVITY = "com.simkl.lists.MainActivity"
private const val VIEW_ACTION = "android.intent.action.VIEW"
private const val DEFAULT_CATEGORY = "android.intent.category.DEFAULT"
private const val BROWSABLE_CATEGORY = "android.intent.category.BROWSABLE"
private val WEB_SCHEMES = listOf("http", "https")
private val IMDB_HOSTS = listOf("imdb.com", "www.imdb.com", "m.imdb.com")
private val TMDB_HOSTS = listOf("themoviedb.org", "www.themoviedb.org")

private fun Element.declareWebLinks(hosts: List<String>, vararg pathPrefixes: String) {
    adoptChild("intent-filter") {
        adoptChild("action") { setAttribute("android:name", VIEW_ACTION) }
        adoptChild("category") { setAttribute("android:name", DEFAULT_CATEGORY) }
        adoptChild("category") { setAttribute("android:name", BROWSABLE_CATEGORY) }
        WEB_SCHEMES.forEach { scheme -> adoptChild("data") { setAttribute("android:scheme", scheme) } }
        hosts.forEach { host -> adoptChild("data") { setAttribute("android:host", host) } }
        pathPrefixes.forEach { prefix -> adoptChild("data") { setAttribute("android:pathPrefix", prefix) } }
    }
}

@Suppress("unused")
val openImdbAndTmdbLinksPatch = patch(
    name = "Open IMDb and TMDB links",
    description = "Offers Simkl for IMDb and TMDB movie and show links and opens the title's search result.",
) {
    compatibleWith(AppCompatibilities.SIMKL_LISTS)
    availability(requireStandardInstall)

    execute {
        document("AndroidManifest.xml").use {
            val activity = it.getElementsByTagName("activity")
                .findElementByAttributeValueOrThrow("android:name", MAIN_ACTIVITY)
            activity.declareWebLinks(IMDB_HOSTS, "/title/")
            activity.declareWebLinks(TMDB_HOSTS, "/movie", "/tv")
        }
        IntentJsonFingerprint.method.addInstructionsWithLabels(
            0,
            """
                invoke-virtual { p1 }, Landroid/content/Intent;->getDataString()Ljava/lang/String;
                move-result-object v0
                if-eqz v0, :keep
                const-string v1, "http"
                invoke-virtual { v0, v1 }, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
                move-result v1
                if-eqz v1, :keep
                new-instance p1, Landroid/content/Intent;
                const-string v1, "android.intent.action.SEND"
                invoke-direct { p1, v1 }, Landroid/content/Intent;-><init>(Ljava/lang/String;)V
                const-string v1, "text/plain"
                invoke-virtual { p1, v1 }, Landroid/content/Intent;->setType(Ljava/lang/String;)Landroid/content/Intent;
                const-string v1, "android.intent.extra.TEXT"
                invoke-virtual { p1, v1, v0 }, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;
                :keep
                nop
            """,
        )
    }
}
