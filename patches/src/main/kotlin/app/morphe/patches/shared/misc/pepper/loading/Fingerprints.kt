/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.pepper.loading

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal const val IMAGE_VIEW = "Landroid/widget/ImageView;"
internal const val FUNCTION = "Lkotlin/jvm/functions/Function1;"
internal const val DRAWABLE = "Landroid/graphics/drawable/Drawable;"

internal object SwipeRefreshIndicatorFingerprint : Fingerprint(
    definingClass = "Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;",
    name = "<init>",
    parameters = listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;"),
    filters = listOf(
        methodCall(definingClass = IMAGE_VIEW, name = "setImageDrawable", parameters = listOf(DRAWABLE)),
    ),
)

internal object EmptyViewLoadingRingFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    parameters = listOf(IMAGE_VIEW),
    returnType = "V",
    filters = listOf(
        methodCall(definingClass = IMAGE_VIEW, name = "setScaleType"),
        resourceLiteral(ResourceType.DRAWABLE, "empty_view_loading_ring"),
        methodCall(definingClass = IMAGE_VIEW, name = "setImageDrawable", parameters = listOf(DRAWABLE)),
    ),
)

internal fun composeSpinnerFingerprint(material3: Boolean) = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    parameters = listOf("L", "J", "F", "J", "I") +
        (if (material3) listOf("F") else emptyList()) + listOf("L", "I", "I"),
    returnType = "V",
    filters = listOf(
        methodCall(parameters = listOf("L", "Z", FUNCTION), returnType = "L", opcode = Opcode.INVOKE_STATIC),
        literal(40f.toRawBits().toLong()),
        methodCall(parameters = listOf("L", "F"), returnType = "L", opcode = Opcode.INVOKE_STATIC),
        methodCall(parameters = listOf("I", "L", "L", FUNCTION), returnType = "V", opcode = Opcode.INVOKE_STATIC),
    ),
)

internal fun androidViewFingerprint(modifier: String, composer: String) = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    parameters = listOf(FUNCTION, modifier, FUNCTION, composer, "I", "I"),
    returnType = "V",
    filters = listOf(
        methodCall(parameters = listOf(FUNCTION, modifier, FUNCTION, FUNCTION, composer, "I", "I"), returnType = "V",
            opcode = Opcode.INVOKE_STATIC_RANGE),
    ),
)
