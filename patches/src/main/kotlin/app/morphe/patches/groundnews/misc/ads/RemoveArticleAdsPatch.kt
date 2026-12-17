/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.groundnews.misc.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patches.shared.compat.AppCompatibilities

private lateinit var adHosts: String

private val articleAdHostsPatch = patch {
    execute {
        adHosts = resourceFile("assets/hosts").readLines().map(String::trim).filter(String::isNotEmpty)
            .onEach { require(it.all { character -> character.isLetterOrDigit() || character in ".-" }) }
            .distinct().joinToString("\\n")
        require(adHosts.isNotEmpty()) { "Article ad host list is empty" }
    }
}

@Suppress("unused")
val removeArticleAdsPatch = patch(
    name = "Remove article ads",
    description = "Blocks advertising hosts in the in-app article browser.",
) {
    compatibleWith(AppCompatibilities.GROUND_NEWS)
    dependsOn(articleAdHostsPatch)

    execute {
        val initializer = AdBlockerInitializerFingerprint.match()
        val hosts = initializer.classDef.fields.single { it.type == "Ljava/util/Set;" }
        initializer.method.apply {
            val insertionIndex = implementation!!.instructions.lastIndex
            addInstructions(
                insertionIndex,
                """
                    const-string t0, "$adHosts"
                    const-string t1, "\n"
                    invoke-virtual {t0, t1}, Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;
                    move-result-object t0
                    invoke-static {t0}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;
                    move-result-object t0
                    sget-object t1, $hosts
                    invoke-interface {t1, t0}, Ljava/util/Set;->addAll(Ljava/util/Collection;)Z
                """,
            )
        }
    }
}
