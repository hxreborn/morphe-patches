/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.pepper.layout

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.extendWithLicensed
import app.morphe.patches.shared.misc.pepper.copyResourceVariant
import app.morphe.patches.shared.misc.pepper.fillVariantStub
import app.morphe.patches.shared.misc.pepper.initializeAtLaunch
import app.morphe.patches.shared.misc.pepper.redirectResourceLiterals
import app.morphe.patches.shared.misc.pepper.registerResourceVariants
import app.morphe.patches.shared.misc.pepper.settings.PATCHES_SETTINGS
import app.morphe.patches.shared.misc.pepper.settings.markPatchApplied
import app.morphe.patches.shared.misc.pepper.settings.patchesSettingsPatch
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import app.morphe.patches.shared.misc.smali.replaceStub
import app.morphe.util.ResourceGroup
import app.morphe.util.copyResources
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val ANDROID_NAMESPACE = "http://schemas.android.com/apk/res/android"
private const val APP_NAMESPACE = "http://schemas.android.com/apk/res-auto"
private const val COMPACT_DEAL_CARDS = "Lapp/hxreborn/extension/pepper/layout/CompactDealCards;"
private const val CARD_DENSITY_PAGE = "Lapp/hxreborn/extension/pepper/layout/CardDensityPage;"
private const val CARD_DENSITY_PREVIEW = "Lapp/hxreborn/extension/pepper/layout/CardDensityPreview;"
private const val MENU_BASE_CLASS = "Lapp/hxreborn/extension/shared/patchesmenu/PatchesSettingsDialogBase;"
private const val LINEAR_LAYOUT = "Landroid/widget/LinearLayout;"
private const val RUNNABLE = "Ljava/lang/Runnable;"
private const val CARD_CONTENT = "item_deal_thread_card_content"
private val GET_DEAL_BUTTONS = listOf(
    "deal_thread_button_get_deal",
    "deal_thread_button_get_deal_outlined",
    "deal_thread_button_get_deal_small",
)
private val SMILEY_HEIGHTS = listOf("16", "18", "24")
private val CARD_LAYOUTS = listOf("item_deal_thread_card", "product_item_deal_thread_card")
private val PLACEHOLDER_LAYOUTS = listOf("item_deal_voucher_placeholder_card", "item_sponsored_thread_placeholder_card")

private val compactDealCardsExtensionPatch = patch {
    extendWithLicensed("extensions/hxreborn/pepper-compact-deal-cards.mpe")
}

private fun compact(name: String) = "hx_pepper_${name}_compact"

private fun dense(name: String) = "hx_pepper_${name}_dense"

@Suppress("unused")
val compactDealCardsPatch: Patch = patch(
    name = "Compact deal cards",
    description = "Shrinks deal cards and their loading placeholders to a density you pick in the patches menu.",
    default = false,
) {
    compatibleWith(*AppCompatibilities.PEPPER_APPS)
    dependsOn(patchesSettingsPatch, compactDealCardsExtensionPatch)

    execute {
        val cards = CARD_LAYOUTS + PLACEHOLDER_LAYOUTS
        val compactLayouts = cards.associateWith(::compact)
        val denseLayouts = cards.associateWith(::dense)
        val smileys = SMILEY_HEIGHTS.map { "smiley_placeholder_height_${it}dp" }.associateWith(::compact)
        (compactLayouts + (CARD_CONTENT to compact(CARD_CONTENT))).forEach { (stock, variant) ->
            copyResourceVariant(ResourceType.LAYOUT, stock, variant)
        }
        smileys.forEach { (stock, variant) -> copyResourceVariant(ResourceType.DRAWABLE, stock, variant) }
        CARD_LAYOUTS.forEach { includeCardContent(compact(it), compact(CARD_CONTENT)) }
        compactCardContent(compact(CARD_CONTENT))
        compactPlaceholder(compact("item_deal_voucher_placeholder_card"), false)
        compactPlaceholder(compact("item_sponsored_thread_placeholder_card"), true)
        smileys.values.zip(SMILEY_HEIGHTS).forEach { (drawable, height) -> normalizeSmileyPlaceholder(drawable, height) }

        (cards + CARD_CONTENT).forEach { copyResourceVariant(ResourceType.LAYOUT, compact(it), dense(it)) }
        CARD_LAYOUTS.forEach { includeCardContent(dense(it), dense(CARD_CONTENT)) }
        denseCardContent(dense(CARD_CONTENT))
        PLACEHOLDER_LAYOUTS.forEach { densePlaceholder(dense(it)) }

        val compactIds = registerResourceVariants(mapOf(ResourceType.LAYOUT to compactLayouts, ResourceType.DRAWABLE to smileys))
        val denseIds = compactIds + registerResourceVariants(mapOf(ResourceType.LAYOUT to denseLayouts))
        redirectResourceLiterals(
            mapOf(ResourceType.LAYOUT to cards, ResourceType.DRAWABLE to smileys.keys),
            "$COMPACT_DEAL_CARDS->resource(I)I",
        )
        fillVariantStub(COMPACT_DEAL_CARDS, "compactResource", compactIds)
        fillVariantStub(COMPACT_DEAL_CARDS, "denseResource", denseIds)
        initializeAtLaunch(COMPACT_DEAL_CARDS)
        fillCardDensityPageStubs()
        copyResources("pepper", ResourceGroup("drawable", "hx_pepper_ic_view_agenda.xml"))
        markPatchApplied("compactDealCards", compactDealCardsPatch)
    }
}

