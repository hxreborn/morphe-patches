/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.bereal.misc.download

import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.bereal.misc.settings.BEREAL_EXTENSION_PACKAGE
import app.morphe.patches.bereal.misc.settings.instructionMatch
import app.morphe.patches.bereal.misc.settings.markFeaturePatched
import app.morphe.patches.bereal.misc.settings.settingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val DOWNLOAD_ENABLED = "${BEREAL_EXTENSION_PACKAGE}download/FriendsPostDownload;->enabled()Z"

@Suppress("unused")
val saveFriendsBeRealsPatch: Patch = patch(
    name = "Save friends' BeReals",
    description = "Adds Download to the 3-dot menu of friends' BeReals in the feed and on the RealMoji screen.",
) {
    compatibleWith(AppCompatibilities.BEREAL)
    dependsOn(settingsPatch)

    execute {
        markFeaturePatched("${BEREAL_EXTENSION_PACKAGE}download/FriendsPostDownload;", saveFriendsBeRealsPatch)

        val feedMenu = FeedPostMenuFingerprint.matchOrNull()
        if (feedMenu != null) {
            addDownloadToFeedMenu(feedMenu)
            allowDownloadInReactionsMenu(reactionsPostMenuFingerprint("sharing_service_download").match())
        } else {
            addDownloadToFeedMenuWithSubtitles(FeedPostMenuWithSubtitlesFingerprint.match())
            val reactionsMenu = reactionsPostMenuFingerprint("sharing_service_addToPhotos").match()
            showDownloadTextToOthers(reactionsMenu)
            allowDownloadInReactionsMenu(reactionsMenu)
        }
    }
}

private fun addDownloadToFeedMenu(feedMenu: Match) {
    val method = feedMenu.method
    val resolveText = feedMenu.instructionMatch(Opcode.INVOKE_INTERFACE).getInstruction<ReferenceInstruction>()
        .getReference<MethodReference>()!!
    val downloadType = feedMenu.instructionMatch(Opcode.SGET_OBJECT).getInstruction<ReferenceInstruction>()
        .getReference<FieldReference>()!!
    val friendItems = feedFriendMenuItemsFingerprint(feedMenu.classDef.type).matchOrNull(method)
        ?: throw PatchException("No friend menu items in ${method.definingClass}")
    val friendItemMatch = friendItems.instructionMatch(Opcode.INVOKE_DIRECT_RANGE)
    val friendItem = friendItemMatch.getInstruction<RegisterRangeInstruction>()
    val menuItemInit = friendItemMatch.getInstruction<ReferenceInstruction>().getReference<MethodReference>()!!
    val (_, _, _, _, listResult) = friendItems.instructionMatches
    val listIndex = listResult.index
    val list = listResult.getInstruction<OneRegisterInstruction>().registerA

    val item = friendItem.startRegister
    val postId = item + 1
    val title = item + 2
    val icon = item + 3
    val flag = item + 4
    val type = item + 5
    if (list in item..type) {
        throw PatchException("Feed menu registers v$item..v$type and list v$list do not fit")
    }
    val textProvider = classDefBy(method.definingClass).fields.single { it.type == resolveText.definingClass }
    val initSignature = "${menuItemInit.definingClass}-><init>(${menuItemInit.parameterTypes.joinToString("")})V"

    method.addInstructions(
        listIndex + 1,
        """
            invoke-static { }, $DOWNLOAD_ENABLED
            move-result v$item
            if-eqz v$item, :skip_download
            iget-object v$title, p0, ${method.definingClass}->${textProvider.name}:${textProvider.type}
            const v$icon, ${resourceId(ResourceType.STRING, "sharing_service_download")}
            invoke-interface/range { v$title .. v$icon }, $resolveText
            move-result-object v$title
            const v$icon, ${resourceId(ResourceType.DRAWABLE, "download_cloud_and_arrow")}
            invoke-static/range { v$icon .. v$icon }, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
            move-result-object v$icon
            const/4 v$flag, 0x0
            sget-object v$type, $downloadType
            new-instance v$item, ${menuItemInit.definingClass}
            invoke-direct/range { v$item .. v$type }, $initSignature
            invoke-interface { v$list, v$flag, v$item }, Ljava/util/List;->add(ILjava/lang/Object;)V
        """,
        ExternalLabel("skip_download", method.getInstruction(listIndex + 1)),
    )
}

