/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.pepper.loading

import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.extendWithLicensed
import app.morphe.patches.shared.misc.extension.sharedLoadingIndicatorShapesExtensionPatch
import app.morphe.patches.shared.misc.pepper.copyResourceVariant
import app.morphe.patches.shared.misc.pepper.fillVariantStub
import app.morphe.patches.shared.misc.pepper.initializeAtLaunch
import app.morphe.patches.shared.misc.pepper.redirectResourceLiterals
import app.morphe.patches.shared.misc.pepper.registerResourceVariants
import app.morphe.patches.shared.misc.pepper.settings.markPatchApplied
import app.morphe.patches.shared.misc.pepper.settings.patchesSettingsPatch
import app.morphe.patches.shared.misc.smali.addStaticMethod
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import app.morphe.util.ResourceGroup
import app.morphe.util.copyResources
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val EXTENSION_PACKAGE = "Lapp/hxreborn/extension/pepper/loading/"
private const val LOADING_DRAWABLE = "${EXTENSION_PACKAGE}ExpressiveLoadingDrawable;"
private const val REFRESH_DRAWABLE = "${EXTENSION_PACKAGE}RefreshLoadingDrawable;"
private const val COMPOSE_INDICATOR = "${EXTENSION_PACKAGE}ComposeLoadingIndicator;"
private const val LOADING_INDICATOR = "${EXTENSION_PACKAGE}LoadingIndicator;"
private const val STOCK_LIST_INDICATOR = "com.google.android.material.progressindicator.CircularProgressIndicator"
private const val LIST_INDICATOR = "app.hxreborn.extension.pepper.loading.ExpressiveProgressBar"
private const val GALLERY_PLACEHOLDER = "app.hxreborn.extension.pepper.loading.LoadingPlaceholderImageView"
private const val KEYWORD_ALERT = "item_keyword_alert"
private const val GALLERY_PLACEHOLDER_LAYOUT = "row_thread_image_list_placeholder"

private val loadingIndicatorExtensionPatch = patch {
    dependsOn(sharedLoadingIndicatorShapesExtensionPatch)
    extendWithLicensed("extensions/hxreborn/pepper-loading-indicator.mpe")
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

        EmptyViewLoadingRingFingerprint.method.apply {
            if (implementation!!.registerCount == parameterTypes.size) {
                throw PatchException("Expected a local register in the loading ring method")
            }
            addInstructions(
                0,
                """
                    invoke-static {}, $LOADING_INDICATOR->isEnabled()Z
                    move-result v0
                    if-eqz v0, :stock
                    invoke-static { p0 }, $LOADING_DRAWABLE->show($IMAGE_VIEW)V
                    return-void
                """,
                ExternalLabel("stock", getInstruction(0)),
            )
        }

        val refresh = SwipeRefreshIndicatorFingerprint.match()
        val imageAssignment = refresh.instructionMatches.single()
        val imageCall = imageAssignment.instruction as FiveRegisterInstruction
        refresh.method.replaceInstruction(
            imageAssignment.index,
            "invoke-static { v${imageCall.registerC}, v${imageCall.registerD} }, $REFRESH_DRAWABLE->install($IMAGE_VIEW$DRAWABLE)V",
        )

        val layouts = listOf(KEYWORD_ALERT, GALLERY_PLACEHOLDER_LAYOUT).associateWith { "hx_pepper_${it}_material3" }
        layouts.forEach { (stock, variant) -> copyResourceVariant(ResourceType.LAYOUT, stock, variant) }
        document("res/layout/${layouts.getValue(KEYWORD_ALERT)}.xml").use { document ->
            val spinner = document.getElementsByTagName(STOCK_LIST_INDICATOR).let {
                if (it.length != 1) throw PatchException("Expected one spinner in $KEYWORD_ALERT.xml")
                it.item(0)
            }
            document.renameNode(spinner, null, LIST_INDICATOR)
        }
        document("res/layout/${layouts.getValue(GALLERY_PLACEHOLDER_LAYOUT)}.xml").use { document ->
            val placeholder = document.documentElement
            if (placeholder.tagName != "ImageView") throw PatchException("Expected an ImageView gallery placeholder")
            document.renameNode(placeholder, null, GALLERY_PLACEHOLDER)
        }
        redirectResourceLiterals(mapOf(ResourceType.LAYOUT to layouts.keys), "$LOADING_INDICATOR->layout(I)I")
        fillVariantStub(LOADING_INDICATOR, "expressiveLayout", registerResourceVariants(mapOf(ResourceType.LAYOUT to layouts)))

        replaceComposeSpinners()
        initializeAtLaunch(LOADING_INDICATOR)
        copyResources("pepper", ResourceGroup("drawable", "hx_pepper_ic_progress_activity.xml"))
        markPatchApplied("material3LoadingIndicator", loadingIndicatorPatch, withDescription = true)
    }
}

private fun replaceComposeSpinners() {
    val matches = listOf(composeSpinnerFingerprint(material3 = false).match(), composeSpinnerFingerprint(material3 = true).match())
    val canvasMethod = matches.map { it.canvasCall.methodReference }.distinctBy(::descriptor).singleOrNull()
        ?: throw PatchException("Expected both spinners to draw with the same Canvas call")
    val parameters = canvasMethod.parameterTypes.map(CharSequence::toString)
    val (composer, modifier) = parameters.drop(1).take(2)
    val androidView = androidViewFingerprint(modifier, composer).originalMethod
    val bridge = mutableClassDefBy(COMPOSE_INDICATOR).addStaticMethod(
        name = "show",
        parameters = parameters,
        returnType = "V",
        registers = 10,
        smali = """
            invoke-static {}, $LOADING_INDICATOR->isEnabled()Z
            move-result v0
            if-eqz v0, :stock
            invoke-static {}, $COMPOSE_INDICATOR->factory()$FUNCTION
            move-result-object v0
            move-object v1, p2
            invoke-static {}, $COMPOSE_INDICATOR->update()$FUNCTION
            move-result-object v2
            move-object v3, p1
            const/4 v4, 0x0
            const/4 v5, 0x0
            invoke-static/range { v0 .. v5 }, ${descriptor(androidView)}
            return-void
            :stock
            invoke-static { p0, p1, p2, p3 }, ${descriptor(canvasMethod)}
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
            "invoke-static { v${call.registerC}, v${call.registerD}, v${call.registerE}, v${call.registerF} }, $bridge",
        )
        val sizeRegister = (size.instruction as OneRegisterInstruction).registerA
        spinner.addInstructions(
            size.index + 1,
            """
                invoke-static { v$sizeRegister }, $LOADING_INDICATOR->composeIndicatorSizeDp(F)F
                move-result v$sizeRegister
            """,
        )
    }
}

private val Match.canvasCall get() = instructionMatches.last()
