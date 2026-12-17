/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.pepper.filter

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patches.all.misc.resources.addAppResources
import app.morphe.patches.all.misc.resources.addResourcesPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.extendWithLicensed
import app.morphe.patches.shared.misc.pepper.initializeAtLaunch
import app.morphe.patches.shared.misc.pepper.settings.PATCHES_SETTINGS
import app.morphe.patches.shared.misc.pepper.settings.markPatchApplied
import app.morphe.patches.shared.misc.pepper.settings.patchesSettingsPatch
import app.morphe.patches.shared.misc.smali.addStaticMethod
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import app.morphe.patches.shared.misc.smali.replaceStub
import app.morphe.util.ResourceGroup
import app.morphe.util.copyResources
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val DEAL_FILTER = "Lapp/hxreborn/extension/pepper/filter/DealFilter;"
private const val FILTER_DEALS_PAGE = "Lapp/hxreborn/extension/pepper/filter/FilterDealsPage;"
private const val MENU_BASE_CLASS = "Lapp/hxreborn/extension/shared/patchesmenu/PatchesSettingsDialogBase;"
private const val LIST = "Ljava/util/List;"
private const val ADAPTER = "Landroidx/recyclerview/widget/RecyclerView\$Adapter;"
private const val STRING = "Ljava/lang/String;"
private const val MERCHANT = "$API_PACKAGE/MerchantApiRepresentation;"
private const val USER = "$API_PACKAGE/UserLightApiRepresentation;"
private const val GROUP = "$API_PACKAGE/GroupApiRepresentation;"
private const val THREAD_TYPE = "$API_PACKAGE/ThreadTypeApiRepresentation;"

private val ROW_ICONS = listOf(
    "tune",
    "search",
    "storefront",
    "person",
    "category",
    "sell",
    "thermostat",
    "event_busy",
    "public",
)

private val filterDealsExtensionPatch = patch {
    extendWithLicensed("extensions/hxreborn/pepper-filter-deals.mpe")
}

@Suppress("unused")
val filterDealsPatch: Patch = patch(
    name = "Filter deals",
    description = "Hides deals by keyword, store, member, category, price, temperature, expiry or in-store " +
        "availability, using rules you set in the patches menu.",
) {
    compatibleWith(*AppCompatibilities.PEPPER_APPS)
    dependsOn(patchesSettingsPatch, filterDealsExtensionPatch, addResourcesPatch)

    execute {
        addAppResources("pepper")
        initializeAtLaunch(DEAL_FILTER)

        val validator = ThreadListValidatorFingerprint.method
        val classifyThreads = mutableClassDefBy(validator.definingClass).addClassifyThreadsMethod()
        validator.addInstructions(
            0,
            """
                invoke-static { }, $DEAL_FILTER->isActive()Z
                move-result v0
                if-eqz v0, :inactive
                invoke-static { p0 }, $classifyThreads
                if-eqz p1, :saved
                invoke-virtual { p1 }, $THREAD_ADDITIONAL_DATA->getPinnedThreads()$LIST
                move-result-object v0
                invoke-static { v0 }, $classifyThreads
                :saved
                invoke-static { }, $DEAL_FILTER->saveHiddenThreads()V
                :inactive
            """,
        )
        hideThreadRows()
        mutableClassDefBy(DEAL_FILTER).replaceResourceIdStubs(
            ResourceType.LAYOUT,
            mapOf("rowSizeTagKey" to "item_deal_thread_card"),
        )

        mutableClassDefBy(PATCHES_SETTINGS).replaceStub(
            "addFilterDealsRow",
            3,
            """
                invoke-static { p0, p1, p2 }, $FILTER_DEALS_PAGE->addRow(Landroid/widget/LinearLayout;${MENU_BASE_CLASS}Ljava/lang/Runnable;)V
                return-void
            """,
        )
        copyResources("pepper", ResourceGroup("drawable", *ROW_ICONS.map { "hx_pepper_ic_$it.xml" }.toTypedArray()))
        markPatchApplied("filterDeals", filterDealsPatch)
    }
}