private fun fillCardDensityPageStubs() {
    mutableClassDefBy(PATCHES_SETTINGS).replaceStub(
        "addCardDensityRow",
        3,
        """
            invoke-static { p0, p1, p2 }, $CARD_DENSITY_PAGE->addRow($LINEAR_LAYOUT$MENU_BASE_CLASS$RUNNABLE)V
            return-void
        """,
    )
    mutableClassDefBy(CARD_DENSITY_PREVIEW).apply {
        replaceResourceIdStubs(ResourceType.LAYOUT, mapOf("cardLayoutId" to "item_deal_thread_card"))
        replaceResourceIdStubs(
            ResourceType.COLOR,
            mapOf(
                "feedBackgroundId" to "bg_base_primary",
                "coldColorId" to "temperature_10",
                "hotColorId" to "temperature_90",
                "getDealColorId" to "static_bg_accent_brand_primary",
            ),
        )
        replaceResourceIdStubs(ResourceType.STYLE, mapOf("feedThemeId" to "Theme.Pepper"))
        replaceResourceIdStubs(ResourceType.STRING, mapOf("getDealTextId" to "deal_thread_get_deal"))
        replaceResourceIdStubs(
            ResourceType.ID,
            mapOf(
                "titleId" to "thread_text_title",
                "priceId" to "deal_thread_text_price",
                "merchantId" to "deal_thread_text_merchant",
                "posterId" to "thread_text_username",
                "avatarId" to "thread_user_avatar",
                "temperatureId" to "deal_thread_text_temperature",
                "voteDownId" to "deal_thread_button_vote_negative",
                "voteUpId" to "deal_thread_button_vote_positive",
                "imageId" to "thread_image",
                "commentButtonId" to "thread_button_comment_count",
                "commentCountId" to "comment_count",
                "getDealButtonId" to "deal_thread_button_get_deal",
                "outlinedGetDealButtonId" to "deal_thread_button_get_deal_outlined",
                "smallGetDealButtonId" to "deal_thread_button_get_deal_small",
                "smallGetDealBorderId" to "deal_thread_button_get_deal_small_border",
                "voucherCodeId" to "deal_thread_code_textview",
                "unreadId" to "thread_header_new_text",
            ),
        )
        replaceResourceIdStubs(
            ResourceType.DRAWABLE,
            mapOf(
                "imagePlaceholderId" to "placeholder_deal_non_tintable_136dp",
                "avatarPlaceholderId" to "branding_mascot_placeholder_user_image_circle_non_tintable",
                "voteDownIconId" to "ic_vote_negative_arrow",
                "voteUpIconId" to "ic_vote_positive_arrow",
                "commentIconId" to "ic_comment",
                "voteBackgroundId" to "bg_vote_neutral_primary",
            ),
        )
    }
}

