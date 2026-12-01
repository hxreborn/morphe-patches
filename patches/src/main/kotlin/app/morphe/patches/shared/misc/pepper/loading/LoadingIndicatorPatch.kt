/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.shared.misc.pepper.loading

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.Match
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.sharedLoadingIndicatorShapesExtensionPatch
import app.morphe.patches.shared.misc.pepper.settings.markPatchApplied
import app.morphe.patches.shared.misc.pepper.settings.patchesSettingsPatch
import app.morphe.patches.shared.misc.smali.addStaticMethod
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.replaceMethod
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val EXTENSION_PACKAGE = "Lapp/hxreborn/extension/pepper/loading/"
private const val LOADING_DRAWABLE = "${EXTENSION_PACKAGE}ExpressiveLoadingDrawable;"
private const val REFRESH_DRAWABLE = "${EXTENSION_PACKAGE}RefreshLoadingDrawable;"
private const val COMPOSE_INDICATOR = "${EXTENSION_PACKAGE}ComposeLoadingIndicator;"
private const val STOCK_LIST_INDICATOR = "com.google.android.material.progressindicator.CircularProgressIndicator"
private const val LIST_INDICATOR = "app.hxreborn.extension.pepper.loading.ExpressiveProgressBar"
private const val GALLERY_PLACEHOLDER = "app.hxreborn.extension.pepper.loading.LoadingPlaceholderImageView"

private val loadingIndicatorExtensionPatch = patch {
    dependsOn(sharedLoadingIndicatorShapesExtensionPatch)
    extendWith("extensions/hxreborn/pepper-loading-indicator.mpe")
}

@Suppress("unused")
val loadingIndicatorPatch: Patch = patch(
    name = "Material 3 loading indicator",
    description = "Shows morphing Material 3 Expressive shapes while pages and lists load.",
) {
    compatibleWith(*AppCompatibilities.PEPPER_APPS)
    dependsOn(patchesSettingsPatch, loadingIndicatorExtensionPatch)

    execute {
        mutableClassDefBy(LOADING_DRAWABLE).replaceResourceIdStubs(
            ResourceType.COLOR,
            mapOf("indicatorColorId" to "graphic_accent_brand", "containerColorId" to "bg_accent_brand_muted"),
        )

        val ring = EmptyViewLoadingRingFingerprint.match()
        mutableClassDefBy(ring.classDef.type).replaceMethod(
            ring.method.name,
            1,
            """
                invoke-static { p0 }, $LOADING_DRAWABLE->show($IMAGE_VIEW)V
                return-void
            """,
        )

        val refresh = SwipeRefreshIndicatorFingerprint.match()
        val imageAssignment = refresh.instructionMatches.single()
        val imageCall = imageAssignment.instruction as FiveRegisterInstruction
        refresh.method.replaceInstruction(
            imageAssignment.index,
            "invoke-static { v${imageCall.registerC}, v${imageCall.registerD} }, $REFRESH_DRAWABLE->install($IMAGE_VIEW$DRAWABLE)V",
        )

        document("res/layout/item_keyword_alert.xml").use { document ->
            val spinner = document.getElementsByTagName(STOCK_LIST_INDICATOR).let {
                if (it.length != 1) throw PatchException("Expected one spinner in item_keyword_alert.xml")
                it.item(0)
            }
            document.renameNode(spinner, null, LIST_INDICATOR)
        }
        document("res/layout/row_thread_image_list_placeholder.xml").use { document ->
            val placeholder = document.documentElement
            if (placeholder.tagName != "ImageView") throw PatchException("Expected an ImageView gallery placeholder")
            document.renameNode(placeholder, null, GALLERY_PLACEHOLDER)
        }

        replaceComposeSpinners()
        markPatchApplied("material3LoadingIndicator", loadingIndicatorPatch)
    }
}

private fun replaceComposeSpinners() {
    val matches = listOf(composeSpinnerFingerprint(material3 = false).match(), composeSpinnerFingerprint(material3 = true).match())
    val parameters = matches.map { match ->
        match.canvasCall.methodReference.parameterTypes.drop(1).take(2).map(CharSequence::toString)
    }.distinct().singleOrNull() ?: throw PatchException("Expected both spinners to share Composer and Modifier types")
    val (composer, modifier) = parameters
    val androidView = androidViewFingerprint(modifier, composer).originalMethod
    val bridge = mutableClassDefBy(COMPOSE_INDICATOR).addStaticMethod(
        name = "show",
        parameters = parameters,
        returnType = "V",
        registers = 8,
        smali = """
            invoke-static {}, $COMPOSE_INDICATOR->factory()$FUNCTION
            move-result-object v0
            move-object v1, p1
            invoke-static {}, $COMPOSE_INDICATOR->update()$FUNCTION
            move-result-object v2
            move-object v3, p0
            const/4 v4, 0x0
            const/4 v5, 0x0
            invoke-static/range { v0 .. v5 }, ${descriptor(androidView)}
            return-void
        """,
    )
    for (match in matches) {
        val spinner = match.method
        val size = match.instructionMatches[1]
        val canvas = match.canvasCall
        val call = canvas.instruction as FiveRegisterInstruction
        spinner.replaceInstruction(
            canvas.index,
            "invoke-static { v${call.registerD}, v${call.registerE} }, $bridge",
        )
        val sizeRegister = (size.instruction as OneRegisterInstruction).registerA
        spinner.replaceInstruction(size.index, "const/high16 v$sizeRegister, ${48f.toRawBits()}")
    }
}

private val Match.canvasCall get() = instructionMatches.last()
