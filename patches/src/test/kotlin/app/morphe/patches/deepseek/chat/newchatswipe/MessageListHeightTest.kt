/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.chat.newchatswipe

import app.morphe.patcher.patch.patch
import app.morphe.patches.idlefish.body
import app.morphe.patches.idlefish.describe
import app.morphe.patches.idlefish.patchedClasses
import kotlin.test.Test
import kotlin.test.assertContains

private const val WIDTH = 2
private const val WIDTH_AND_HEIGHT = 3

private fun sizeMethod(name: String, direction: Int) = """
    .method public static final $name(Lfixture/Modifier;F)Lfixture/Modifier;
        .registers 4
        new-instance v0, Lfixture/Fill;
        const/4 v1, $direction
        invoke-direct { v0, v1, p1 }, Lfixture/Fill;-><init>(IF)V
        invoke-interface { p0, v0 }, Lfixture/Modifier;->then(Lfixture/Modifier;)Lfixture/Modifier;
        move-result-object p0
        return-object p0
    .end method
"""

private val SIZES = """
    .class public final Lfixture/Sizes;
    .super Ljava/lang/Object;
    ${sizeMethod("fillMaxWidth", WIDTH)}
    ${sizeMethod("fillMaxSize", WIDTH_AND_HEIGHT)}
""".trimIndent()

private val MESSAGE_LIST = """
    .class public final Lfixture/MessageList;
    .super Ljava/lang/Object;
    .method public final content(Lfixture/Modifier;)Lfixture/Modifier;
        .registers 5
        const-string v0, "chat_message_list"
        invoke-static { p1, v0 }, Lfixture/Tags;->tag(Lfixture/Modifier;Ljava/lang/String;)Lfixture/Modifier;
        move-result-object v2
        const/high16 v1, 0x3f800000
        invoke-static { v2, v1 }, Lfixture/Sizes;->fillMaxWidth(Lfixture/Modifier;F)Lfixture/Modifier;
        move-result-object v2
        return-object v2
    .end method
""".trimIndent()

internal class MessageListHeightTest {
    @Test
    fun `message list takes touches below a short chat`() {
        val classes = patchedClasses(patch { execute { fillMessageListHeight() } }, listOf(SIZES, MESSAGE_LIST))

        val content = classes.single { it.type == "Lfixture/MessageList;" }.methods.single { it.name == "content" }

        assertContains(
            content.body().map { it.describe() },
            "invoke-static [2, 1] Lfixture/Sizes;->fillMaxSize(Lfixture/Modifier;F)Lfixture/Modifier;",
        )
    }
}
