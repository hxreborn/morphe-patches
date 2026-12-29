/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.duolingo.misc.feed

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.duolingo.misc.settings.DUOLINGO_EXTENSION_PACKAGE
import app.morphe.patches.duolingo.misc.settings.markPatchApplied
import app.morphe.patches.duolingo.misc.settings.patchesSettingsPatch
import app.morphe.patches.duolingo.shared.integrity.disableLoginIntegrityPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.replaceStub
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val FEED_ITEM_CLASS = "Lcom/duolingo/data/feed/FeedItem;"
private const val FEED_FILTER_CLASS = "${DUOLINGO_EXTENSION_PACKAGE}feed/FeedFilter;"
private const val HOST_FEED_CLASS = "${DUOLINGO_EXTENSION_PACKAGE}feed/HostFeed;"

@Suppress("unused")
val hideSuggestedFeedPostsPatch: Patch = patch(
    name = "Hide suggested feed posts",
    description = "Hides posts by people you don't follow and friend suggestions. " +
        "Keeps your own posts, Duolingo news and friend quests. Turn it on in the patches menu.",
) {
    compatibleWith(AppCompatibilities.DUOLINGO)

    dependsOn(disableLoginIntegrityPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("hideSuggestedFeedPosts", hideSuggestedFeedPostsPatch)

        connectFeedFilter()

        listOf(feedScreenDataFingerprint, feedBadgeDataFingerprint).forEach { data ->
            data.replaceStoredValue { register ->
                """
                    invoke-static { v$register }, $FEED_FILTER_CLASS->withoutSuggestedPosts(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v$register
                    check-cast v$register, $FEED_ITEMS_CLASS
                """
            }
        }
        friendSuggestionsDataFingerprint.replaceStoredValue { register ->
            """
                invoke-static { v$register }, $FEED_FILTER_CLASS->hasFriendSuggestions(Z)Z
                move-result v$register
            """
        }
    }
}

private fun Fingerprint.replaceStoredValue(replacement: (Int) -> String) {
    val store = instructionMatches.single()
    method.addInstructions(store.index, replacement(store.getInstruction<TwoRegisterInstruction>().registerA))
}

private fun connectFeedFilter() {
    val mapItems = classDefBy(FEED_ITEMS_CLASS).methods.single {
        it.returnType == FEED_ITEMS_CLASS && it.parameterTypes.size == 1
    }
    val isSuggested = classDefBy(FEED_ITEM_CLASS).methods.single {
        it.returnType == "Ljava/lang/Boolean;" && it.parameterTypes.isEmpty()
    }

    mutableClassDefBy(FEED_FILTER_CLASS).interfaces.add(mapItems.parameterTypes.single().toString())
    mutableClassDefBy(HOST_FEED_CLASS).apply {
        replaceStub(
            "mapItems",
            2,
            """
                check-cast p0, $FEED_ITEMS_CLASS
                invoke-virtual { p0, p1 }, ${descriptor(mapItems)}
                move-result-object p0
                return-object p0
            """,
        )
        replaceStub(
            "isSuggested",
            1,
            """
                check-cast p0, $FEED_ITEM_CLASS
                invoke-virtual { p0 }, ${descriptor(isSuggested)}
                move-result-object p0
                return-object p0
            """,
        )
    }
}