private fun includeCardContent(card: String, content: String) {
    document("res/layout/$card.xml").use { layout ->
        val include = layout.getElementsByTagName("include").let {
            if (it.length != 1) throw PatchException("Expected one include in $card.xml")
            it.item(0) as Element
        }
        include.setAttribute("layout", "@layout/$content")
    }
}

private fun compactCardContent(name: String) {
    document("res/layout/$name.xml").use { layout ->
        layout.update("top_barrier") { setApp("barrierMargin", "@dimen/spacing_extra_small") }
        layout.update("deal_thread_button_vote_negative") { size("32dp", "32dp") }
        layout.update("deal_thread_button_vote_positive") { size("32dp", "32dp") }
        layout.update("deal_thread_text_temperature") {
            setAndroid("textAppearance", "?textAppearanceCaptionBold")
            setAndroid("minHeight", "32dp")
            setApp("autoSizePresetSizes", "@array/auto_size_preset_sizes_text_appearance_caption")
        }
        layout.update("thread_image") {
            size("92dp", "92dp")
            setAndroid("layout_marginTop", "@dimen/spacing_extra_small")
        }
        layout.update("thread_text_title") {
            setAndroid("layout_marginTop", "@dimen/spacing_extra_small")
            setAndroid("maxLines", "2")
            setApp("layout_constraintVertical_bias", "0.25")
        }
        layout.update("thread_text_username") {
            setAndroid("layout_marginBottom", "@dimen/spacing_extra_small")
        }
        layout.update("thread_button_comment_count") {
            size("32dp", "32dp")
            setApp("layout_constraintStart_toStartOf", "@id/guideline_start")
        }
        layout.update("comment_count") {
            setAndroid("gravity", "center_vertical")
            setAndroid("layout_height", "32dp")
            setAndroid("maxWidth", "42dp")
            setAndroid("minEms", "1")
            removeAndroid("minHeight")
            removeAndroid("layout_marginStart")
            removeApp("layout_constraintEnd_toStartOf")
            removeApp("layout_constraintHorizontal_bias")
            removeApp("layout_constraintStart_toStartOf")
            setApp("layout_constraintBottom_toBottomOf", "@id/thread_button_comment_count")
            setApp("layout_constraintStart_toEndOf", "@id/thread_button_comment_count")
            setApp("layout_constraintTop_toTopOf", "@id/thread_button_comment_count")
        }
        GET_DEAL_BUTTONS.forEach { id ->
            layout.update(id) {
                setAndroid("minHeight", "40dp")
                setAndroid("insetTop", "0dp")
                setAndroid("insetBottom", "0dp")
                removeApp("layout_constraintBaseline_toBaselineOf")
            }
        }
        layout.update("deal_thread_code_textview") {
            removeApp("layout_constraintBaseline_toBaselineOf")
        }
    }
}

private fun denseCardContent(name: String) {
    document("res/layout/$name.xml").use { layout ->
        listOf("deal_thread_button_vote_negative", "deal_thread_button_vote_positive").forEach { id ->
            layout.update(id) {
                size("28dp", "28dp")
                removeAndroid("layout_marginStart")
                removeAndroid("layout_marginEnd")
            }
        }
        layout.update("deal_thread_text_temperature") { setAndroid("minHeight", "28dp") }
        layout.update("thread_image") {
            size("72dp", "72dp")
            removeApp("layout_constraintBottom_toTopOf")
        }
        layout.update("thread_button_comment_count") {
            size("28dp", "28dp")
            setAndroid("layout_marginTop", "@dimen/spacing_extra_small")
            setApp("layout_constraintStart_toStartOf", "parent")
            setApp("layout_constraintTop_toBottomOf", "@id/thread_image")
        }
        layout.update("comment_count") {
            setAndroid("layout_height", "28dp")
            setAndroid("maxWidth", "32dp")
        }
        listOf("thread_button_share", "thread_button_bookmark").forEach { id -> layout.update(id) { size("28dp", "28dp") } }
        layout.update("thread_text_title") { setAndroid("maxLines", "1") }
        layout.update("thread_user_avatar") { setAndroid("layout_height", "0dp") }
        layout.update("thread_text_username") {
            setAndroid("maxHeight", "0dp")
            setAndroid("minHeight", "0dp")
            removeAndroid("maxLines")
            setAndroid("layout_marginTop", "0dp")
        }
        GET_DEAL_BUTTONS.forEach { id -> layout.update(id) { setAndroid("minHeight", "34dp") } }
    }
}

