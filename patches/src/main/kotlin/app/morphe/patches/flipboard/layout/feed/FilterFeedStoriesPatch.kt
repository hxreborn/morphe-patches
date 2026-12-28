/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.flipboard.layout.feed

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.returnEarly
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.flipboard.ads.FEED_ITEM
import app.morphe.patches.flipboard.ads.ITEM_LIST
import app.morphe.patches.flipboard.ads.SERVER_ITEM
import app.morphe.patches.flipboard.ads.nestedFeedItemFingerprint
import app.morphe.patches.flipboard.ads.skipEmptyRoundupHeaderPatch
import app.morphe.patches.shared.misc.extension.flipboardHideStoriesExtensionPatch
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.replaceStub
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val STORY_FILTER = "Lapp/hxreborn/extension/flipboard/feed/StoryFilter;"
private const val ATOMIC_BOOLEAN = "Ljava/util/concurrent/atomic/AtomicBoolean;"

internal val filterFeedStoriesPatch = patch {
    dependsOn(flipboardHideStoriesExtensionPatch, skipEmptyRoundupHeaderPatch)

    execute {
        val storeStories = StoreSectionStoriesFingerprint.match()
        val storeField = storeStories.instructionMatches.first()
        val section = storeStories.classDef.type
        val checkMuted = CheckMutedStoryFingerprint.match()
        val listPage = finishListPageFingerprint(section).match()

        fillStoryStubs()
        fillSectionStubs(
            section,
            storeField.fieldReference,
            descriptor(checkMutedInSectionFingerprint(section, checkMuted.originalMethod).originalMethod),
        )

        checkMuted.method.addInstructionsWithLabels(
            0,
            """
                if-eqz p2, :stock
                invoke-static { p1 }, $STORY_FILTER->isHidden(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :stock
                return v0
            """,
            ExternalLabel("stock", checkMuted.method.getInstruction(0)),
        )

        val store = storeField.getInstruction<TwoRegisterInstruction>()
        storeStories.method.addInstructionsAtControlFlowLabel(
            storeField.index,
            "invoke-static { v${store.registerB}, v${store.registerA} }, " +
                "$STORY_FILTER->showFullyHiddenPage(Ljava/lang/Object;$ITEM_LIST)V",
        )

        val (stopRefreshing, _, _, readStories) = listPage.instructionMatches
        val listSection = readStories.getInstruction<TwoRegisterInstruction>().registerB
        listPage.method.addInstructions(
            stopRefreshing.index + 1,
            "invoke-static { v$listSection }, $STORY_FILTER->loadPastHiddenStories(Ljava/lang/Object;)V",
        )

        val relatedStories = nestedFeedItemFingerprint("getSimilarItems", "similarItems").match()
        val (_, returnStories) = relatedStories.instructionMatches
        val stories = returnStories.getInstruction<OneRegisterInstruction>().registerA
        relatedStories.method.addInstructions(
            returnStories.index,
            """
                invoke-static { v$stories }, $STORY_FILTER->withoutFilteredStories($ITEM_LIST)$ITEM_LIST
                move-result-object v$stories
            """,
        )
    }
}

internal fun hideStories(stub: String) =
    mutableClassDefBy(STORY_FILTER).methods.single { it.name == stub }.returnEarly(true)

private fun fillStoryStubs() = with(mutableClassDefBy(STORY_FILTER)) {
    listOf(
        Triple("isPaywalled", SERVER_ITEM, "getPaywall()Z"),
        Triple("isVideo", FEED_ITEM, "isVideo()Z"),
        Triple("isSectionCover", FEED_ITEM, "isSectionCover()Z"),
    ).forEach { (stub, owner, getter) ->
        replaceStub(
            stub,
            2,
            """
                instance-of v0, p0, $owner
                if-eqz v0, :unmarked
                check-cast p0, $owner
                invoke-virtual { p0 }, $owner->$getter
                move-result v0
                :unmarked
                return v0
            """,
        )
    }
    listOf(
        "storyId" to "getId()Ljava/lang/String;",
        "groupedStories" to "getItems()$ITEM_LIST",
        "referredStory" to "getRefersTo()$FEED_ITEM",
    ).forEach { (stub, getter) ->
        replaceStub(
            stub,
            1,
            """
                check-cast p0, $SERVER_ITEM
                invoke-virtual { p0 }, $SERVER_ITEM->$getter
                move-result-object p0
                return-object p0
            """,
        )
    }
}

private fun fillSectionStubs(section: String, stories: FieldReference, checkMuted: String) {
    val fetching = classDefBy(section).instanceFields.single { it.type == ATOMIC_BOOLEAN }
    val publish = publishStoryFingerprint(section).match()
    val (events, _, createEvent, subject, emit) = publish.instructionMatches
    val loadMore = loadMoreStoriesFingerprint(section).originalMethod

    with(mutableClassDefBy(STORY_FILTER)) {
        replaceStub(
            "loadedStories",
            1,
            """
                check-cast p0, $section
                iget-object p0, p0, $stories
                return-object p0
            """,
        )
        replaceStub(
            "isMuted",
            2,
            """
                check-cast p0, $section
                check-cast p1, $FEED_ITEM
                invoke-virtual { p0, p1 }, $checkMuted
                move-result p0
                return p0
            """,
        )
        replaceStub(
            "isFetching",
            1,
            """
                check-cast p0, $section
                iget-object p0, p0, ${descriptor(fetching)}
                invoke-virtual { p0 }, $ATOMIC_BOOLEAN->get()Z
                move-result p0
                return p0
            """,
        )
        replaceStub(
            "publish",
            4,
            """
                check-cast p0, $section
                check-cast p1, $FEED_ITEM
                new-instance v0, ${createEvent.methodReference.definingClass}
                const/4 v1, 0x1
                invoke-direct { v0, p1, v1 }, ${createEvent.methodReference}
                iget-object p0, p0, ${events.fieldReference}
                iget-object p0, p0, ${subject.fieldReference}
                invoke-virtual { p0, v0 }, ${emit.methodReference}
                return-void
            """,
        )
        replaceStub(
            "loadMore",
            2,
            """
                check-cast p0, $section
                const/4 v0, 0x1
                invoke-static { p0, v0 }, ${descriptor(loadMore)}
                return-void
            """,
        )
    }
}
