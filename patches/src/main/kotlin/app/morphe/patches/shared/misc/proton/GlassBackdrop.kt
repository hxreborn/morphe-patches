/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.shared.misc.proton

import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.addPatchInterface
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.makePublic
import app.morphe.patches.shared.misc.smali.replaceStub
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val GLASS_BACKDROP_CLASS = "${PROTON_EXTENSION_PACKAGE}glass/GlassBackdrop;"
private const val GLASS_DRAW_CLASS = "${PROTON_EXTENSION_PACKAGE}glass/GlassDraw;"
private const val NATIVE_CANVAS = "Landroid/graphics/Canvas;"
private const val DRAW_NODE_KIND = 4

internal class BackdropHooks(
    val drawMatch: Match,
    val scopeType: String,
    val scopeField: FieldReference,
    val coordinatesType: String,
    val coordinateType: String,
    val position: Method,
    private val attached: Method,
    private val coordinator: MethodReference,
    private val drawNodeField: FieldReference,
    val callback: MethodReference,
    val elementType: String,
    val elementConstructor: Method,
) {
    val draw: Method get() = drawMatch.method

    fun MutableClass.fillCoordinateStubs() {
        replaceStub("isAttached", 1, """
            if-eqz p0, :detached
            check-cast p0, $coordinateType
            invoke-interface { p0 }, ${descriptor(attached)}
            move-result p0
            return p0
            :detached
            const/4 p0, 0x0
            return p0
        """)
        replaceStub("coordinates", 3, """
            check-cast p0, $scopeType
            iget-object v0, p0, ${descriptor(drawNodeField)}
            const/4 v1, $DRAW_NODE_KIND
            invoke-static { v0, v1 }, ${descriptor(coordinator)}
            move-result-object v0
            return-object v0
        """)
    }

    fun MutableClass.acceptDrawCallbacks() {
        addPatchInterface(callback.definingClass, callback.name, """
            invoke-virtual { p0, p1 }, $type->accept(Ljava/lang/Object;)V
            const/4 p1, 0x0
            return-object p1
        """, callback.parameterTypes.map(CharSequence::toString))
    }

    fun newElement(elementRegister: Int, callbackRegister: Int) = """
        new-instance v$elementRegister, $elementType
        invoke-direct { v$elementRegister, v$callbackRegister }, ${descriptor(elementConstructor)}
    """
}

internal fun resolveBackdropHooks(): BackdropHooks {
    val drawMatch = BackdropDrawContentFingerprint.match()
    val draw = drawMatch.method
    val scopeType = draw.definingClass
    val scopeField = drawMatch.instructionMatches.first().instruction.getReference<FieldReference>()!!
    val coordinates = BackdropCoordinatesFingerprint.match().originalClassDef
    val position = coordinates.methods.single { method ->
        method.returnType == "J" && method.parameterTypes.size == 2 && method.parameterTypes[1] == "J" &&
            method.parameterTypes[0] != coordinates.type &&
            method.implementation?.instructions?.any { it.opcode == Opcode.INSTANCE_OF } == true
    }
    val coordinateType = position.parameterTypes.first().toString()
    val attached = classDefBy(coordinateType).methods.single {
        it.parameterTypes.isEmpty() && it.returnType == "Z"
    }
    val coordinator = draw.instructions.mapNotNull { it.getReference<MethodReference>() }.distinctBy(::descriptor).single {
        it.returnType == coordinates.type && it.parameterTypes.size == 2 && it.parameterTypes[1] == "I"
    }
    val drawNodeField = classDefBy(scopeType).fields.single { field ->
        field.type != scopeField.type && draw.instructions.any { it.getReference<FieldReference>() == field }
    }
    val callbackMatch = backdropCallbackFingerprint(scopeType).match()
    val (invocation) = callbackMatch.instructionMatches
    val callback = invocation.instruction.getReference<MethodReference>()!!
    check(callbackMatch.method.instructions.elementAtOrNull(invocation.index + 1)?.opcode !in setOf(Opcode.MOVE_RESULT_OBJECT, Opcode.MOVE_RESULT, Opcode.MOVE_RESULT_WIDE))
    val element = backdropElementFingerprint(callbackMatch.method.definingClass).match().originalClassDef
    val elementConstructor = element.methods.single {
        it.name == "<init>" && it.parameterTypes == listOf(callback.definingClass)
    }
    mutableClassDefBy(scopeType).apply {
        makePublic()
        fields.single { it.name == drawNodeField.name }.makePublic()
    }
    listOf(coordinates.type, element.type).forEach { mutableClassDefBy(it).makePublic() }
    return BackdropHooks(
        drawMatch, scopeType, scopeField, coordinates.type, coordinateType, position, attached, coordinator,
        drawNodeField, callback, element.type, elementConstructor,
    )
}

