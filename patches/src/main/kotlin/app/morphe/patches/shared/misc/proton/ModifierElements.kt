/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.proton

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.makePublic
import com.android.tools.smali.dexlib2.iface.Method

private const val UNSPECIFIED_SIZE = Float.NaN
private const val UNIT_SCALE = 1f
private const val CENTER_TRANSFORM_ORIGIN = 0x3f0000003f000000L
private const val PACKED_BLACK = -0x100000000000000L
private const val SHAPE_CORNER_COUNT = 4

internal class RoundedLayer(
    val elementSuperclass: String,
    private val corner: String,
    private val cornerConstructor: Method,
    private val shape: String,
    private val shapeConstructor: Method,
    private val layer: String,
    private val layerConstructor: Method,
) {
    fun newLayer(cornerRadiusDp: Float, alpha: Float, clip: Boolean) = """
        new-instance v0, $corner
        const v1, ${cornerRadiusDp.toRawBits()}
        invoke-direct { v0, v1 }, ${descriptor(cornerConstructor)}
        new-instance v8, $shape
        invoke-direct { v8, v0, v0, v0, v0 }, ${descriptor(shapeConstructor)}
        new-instance v0, $layer
        const v1, ${UNIT_SCALE.toRawBits()}
        move v2, v1
        const v3, ${alpha.toRawBits()}
        const/4 v4, 0x0
        const/4 v5, 0x0
        const-wide v6, ${CENTER_TRANSFORM_ORIGIN}L
        const/4 v9, ${if (clip) 1 else 0}
        const-wide v10, ${PACKED_BLACK}L
        move-wide v12, v10
        invoke-direct/range { v0 .. v13 }, ${descriptor(layerConstructor)}
    """
}

internal fun resolveRoundedLayer(): RoundedLayer {
    val shape = RoundedShapeFingerprint.match().originalClassDef
    val corner = DpCornerSizeFingerprint.match().originalClassDef
    val layer = GraphicsLayerElementFingerprint.match().originalClassDef
    val cornerConstructor = corner.methods.single { it.name == "<init>" && it.parameterTypes == listOf("F") }
    val cornerType = corner.interfaces.single()
    val shapeConstructor = (shape.methods + classDefByOrNull(shape.superclass!!)?.methods?.toList().orEmpty()).firstOrNull {
        it.name == "<init>" && it.parameterTypes == List(SHAPE_CORNER_COUNT) { cornerType }
    } ?: throw PatchException("No four-corner constructor for ${shape.type}")
    val layerConstructor = layer.methods.single { it.name == "<init>" }
    val shapeType = shape.interfaces.singleOrNull() ?: classDefBy(shape.superclass!!).interfaces.single()
    val layerParameters = listOf("F", "F", "F", "F", "F", "J", shapeType, "Z", "J", "J")
    if (layerConstructor.parameterTypes.map(CharSequence::toString) != layerParameters) {
        throw PatchException("Unexpected graphics layer constructor ${descriptor(layerConstructor)}")
    }
    listOf(shape.type, corner.type, layer.type).forEach { mutableClassDefBy(it).makePublic() }
    return RoundedLayer(
        layer.superclass!!, corner.type, cornerConstructor, shape.type, shapeConstructor, layer.type, layerConstructor,
    )
}

internal class SizeElement(private val type: String, private val constructor: Method) {
    fun newHeight(heightIntoV2: String) = """
        new-instance v0, $type
        const v1, ${UNSPECIFIED_SIZE.toRawBits()}
        $heightIntoV2
        move v3, v1
        move v4, v2
        const/4 v5, 0x1
        invoke-direct/range { v0 .. v5 }, ${descriptor(constructor)}
    """
}

internal class OffsetElement(private val type: String, private val constructor: Method) {
    fun newVerticalOffset(offsetDp: Float) = """
        new-instance v0, $type
        const/4 v1, 0x0
        const v2, ${offsetDp.toRawBits()}
        invoke-direct { v0, v1, v2 }, ${descriptor(constructor)}
    """
}

internal fun resolveOffsetElement(): OffsetElement {
    val offset = OffsetElementFingerprint.match().originalClassDef
    mutableClassDefBy(offset.type).makePublic()
    val constructor = offset.methods.single { it.name == "<init>" && it.parameterTypes == listOf("F", "F") }
    return OffsetElement(offset.type, constructor)
}

internal fun resolveSizeElement(elementSuperclass: String): SizeElement {
    val size = sizeElementFingerprint(elementSuperclass).match().originalClassDef
    mutableClassDefBy(size.type).makePublic()
    return SizeElement(size.type, size.methods.single { it.name == "<init>" && it.parameterTypes.last() == "Z" })
}
