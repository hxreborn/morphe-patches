/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.simkl.links

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.simklOpenLinksExtensionPatch
import app.morphe.patches.shared.misc.requireStandardInstall
import app.morphe.util.adoptChild
import app.morphe.util.asSequence
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val EXTENSION_CLASS = "Lapp/hxreborn/extension/simkl/links/TitleLinkIntent;"
private const val MAIN_ACTIVITY = "com.simkl.lists.MainActivity"
private const val VIEW_ACTION = "android.intent.action.VIEW"
private const val DEFAULT_CATEGORY = "android.intent.category.DEFAULT"
private const val BROWSABLE_CATEGORY = "android.intent.category.BROWSABLE"
private val WEB_SCHEMES = listOf("http", "https")
private val IMDB_HOSTS = listOf("imdb.com", "www.imdb.com", "m.imdb.com")
private val TMDB_HOSTS = listOf("themoviedb.org", "www.themoviedb.org")
private val IMDB_PATHS = listOf("/title/")
private val TMDB_PATHS = listOf("/movie", "/tv")

private fun Document.mainActivity(): Element = getElementsByTagName("activity")
    .asSequence()
    .filterIsInstance<Element>()
    .firstOrNull { it.getAttribute("android:name") == MAIN_ACTIVITY }
    ?: throw PatchException("$MAIN_ACTIVITY is not declared in AndroidManifest.xml")

private fun Element.declareWebLinks(hosts: List<String>, pathPrefixes: List<String>) {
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
val openImdbAndTmdbLinksPatch: Patch = patch(
    name = "Open IMDb and TMDB links",
    description = "Offers Simkl for IMDb and TMDB movie and show links and opens the title's search result.",
) {
    compatibleWith(AppCompatibilities.SIMKL_LISTS)
    availability(requireStandardInstall)
    dependsOn(simklOpenLinksExtensionPatch)

    execute {
        document("AndroidManifest.xml").use {
            val activity = it.mainActivity()
            activity.declareWebLinks(IMDB_HOSTS, IMDB_PATHS)
            activity.declareWebLinks(TMDB_HOSTS, TMDB_PATHS)
        }
        IntentJsonFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p1 }, $EXTENSION_CLASS->asSharedText(Landroid/content/Intent;)Landroid/content/Intent;
                move-result-object p1
            """,
        )
    }
}