private fun densePlaceholder(name: String) {
    document("res/layout/$name.xml").use { layout ->
        layout.update("deal_thread_placeholder_temperature_box") { size("72dp", "28dp") }
        layout.update("deal_thread_placeholder_image") { size("72dp", "72dp") }
        layout.update("deal_thread_placeholder_text_username") { setAndroid("visibility", "gone") }
    }
}

private fun compactPlaceholder(name: String, sponsored: Boolean) {
    document("res/layout/$name.xml").use { layout ->
        if (sponsored) {
            layout.update("thread_header_text") { setAndroid("minHeight", "24dp") }
        }
        layout.update("deal_thread_placeholder_temperature_box") { size("92dp", "32dp") }
        layout.update("deal_thread_placeholder_image") {
            size("92dp", "92dp")
            setAndroid("layout_marginTop", "@dimen/spacing_extra_small")
        }
        layout.update("deal_thread_placeholder_date") { setAndroid("layout_width", "80dp") }
        layout.update("deal_thread_placeholder_text_title") {
            setAndroid("layout_height", "24dp")
            setAndroid("layout_marginTop", "@dimen/spacing_extra_small")
        }
        layout.update("deal_thread_placeholder_text_merchant") { setAndroid("layout_width", "80dp") }
        layout.update("deal_thread_placeholder_text_username") { setAndroid("layout_width", "80dp") }
        layout.update("deal_thread_placeholder_button_get_deal") {
            setAndroid("layout_height", "28dp")
            setAndroid("layout_marginTop", "10dp")
            setAndroid("layout_marginBottom", "10dp")
        }
        layout.update("deal_thread_placeholder_comment_and_share") {
            size("48dp", "32dp")
            setAndroid("layout_marginTop", "@dimen/spacing_extra_small")
            setAndroid("layout_marginBottom", "@dimen/spacing_extra_small")
        }
    }
}

private fun normalizeSmileyPlaceholder(name: String, height: String) {
    document("res/drawable/$name.xml").use { drawable ->
        val inset = drawable.documentElement
        inset.removeAttributeNS(ANDROID_NAMESPACE, "drawable")
        while (inset.hasChildNodes()) inset.removeChild(inset.firstChild)
        val shape = drawable.createElement("shape")
        shape.setAndroid("shape", "rectangle")
        val size = drawable.createElement("size")
        size.setAndroid("width", "0dp")
        size.setAndroid("height", "${height}dp")
        val solid = drawable.createElement("solid")
        solid.setAndroid("color", "@android:color/transparent")
        shape.appendChild(size)
        shape.appendChild(solid)
        inset.appendChild(shape)
    }
}

private fun Document.update(id: String, edit: Element.() -> Unit) {
    val expected = "@id/$id"
    val elements = getElementsByTagName("*")
    for (index in 0 until elements.length) {
        val element = elements.item(index) as? Element ?: continue
        if (element.getAttributeNS(ANDROID_NAMESPACE, "id") == expected) {
            element.edit()
            return
        }
    }
    throw PatchException("Element with android:id=$expected not found")
}

private fun Element.size(width: String, height: String) {
    setAndroid("layout_width", width)
    setAndroid("layout_height", height)
}

private fun Element.setAndroid(name: String, value: String) =
    setAttributeNS(ANDROID_NAMESPACE, "android:$name", value)

private fun Element.removeAndroid(name: String) = removeAttributeNS(ANDROID_NAMESPACE, name)

private fun Element.setApp(name: String, value: String) = setAttributeNS(APP_NAMESPACE, "app:$name", value)

private fun Element.removeApp(name: String) = removeAttributeNS(APP_NAMESPACE, name)
