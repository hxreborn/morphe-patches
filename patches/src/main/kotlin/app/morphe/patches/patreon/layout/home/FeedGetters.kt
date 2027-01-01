/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.patreon.layout.home

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.replaceStub
import com.android.tools.smali.dexlib2.AccessFlags

private const val SCHEMA_PACKAGE = "Lcom/patreon/android/data/api/network/requestobject"
private const val BASE_FEED_ITEM = "$SCHEMA_PACKAGE/BaseFeedItemSchema;"
private const val LAUNCHER_FEED_ITEM = "$SCHEMA_PACKAGE/LauncherFeedItemSchema;"
private const val FEEDS_V2_FEED_ITEM = "$SCHEMA_PACKAGE/FeedsV2LauncherFeedItemSchema;"
private const val BASE_FEED_SECTION = "$SCHEMA_PACKAGE/BaseFeedSectionSchema;"
private const val FEEDS_V2_FEED_SECTION = "$SCHEMA_PACKAGE/FeedsV2LauncherFeedSectionSchema;"
private const val LAUNCHER_CARD_POST = "$SCHEMA_PACKAGE/LauncherCardPostSchema;"
private const val FEEDS_V2_CARD_POST = "$SCHEMA_PACKAGE/FeedsV2LauncherCardPostSchema;"
private const val QUICK_POST_CARD = "$SCHEMA_PACKAGE/FeedCardQuickPostLevel2Schema;"
private const val POST_ID = "Lcom/patreon/android/database/model/ids/PostId;"
private const val CAMPAIGN_ID = "Lcom/patreon/android/database/model/ids/CampaignId;"
private const val EMPTY_SCHEMA = "Lcom/patreon/android/network/intf/schema/EmptySchema;"

private class FeedGetter(val definingClass: String, val name: String, val fieldType: String? = null)

private fun getterReturning(definingClass: String, returnType: String): FeedGetter {
    val classDef = mutableClassDefBy(definingClass)
    val getter = classDef.methods.firstOrNull {
        it.returnType == returnType && it.parameterTypes.isEmpty() && !AccessFlags.STATIC.isSet(it.accessFlags)
    }
    if (getter != null) return FeedGetter(definingClass, getter.name)
    val field = classDef.fields.single { it.type == returnType && !AccessFlags.STATIC.isSet(it.accessFlags) }
    return FeedGetter(definingClass, field.name, field.type)
}

private fun replaceGetterStub(extensionClass: String, stub: String, vararg getters: FeedGetter) {
    val branches = getters.mapIndexed { index, getter ->
        val read = if (getter.fieldType == null) {
            val method = Fingerprint(definingClass = getter.definingClass, name = getter.name, parameters = emptyList())
                .originalMethod
            "invoke-virtual { p0 }, ${descriptor(method)}\nmove-result-object v0"
        } else {
            "iget-object v0, p0, ${getter.definingClass}->${getter.name}:${getter.fieldType}"
        }
        """
            instance-of v0, p0, ${getter.definingClass}
            if-eqz v0, :other$index
            check-cast p0, ${getter.definingClass}
            $read
            return-object v0
            :other$index
        """.trimIndent()
    }
    mutableClassDefBy(extensionClass).replaceStub(
        stub,
        2,
        branches.joinToString("\n") + "\nconst/4 v0, 0x0\nreturn-object v0",
    )
}

internal fun replaceHomeFeedStubs(extensionClass: String) {
    replaceGetterStub(
        extensionClass,
        "postCardOf",
        FeedGetter(BASE_FEED_ITEM, "getPostCard"),
        FeedGetter(FEEDS_V2_FEED_ITEM, "getPostCard"),
    )
    replaceGetterStub(
        extensionClass,
        "postOf",
        FeedGetter(LAUNCHER_CARD_POST, "getPost"),
        FeedGetter(FEEDS_V2_CARD_POST, "getPost"),
        FeedGetter(QUICK_POST_CARD, "getPost"),
    )
    val networkSchema = checkNotNull(classDefBy(EMPTY_SCHEMA).superclass)
    replaceGetterStub(extensionClass, "stringIdOf", FeedGetter(networkSchema, "getStringId"))
    replaceGetterStub(
        extensionClass,
        "recsplanationDataOf",
        FeedGetter(BASE_FEED_ITEM, "getRecsplanationData"),
        FeedGetter(FEEDS_V2_FEED_ITEM, "getRecsplanationData"),
    )
    replaceGetterStub(
        extensionClass,
        "recommendedCreatorCardOf",
        FeedGetter(LAUNCHER_FEED_ITEM, "getRecommendedCreatorCard"),
    )
    replaceGetterStub(
        extensionClass,
        "sectionTypeIdOf",
        FeedGetter(BASE_FEED_SECTION, "getRawSectionTypeId"),
        FeedGetter(FEEDS_V2_FEED_SECTION, "getRawSectionTypeId"),
    )
    replaceGetterStub(
        extensionClass,
        "feedSurfaceOf",
        FeedGetter(BASE_FEED_SECTION, "getRawFeedSurface"),
        FeedGetter(FEEDS_V2_FEED_SECTION, "getRawFeedSurface"),
    )
    replaceGetterStub(
        extensionClass,
        "idValueOf",
        FeedGetter(POST_ID, "getValue"),
        FeedGetter(CAMPAIGN_ID, "getValue"),
    )
    replaceQuickPostCardStub(extensionClass)
    replaceRowCampaignStubs(extensionClass)
}

private fun replaceRowCampaignStubs(extensionClass: String) {
    val quickPostCardState = QuickPostCardStateToStringFingerprint.originalClassDef.type
    val launcherFeedPostState = LauncherFeedPostStateToStringFingerprint.originalClassDef.type
    val feedPostState = FeedPostStateToStringFingerprint.originalClassDef.type
    val campaignPostOwner = CampaignPostOwnerToStringFingerprint.originalClassDef
    replaceDataStub(extensionClass)
    replaceGetterStub(
        extensionClass,
        "feedPostStateOf",
        getterReturning(quickPostCardState, feedPostState),
        getterReturning(launcherFeedPostState, feedPostState),
    )
    replaceGetterStub(
        extensionClass,
        "postOwnerOf",
        getterReturning(feedPostState, campaignPostOwner.interfaces.single()),
    )
    replaceGetterStub(extensionClass, "campaignIdOf", getterReturning(campaignPostOwner.type, CAMPAIGN_ID))
}

private fun replaceDataStub(extensionClass: String) {
    val success = DataResultSuccessToStringFingerprint.originalClassDef
    val getter = success.methods.firstOrNull { it.name == "getData" && it.parameterTypes.isEmpty() }
    val read = if (getter != null) {
        "invoke-virtual { p0 }, ${descriptor(getter)}\nmove-result-object v0"
    } else {
        "iget-object v0, p0, ${descriptor(success.fields.single { !AccessFlags.STATIC.isSet(it.accessFlags) })}"
    }
    mutableClassDefBy(extensionClass).replaceStub(
        "dataOf",
        2,
        """
            instance-of v0, p0, ${success.type}
            if-eqz v0, :other
            check-cast p0, ${success.type}
            $read
            return-object v0
            :other
            const/4 v0, 0x0
            return-object v0
        """.trimIndent(),
    )
}

internal fun replaceQuickPostCardStub(extensionClass: String) =
    replaceGetterStub(extensionClass, "quickPostCardOf", FeedGetter(LAUNCHER_FEED_ITEM, "getQuickPostCard"))
