/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.shared.misc.pepper.layout

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pepper.copyResourceVariant
import app.morphe.patches.shared.misc.pepper.fillVariantStub
import app.morphe.patches.shared.misc.pepper.initializeAtLaunch
import app.morphe.patches.shared.misc.pepper.redirectResourceLiterals
import app.morphe.patches.shared.misc.pepper.registerResourceVariants
import app.morphe.patches.shared.misc.pepper.settings.markPatchApplied
import app.morphe.patches.shared.misc.pepper.settings.patchesSettingsPatch
import app.morphe.util.ResourceGroup
import app.morphe.util.copyResources
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val ANDROID_NAMESPACE = "http://schemas.android.com/apk/res/android"
private const val APP_NAMESPACE = "http://schemas.android.com/apk/res-auto"
private const val COMPACT_DEAL_CARDS = "Lapp/hxreborn/extension/pepper/layout/CompactDealCards;"
private const val CARD_CONTENT = "item_deal_thread_card_content"
private val SMILEY_HEIGHTS = listOf("16", "18", "24")
private val CARD_LAYOUTS = listOf("item_deal_thread_card", "product_item_deal_thread_card")
private val PLACEHOLDER_LAYOUTS = listOf("item_deal_voucher_placeholder_card", "item_sponsored_thread_placeholder_card")

private val compactDealCardsExtensionPatch = patch {
    extendWith("extensions/hxreborn/pepper-compact-deal-cards.mpe")
}

private fun compact(name: String) = "hx_pepper_${name}_compact"

@Suppress("unused")
val compactDealCardsPatch: Patch = patch(
    name = "Compact deal cards",
    description = "Makes deal cards and their loading placeholders more compact.",
    default = false,
) {
    compatibleWith(*AppCompatibilities.PEPPER_APPS)
    dependsOn(patchesSettingsPatch, compactDealCardsExtensionPatch)

    execute {
        val layouts = (CARD_LAYOUTS + PLACEHOLDER_LAYOUTS).associateWith(::compact)
        val smileys = SMILEY_HEIGHTS.map { "smiley_placeholder_height_${it}dp" }.associateWith(::compact)
        (layouts + (CARD_CONTENT to compact(CARD_CONTENT))).forEach { (stock, variant) ->
            copyResourceVariant(ResourceType.LAYOUT, stock, variant)
        }
        smileys.forEach { (stock, variant) -> copyResourceVariant(ResourceType.DRAWABLE, stock, variant) }
        CARD_LAYOUTS.forEach { card ->
            document("res/layout/${compact(card)}.xml").use { layout ->
                val include = layout.getElementsByTagName("include").let {
                    if (it.length != 1) throw PatchException("Expected one include in $card.xml")
                    it.item(0) as Element
                }
                include.setAttribute("layout", "@layout/${compact(CARD_CONTENT)}")
            }
        }

        document("res/layout/${compact(CARD_CONTENT)}.xml").use { layout ->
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
            listOf(
                "deal_thread_button_get_deal",
                "deal_thread_button_get_deal_outlined",
                "deal_thread_button_get_deal_small",
            ).forEach { id ->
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

        compactPlaceholder(compact("item_deal_voucher_placeholder_card"), false)
        compactPlaceholder(compact("item_sponsored_thread_placeholder_card"), true)
        smileys.values.zip(SMILEY_HEIGHTS).forEach { (drawable, height) -> normalizeSmileyPlaceholder(drawable, height) }

        val variants = mapOf(ResourceType.LAYOUT to layouts, ResourceType.DRAWABLE to smileys)
        redirectResourceLiterals(variants.mapValues { it.value.keys }, "$COMPACT_DEAL_CARDS->resource(I)I")
        fillVariantStub(COMPACT_DEAL_CARDS, "compactResource", registerResourceVariants(variants))
        initializeAtLaunch(COMPACT_DEAL_CARDS)
        copyResources("pepper", ResourceGroup("drawable", "hx_pepper_ic_view_agenda.xml"))
        markPatchApplied("compactDealCards", compactDealCardsPatch, withDescription = true)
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
