/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.aliexpress.search

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.addPatchInterface
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.aliexpress.ads.ProductArrayFingerprint
import app.morphe.patches.aliexpress.misc.settings.markPatchApplied
import app.morphe.patches.aliexpress.misc.theme.TEMPLATE_NODE
import app.morphe.patches.aliexpress.misc.theme.TemplateChildrenFingerprint
import app.morphe.patches.aliexpress.misc.signin.spoofSignaturePatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.aliexpressRemoveBundleDealsExtensionPatch
import app.morphe.patches.shared.misc.smali.descriptor
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val EXTENSION_CLASS_DESCRIPTOR = "Lapp/hxreborn/extension/aliexpress/search/BundleDeals;"

private const val TEMPLATE_NODE_INTERFACE = "Lapp/hxreborn/extension/aliexpress/search/TemplateNode;"

@Suppress("unused")
val removeBundleDealsPatch: Patch = patch(
    name = "Remove bundle deals",
    description = "Removes Bundle deals listings from search results and product feeds, plus the Bundle deals box " +
        "and tile on Home, and the SuperDeals tile, which has its own switch.",
) {
    dependsOn(aliexpressRemoveBundleDealsExtensionPatch)
    compatibleWith(AppCompatibilities.ALIEXPRESS)
    dependsOn(spoofSignaturePatch)

    execute {
        markPatchApplied("removeBundleDeals", removeBundleDealsPatch)
        ProductArrayFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p0 .. p1 }, " +
                "$EXTENSION_CLASS_DESCRIPTOR->filterIfEnabled(Ljava/util/Map;Ljava/lang/String;)V",
        )
        HomeFloorListFingerprint.match().let { match ->
            val (positionCall, headerString) = match.instructionMatches
            val position = positionCall.index
            val floorList = match.method
            val component = floorList.getInstruction<FiveRegisterInstruction>(position).registerC
            val freeRegister = floorList.getInstruction<OneRegisterInstruction>(headerString.index).registerA
            val nextFloor = floorList.getInstruction(position - 1)
            if (nextFloor.opcode !in setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32) || freeRegister == component) {
                throw PatchException(
                    "Home floor loop at index $position: expected a goto before it and " +
                        "v$freeRegister distinct from v$component, found ${nextFloor.opcode}",
                )
            }
            floorList.addInstructionsAtControlFlowLabel(
                position,
                """
                    invoke-interface { v$component }, Lcom/taobao/android/ultron/common/model/IDMComponent;->getFields()Lcom/alibaba/fastjson/JSONObject;
                    move-result-object v$freeRegister
                    invoke-static { v$freeRegister }, $EXTENSION_CLASS_DESCRIPTOR->isHiddenHomeFloor(Ljava/util/Map;)Z
                    move-result v$freeRegister
                    if-nez v$freeRegister, :next_floor
                """,
                ExternalLabel("next_floor", nextFloor),
            )
        }
        LinearLayoutMeasureFingerprint.match().let { match ->
            val orientationRead = match.instructionMatches.single()
            val orientation = orientationRead.getInstruction<OneRegisterInstruction>().registerA
            match.method.addInstruction(
                orientationRead.index + 1,
                "invoke-static { p0, v$orientation }, " +
                    "$EXTENSION_CLASS_DESCRIPTOR->hideHomeTileIfEnabled(Ljava/lang/Object;I)V",
            )
        }
        mutableClassDefBy(TEMPLATE_NODE).apply {
            addPatchInterface(TEMPLATE_NODE_INTERFACE, "patch_getChildren", TemplateChildrenFingerprint.originalMethod)
            mapOf(
                "patch_getWeight" to "getWeight",
                "patch_setVisibility" to "setVisibility",
            ).forEach { (interfaceMethod, nodeMethod) ->
                addPatchInterface(TEMPLATE_NODE_INTERFACE, interfaceMethod, methods.single { it.name == nodeMethod })
            }
            val runtimeContext = methods.single { it.name == "getAHERuntimeContext" }
            addPatchInterface(
                TEMPLATE_NODE_INTERFACE,
                "patch_getTemplateData",
                """
                    invoke-virtual { p0 }, ${descriptor(runtimeContext)}
                    move-result-object v0
                    if-eqz v0, :no_context
                    invoke-virtual { v0 }, ${descriptor(TemplateDataFingerprint.originalMethod)}
                    move-result-object v0
                    :no_context
                    return-object v0
                """,
            )
        }
    }
}
