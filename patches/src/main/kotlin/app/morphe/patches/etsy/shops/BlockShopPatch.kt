/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.etsy.shops

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.etsyBlockShopExtensionPatch
import app.morphe.patches.shared.misc.proton.literalWrittenTo
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch
import app.morphe.patches.shared.misc.smali.addPublicField
import app.morphe.patches.shared.misc.smali.addStaticMethod
import app.morphe.patches.shared.misc.smali.argumentRegisters
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.replaceStub
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val SHOP_BLOCKING_CLASS = "Lapp/hxreborn/extension/etsy/shops/ShopBlocking;"
private const val BLOCK_SHOP_ROW_CLASS = "Lapp/hxreborn/extension/etsy/shops/BlockShopRow;"
private const val BLOCK_SHOP_ROW_GROUP = 0x68780001

private fun hideListingsOfBlockedShops() {
    val shopId = ListingTileFingerprint.instructionMatches.last().fieldReference
    mutableClassDefBy(SHOP_BLOCKING_CLASS).replaceStub(
        "listingShopId",
        3,
        """
            instance-of v0, p0, ${shopId.definingClass}
            if-eqz v0, :not_a_listing
            check-cast p0, ${shopId.definingClass}
            iget-wide v0, p0, ${descriptor(shopId)}
            return-wide v0
            :not_a_listing
            const-wide/16 v0, 0x0
            return-wide v0
        """,
    )

    val (listings) = ListingGridFingerprint.instructionMatches
    val register = listings.getInstruction<TwoRegisterInstruction>().registerA
    ListingGridFingerprint.method.addInstructions(
        listings.index + 1,
        """
            invoke-static { v$register }, $SHOP_BLOCKING_CLASS->removeBlockedListings(Ljava/util/ArrayList;)Ljava/util/ArrayList;
            move-result-object v$register
        """,
    )
}

private fun keepShopIdInTopBar(): String {
    val topBar = ListingTopBarFingerprint
    val (getShop, getListing, _, createReport) = topBar.instructionMatches
    val report = createReport.getInstruction<FiveRegisterInstruction>()
    val reportType = createReport.methodReference.definingClass
    val reportClass = mutableClassDefBy(reportType)
    val shopId = reportClass.addPublicField("hxShopId", "J")
    val keepShopId = reportClass.addStaticMethod(
        "hxKeepShopId",
        listOf(reportType, LISTING_FETCH_CLASS),
        "V",
        4,
        """
            invoke-virtual { p1 }, ${descriptor(getShop.methodReference)}
            move-result-object v0
            if-eqz v0, :no_shop
            invoke-virtual { v0 }, ${descriptor(ShopIdFingerprint.method)}
            move-result-object v0
            if-eqz v0, :no_shop
            invoke-virtual { v0 }, Ljava/lang/Long;->longValue()J
            move-result-wide v0
            iput-wide v0, p0, $shopId
            :no_shop
            return-void
        """,
    )
    val listingFetchRegister = getListing.getInstruction<FiveRegisterInstruction>().registerC
    topBar.method.addInstruction(
        createReport.index + 1,
        "invoke-static { v${report.registerC}, v$listingFetchRegister }, $keepShopId",
    )
    return shopId
}

private fun addBlockShopRow(shopId: String) {
    val menu = ListingMenuFingerprint
    val (readReport, _, startGroup, reportTitle, createClick) = menu.instructionMatches
    val (debounce, _, createIcon, addRow, endGroup) = menu.instructionMatches.takeLast(5)
    fillRowStubs(readReport.fieldReference, shopId, createIcon.methodReference)

    val slots = addRow.instruction.argumentRegisters()
    val (title, click) = slots
    val (icon, composer, changed, defaults) = slots.takeLast(4)
    val defaultedSlots = slots.drop(2).dropLast(4)
    val hostComposer = startGroup.getInstruction<FiveRegisterInstruction>().registerC
    val hostClick = createClick.getInstruction<FiveRegisterInstruction>()
    val closeMenu = hostClick.registerD
    val topBar = hostClick.registerF
    val defaultsMask = menu.method.literalWrittenTo(defaults, addRow.index)
    val rowMethod = addRow.methodReference
    menu.method.addInstructions(
        reportTitle.index,
        """
            move-object/from16 v$title, v$hostComposer
            const v$click, $BLOCK_SHOP_ROW_GROUP
            invoke-interface/range { v$title .. v$click }, ${descriptor(startGroup.methodReference)}
            invoke-static { v$topBar, v$closeMenu }, $BLOCK_SHOP_ROW_CLASS->create(Ljava/lang/Object;$FUNCTION0_CLASS)$BLOCK_SHOP_ROW_CLASS
            move-result-object v$click
            if-eqz v$click, :no_shop
            invoke-virtual/range { v$click .. v$click }, $BLOCK_SHOP_ROW_CLASS->label()Ljava/lang/String;
            move-result-object v$title
            invoke-virtual/range { v$click .. v$click }, $BLOCK_SHOP_ROW_CLASS->icon()Ljava/lang/Object;
            move-result-object v$icon
            check-cast v$icon, ${rowMethod.parameterTypes[icon - title]}
            invoke-static/range { v$click .. v$click }, ${descriptor(debounce.methodReference)}
            move-result-object v$click
            ${defaultedSlots.joinToString("\n") { "const/16 v$it, 0x0" }}
            move-object/from16 v$composer, v$hostComposer
            const/16 v$changed, 0x0
            const v$defaults, $defaultsMask
            invoke-static/range { v$title .. v$defaults }, ${descriptor(rowMethod)}
            :no_shop
            invoke-interface/range { v$hostComposer .. v$hostComposer }, ${descriptor(endGroup.methodReference)}
        """,
    )
}

private fun fillRowStubs(report: FieldReference, shopId: String, createIcon: MethodReference) =
    mutableClassDefBy(BLOCK_SHOP_ROW_CLASS).run {
        replaceStub(
            "topBarShopId",
            3,
            """
                check-cast p0, ${report.definingClass}
                iget-object p0, p0, ${descriptor(report)}
                iget-wide v0, p0, $shopId
                return-wide v0
            """,
        )
        replaceStub(
            "iconNamed",
            3,
            """
                sget-object v0, $COLLAGE_ICONS_CLASS->INSTANCE:$COLLAGE_ICONS_CLASS
                invoke-virtual { v0, p0 }, ${descriptor(IconByNameFingerprint.method)}
                move-result-object v0
                new-instance v1, ${createIcon.definingClass}
                invoke-direct { v1, v0 }, ${descriptor(createIcon)}
                return-object v1
            """,
        )
    }

@Suppress("unused")
val blockShopPatch = patch(
    name = "Block shop",
    description = "Adds Block shop to a listing's menu and hides that shop's listings in search and " +
        "image search results. The same menu unblocks the shop.",
    default = false,
) {
    dependsOn(etsyBlockShopExtensionPatch, spoofCertificateHeaderPatch)
    compatibleWith(AppCompatibilities.ETSY)
    execute {
        ApplicationOnCreateFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $SHOP_BLOCKING_CLASS->attach(Landroid/app/Application;)V",
        )
        hideListingsOfBlockedShops()
        addBlockShopRow(keepShopIdInTopBar())
    }
}
