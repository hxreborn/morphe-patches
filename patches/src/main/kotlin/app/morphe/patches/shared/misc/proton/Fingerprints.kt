/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.proton

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.newInstance
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal object RoundedShapeFingerprint : Fingerprint(strings = listOf("RoundedCornerShape(topStart = "))
internal object DpCornerSizeFingerprint : Fingerprint(strings = listOf("CornerSize(size = ", ".dp)"))
internal object GraphicsLayerElementFingerprint : Fingerprint(strings = listOf("GraphicsLayerElement(scaleX="))
internal object OffsetElementFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    strings = listOf("OffsetModifierElement(x=", ", rtlAware=true)"),
)

internal fun paddingElementFingerprint(modifierElementType: String) = Fingerprint(
    name = "<init>",
    parameters = listOf("F", "F", "F", "F"),
    strings = listOf("Padding must be non-negative"),
    custom = { _, classDef -> classDef.superclass == modifierElementType },
)

internal fun sizeElementFingerprint(modifierElementType: String) = Fingerprint(
    name = "<init>",
    parameters = listOf("F", "F", "F", "F", "Z"),
    custom = { _, classDef -> classDef.superclass == modifierElementType },
)

private const val BACKDROP_CANVAS_CALL_WINDOW = 2

internal object BackdropDrawContentFingerprint : Fingerprint(
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT),
        fieldAccess(opcode = Opcode.IGET_OBJECT, location = MatchAfterImmediately()),
        methodCall(parameters = emptyList(), returnType = "L", location = MatchAfterWithin(BACKDROP_CANVAS_CALL_WINDOW)),
    ),
    parameters = emptyList(),
    returnType = "V",
    custom = { method, classDef ->
        classDef.methods.any { it.parameterTypes.take(4) == listOf("J", "J", "J", "J") } &&
            method.implementation?.instructions?.firstOrNull()?.opcode == Opcode.IGET_OBJECT
    },
)

internal object BackdropCoordinatesFingerprint : Fingerprint(strings = listOf("layouts are not part of the same hierarchy"))

internal fun backdropCallbackFingerprint(argumentType: String) = Fingerprint(
    parameters = listOf(argumentType),
    returnType = "V",
    filters = listOf(methodCall(parameters = listOf("Ljava/lang/Object;"), returnType = "Ljava/lang/Object;")),
    custom = { method, _ ->
        method.implementation?.instructions?.count {
            it.getReference<MethodReference>() != null
        } == 1
    },
)

internal fun backdropElementFingerprint(nodeType: String) = Fingerprint(
    parameters = emptyList(),
    filters = listOf(newInstance(nodeType)),
)

internal object ModalSheetStringsFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/String;",
    filters = listOf(resourceLiteral(ResourceType.STRING, "close_sheet")),
)

internal fun modalSheetScrimFingerprint(strings: MethodReference) = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("J", "L", "Z", "L", "I"),
    filters = listOf(methodCall(definingClass = strings.definingClass, name = strings.name, returnType = strings.returnType)),
)