private fun hideThreadRows() {
    val threadModelConstructor = ThreadModelConstructorFingerprint
    val threadModel = threadModelConstructor.classDef.type
    val threadId = threadModelConstructor.instructionMatches.first().instruction.getReference<FieldReference>()!!
    val rowModelGetter = ThreadRowModelGetterFingerprint(threadModel).method
    val rowClass = rowModelGetter.definingClass
    val rowInterface = mutableClassDefBy(rowClass).interfaces.single()
    val bind = ListAdapterBindFingerprint(rowInterface)
    val listReady = bind.instructionMatches[0].instruction.getReference<FieldReference>()!!
    val rowGetter = bind.instructionMatches[1].instruction.getReference<MethodReference>()!!
    bind.method.addInstructions(
        0,
        """
            invoke-virtual { p0, p2 }, ${descriptor(rowGetter)}
            move-result-object v0
            const-wide/16 v1, 0x0
            instance-of v3, v0, $rowClass
            if-eqz v3, :show
            check-cast v0, $rowClass
            invoke-virtual { v0 }, ${descriptor(rowModelGetter)}
            move-result-object v0
            iget-wide v1, v0, ${descriptor(threadId)}
            :show
            iget-object v0, p1, $VIEW_HOLDER->itemView:Landroid/view/View;
            invoke-static { v0, v1, v2 }, $DEAL_FILTER->showThreadRow(Landroid/view/View;J)V
            iget-boolean v1, p0, ${descriptor(listReady)}
            if-nez v1, :bound
            invoke-virtual { p0 }, $ADAPTER->getItemCount()I
            move-result v1
            add-int/lit8 v1, v1, -0x1
            if-ne p2, v1, :bound
            invoke-static { v0, p0, p2 }, $DEAL_FILTER->rebindLastRowWhenReady(Landroid/view/View;Ljava/lang/Object;I)V
            :bound
        """,
    )
    mutableClassDefBy(DEAL_FILTER).replaceStub(
        "rebindLastRow",
        2,
        """
            check-cast p0, $ADAPTER
            invoke-virtual { p0 }, $ADAPTER->getItemCount()I
            move-result v0
            add-int/lit8 v0, v0, -0x1
            if-ltz v0, :empty
            invoke-virtual { p0, v0 }, $ADAPTER->notifyItemChanged(I)V
            :empty
            return-void
        """,
    )
}

private fun MutableClass.addClassifyThreadsMethod() = addStaticMethod(
    name = "hxClassifyThreads",
    parameters = listOf(LIST),
    returnType = "V",
    registers = 18,
    smali = """
        if-eqz p0, :done
        invoke-interface { p0 }, $LIST->size()I
        move-result v2
        const/4 v1, 0x0
        :next_thread
        if-ge v1, v2, :done
        invoke-interface { p0, v1 }, $LIST->get(I)Ljava/lang/Object;
        move-result-object v3
        check-cast v3, $THREAD
        invoke-virtual { v3 }, $THREAD->getId()J
        move-result-wide v4
        invoke-virtual { v3 }, $THREAD->getTitle()$STRING
        move-result-object v6
        invoke-virtual { v3 }, $THREAD->getMerchant()$MERCHANT
        move-result-object v16
        if-eqz v16, :merchant_display_name
        invoke-virtual { v16 }, $MERCHANT->getName()$STRING
        move-result-object v7
        goto :poster
        :merchant_display_name
        invoke-virtual { v3 }, $THREAD->getMerchantNameDisplay()$STRING
        move-result-object v7
        :poster
        const/4 v8, 0x0
        invoke-virtual { v3 }, $THREAD->getUser()$USER
        move-result-object v16
        if-eqz v16, :category
        invoke-virtual { v16 }, $USER->getUsername()$STRING
        move-result-object v8
        :category
        const/4 v9, 0x0
        invoke-virtual { v3 }, $THREAD->getMainGroup()$GROUP
        move-result-object v16
        if-eqz v16, :values
        invoke-virtual { v16 }, $GROUP->getName()$STRING
        move-result-object v9
        :values
        invoke-virtual { v3 }, $THREAD->getPrice()Ljava/lang/Double;
        move-result-object v10
        invoke-virtual { v3 }, $THREAD->getTemperatureRating()Ljava/lang/Integer;
        move-result-object v11
        invoke-virtual { v3 }, $THREAD->isExpired()Ljava/lang/Boolean;
        move-result-object v12
        invoke-virtual { v3 }, $THREAD->isLocal()Ljava/lang/Boolean;
        move-result-object v13
        const-wide/16 v14, 0x0
        invoke-virtual { v3 }, $THREAD->getType()$THREAD_TYPE
        move-result-object v16
        if-eqz v16, :check
        invoke-virtual { v16 }, $THREAD_TYPE->getId()J
        move-result-wide v14
        :check
        invoke-static/range { v4 .. v15 }, $DEAL_FILTER->classifyThread(J$STRING$STRING$STRING${STRING}Ljava/lang/Double;Ljava/lang/Integer;Ljava/lang/Boolean;Ljava/lang/Boolean;J)V
        add-int/lit8 v1, v1, 0x1
        goto :next_thread
        :done
        return-void
    """,
)