internal fun installGlassBackdrop(modifierType: String) {
    val hooks = resolveBackdropHooks()
    val scopeType = hooks.scopeType
    val scopeField = hooks.scopeField
    val (_, contextRead, canvasCall) = hooks.drawMatch.instructionMatches
    val contextField = contextRead.instruction.getReference<FieldReference>()!!
    val contextType = contextField.type
    val canvasGetter = canvasCall.instruction.getReference<MethodReference>()!!
    check(contextField.definingClass == scopeField.type && canvasGetter.definingClass == contextType)
    val canvasClass = backdropCanvasFingerprint(canvasGetter.returnType).match().originalClassDef
    val canvasField = canvasClass.fields.single { it.type == NATIVE_CANVAS }
    check(!AccessFlags.FINAL.isSet(canvasField.accessFlags))
    val sizeGetter = classDefBy(scopeType).methods.flatMap { method ->
        method.implementation?.instructions?.mapNotNull { it.getReference<MethodReference>() }?.toList().orEmpty()
    }.distinctBy(::descriptor).single {
        it.definingClass == contextType && it.parameterTypes.isEmpty() && it.returnType == "J"
    }
    listOf(scopeField, contextField, canvasField).forEach { field ->
        mutableClassDefBy(field.definingClass).fields.single { it.name == field.name }.makePublic()
    }
    listOf(scopeField.type, contextType, canvasClass.type).forEach { mutableClassDefBy(it).makePublic() }
    val extension = mutableClassDefBy(GLASS_BACKDROP_CLASS)
    val canvasPath = """
        check-cast p0, $scopeType
        iget-object v0, p0, ${descriptor(scopeField)}
        iget-object v0, v0, ${descriptor(contextField)}
        invoke-virtual { v0 }, ${descriptor(canvasGetter)}
        move-result-object v0
        check-cast v0, ${canvasClass.type}
    """
    extension.replaceStub("canvas", 2, """
        $canvasPath
        iget-object v0, v0, ${descriptor(canvasField)}
        return-object v0
    """)
    extension.replaceStub("replaceCanvas", 4, """
        $canvasPath
        iget-object v1, v0, ${descriptor(canvasField)}
        iput-object p1, v0, ${descriptor(canvasField)}
        return-object v1
    """)
    extension.replaceStub("drawContent", 1, """
        check-cast p0, $scopeType
        invoke-virtual { p0 }, ${descriptor(hooks.draw)}
        return-void
    """)
    extension.replaceStub("size", 3, """
        check-cast p0, $scopeType
        iget-object v0, p0, ${descriptor(scopeField)}
        iget-object v0, v0, ${descriptor(contextField)}
        invoke-virtual { v0 }, ${descriptor(sizeGetter)}
        move-result-wide v0
        return-wide v0
    """)
    extension.replaceStub("relativePosition", 4, """
        check-cast p0, ${hooks.coordinatesType}
        check-cast p1, ${hooks.coordinateType}
        const-wide/16 v0, 0x0
        invoke-virtual { p0, p1, v0, v1 }, ${descriptor(hooks.position)}
        move-result-wide v0
        return-wide v0
    """)
    with(hooks) {
        extension.fillCoordinateStubs()
        mutableClassDefBy(GLASS_DRAW_CLASS).acceptDrawCallbacks()
    }
    val then = classDefBy(modifierType).methods.single { it.parameterTypes == listOf(modifierType) && it.returnType == modifierType }
    extension.replaceStub("appendModifiers", 3, """
        check-cast p0, $modifierType
        check-cast p1, ${hooks.callback.definingClass}
        ${hooks.newElement(0, 1)}
        invoke-interface { p0, v0 }, ${descriptor(then)}
        move-result-object p0
        return-object p0
    """)
}