private fun addDownloadToFeedMenuWithSubtitles(feedMenu: Match) {
    val (itemFactory, itemArray) = feedMenu.instructionMatches.takeLast(2)
    val downloadType = feedMenu.instructionMatch(Opcode.SGET_OBJECT).fieldReference
    val method = feedMenu.method
    val postId = itemFactory.getInstruction<RegisterRangeInstruction>().startRegister
    val title = postId + 1
    val subtitle = postId + 2
    val icon = postId + 3
    val flag = postId + 4
    val item = postId + 5
    val array = itemArray.getInstruction<FiveRegisterInstruction>()
    val items = listOf(array.registerC, array.registerD, array.registerE)
    if (array.registerCount != items.size || items.any { it in postId..item }) {
        throw PatchException("Feed menu items $items do not fit beside v$postId..v$item")
    }
    val (untag, viewProfile, report) = items

    method.replaceInstruction(
        itemArray.index,
        "filled-new-array { v$untag, v$viewProfile, v$item, v$report }, " +
            itemArray.getInstruction<ReferenceInstruction>().getReference<TypeReference>()!!.type,
    )
    method.addInstructions(
        itemArray.index,
        """
            const/4 v$item, 0x0
            invoke-static { }, $DOWNLOAD_ENABLED
            move-result v$title
            if-eqz v$title, :create_array
            invoke-static { }, Lapp/morphe/extension/shared/Utils;->getContext()Landroid/content/Context;
            move-result-object v$title
            const v$subtitle, ${resourceId(ResourceType.STRING, "sharing_service_download")}
            invoke-virtual { v$title, v$subtitle }, Landroid/content/Context;->getString(I)Ljava/lang/String;
            move-result-object v$title
            const/4 v$subtitle, 0x0
            const v$icon, ${resourceId(ResourceType.DRAWABLE, "download_cloud_and_arrow")}
            const/4 v$flag, 0x0
            sget-object v$item, $downloadType
            invoke-static/range { v$postId .. v$item }, ${itemFactory.methodReference}
            move-result-object v$item
        """,
        ExternalLabel("create_array", method.getInstruction(itemArray.index)),
    )
}

private fun showDownloadTextToOthers(reactionsMenu: Match) {
    val method = reactionsMenu.method
    val (ownerCheck, _, text) = reactionsMenu.instructionMatches
    val isOwner = ownerCheck.getInstruction<OneRegisterInstruction>().registerA
    val textId = text.getInstruction<OneRegisterInstruction>().registerA
    method.addInstructions(
        text.index + 1,
        """
            if-nez v$isOwner, :resolve_text
            const v$textId, ${resourceId(ResourceType.STRING, "sharing_service_download")}
        """,
        ExternalLabel("resolve_text", method.getInstruction(text.index + 1)),
    )
}

private fun allowDownloadInReactionsMenu(reactionsMenu: Match) {
    val reactions = reactionsMenu.method
    val ownerCheck = reactionsMenu.instructionMatch(Opcode.IF_EQZ).index
    val ownerBranch = reactions.getInstruction<BuilderOffsetInstruction>(ownerCheck)
    val ownerPassed = reactions.getInstruction(reactionsMenu.instructionMatch(Opcode.IF_NEZ).index)
    val notOwner = ownerBranch.target.location.instruction
    val isOwner = (ownerBranch as OneRegisterInstruction).registerA
    reactions.replaceInstruction(ownerCheck, "invoke-static { }, $DOWNLOAD_ENABLED")
    reactions.addInstructions(
        ownerCheck + 1,
        """
            move-result t0
            if-nez t0, :owner_passed
            if-eqz v$isOwner, :not_owner
        """,
        ExternalLabel("owner_passed", ownerPassed),
        ExternalLabel("not_owner", notOwner!!),
    )
}
