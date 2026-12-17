/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.photoeditorpro.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.shared.misc.fillPatchMetadata

internal const val STRING = "Ljava/lang/String;"
internal const val EXTENSION_PACKAGE = "Lapp/hxreborn/extension/photoeditorpro"
internal const val PATCH_GATES_CLASS = "$EXTENSION_PACKAGE/settings/PatchGates;"
internal const val PATCH_PANEL_CLASS = "$EXTENSION_PACKAGE/settings/PatchPanel;"
internal const val PATCH_APPLICATION_CLASS = "$EXTENSION_PACKAGE/settings/PatchApplication;"
internal const val RESULT_CALLBACK_CLASS =
    "Lcom/camerasideas/collagemaker/network/OkHttpUtils\$ResultCallback;"
internal const val REMOVAL_CALLBACK_CLASS =
    "Lcom/camerasideas/collagemaker/model/removal/ImageRemovalGCTask\$1;"
internal const val ENHANCE_CALLBACK_CLASS =
    "Lcom/camerasideas/collagemaker/model/enhancer/ImageEnhanceGCTask\$1;"

internal val AI_TASK_CALLBACK_CLASSES = listOf(
    REMOVAL_CALLBACK_CLASS,
    ENHANCE_CALLBACK_CLASS,
    "Lcom/camerasideas/collagemaker/model/sketch/ImageSketchGCTask\$1;",
    "Lcom/camerasideas/collagemaker/model/segmentation/ImageSegmentationTask\$2;",
    "Lcom/camerasideas/collagemaker/activity/fragment/imagefragment/cutout/" +
        "ImageAiCutoutGCTask\$1;",
)

internal fun MutableClass.methodMatching(role: String, predicate: (MutableMethod) -> Boolean): MutableMethod =
    methods.singleOrNull(predicate)
        ?: throw PatchException("No single $role method in $type")

internal fun taskClass(callbackClass: String): MutableClass {
    val packagePrefix = callbackClass.substringBeforeLast('/') + "/"
    val owner = classDefByOrNull(callbackClass)?.fields?.singleOrNull {
        it.type != callbackClass && it.type.startsWith(packagePrefix)
    } ?: throw PatchException("No task class owning $callbackClass")

    return mutableClassDefBy(owner.type)
}

internal fun MutableMethod.returnTrueWhileEnabled(gateMethod: String) {
    addInstructions(
        0,
        """
            invoke-static { }, $PATCH_GATES_CLASS->$gateMethod()Z
            move-result t0
            if-eqz t0, :stock
            const/4 t0, 0x1
            return t0
            :stock
            nop
        """,
    )
}

internal fun markPatchInstalled(settingKey: String) {
    mutableClassDefBy(PATCH_PANEL_CLASS)
        .methods.single { it.name == "<clinit>" }
        .apply {
            val end = implementation!!.instructions.count() - 1
            addInstructions(
                end,
                """
                    const-string t0, "$settingKey"
                    invoke-static { t0 }, $PATCH_PANEL_CLASS->markInstalled(Ljava/lang/String;)V
                """,
            )
        }
}

internal fun markPatchMetadata(
    methodName: String,
    patch: Patch,
    withDescription: Boolean = true,
) = fillPatchMetadata(PATCH_PANEL_CLASS, methodName, patch, withDescription)
