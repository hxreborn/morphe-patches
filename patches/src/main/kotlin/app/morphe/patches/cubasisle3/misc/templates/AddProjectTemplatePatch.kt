/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.cubasisle3.misc.templates

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patches.shared.compat.AppCompatibilities
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer

private const val TEMPLATES_ASSET_DIRECTORY = "assets/projects/Templates"
private const val DEFAULT_TEMPLATE_FILE = "Project with MIDI and Audio Track.cbp"
private const val PROJECT_XOR_KEY = 0x7C
private const val CUBASIS_PROJECT_VERSION = 3010000

private val PROJECT_MAGIC = byteArrayOf(0x99.toByte(), 'c'.code.toByte(), '3'.code.toByte(), 'p'.code.toByte(), 0x0D, 0x0A, 0x1A, 0x0A)

@Suppress("unused")
val addProjectTemplatePatch = patch(
    name = "Add project template",
    description = "Adds an empty project template when the APK lacks the Play content pack, so new projects open. " +
        "Demo projects, loops and instrument sounds still need the content pack.",
) {
    compatibleWith(AppCompatibilities.CUBASIS_LE_3)

    execute {
        if (listApkEntries("$TEMPLATES_ASSET_DIRECTORY/").isNotEmpty()) return@execute

        resourceFile("$TEMPLATES_ASSET_DIRECTORY/$DEFAULT_TEMPLATE_FILE/$DEFAULT_TEMPLATE_FILE", copy = false)
            .writeBytes(emptyProject())
    }
}

private fun emptyProject(): ByteArray {
    val arranger = sortedMapOf<String, Any?>(
        "AutoQuant" to false,
        "BitRate" to 16,
        "Cycle" to false,
        "CycleEnd" to 3840,
        "CycleStart" to 0,
        "GlobalMute" to false,
        "GlobalSolo" to false,
        "Metronome" to false,
        "Playhead" to 0,
        "QuantEnds" to false,
        "QuantGrid" to 240,
        "QuantHardness" to 1.0,
        "QuantSwing" to 0.0,
        "RulerLeft" to 0,
        "RulerRight" to 0,
        "SampleRate" to 48000,
        "SelectedBusId" to 0,
        "SignatureDen" to 4,
        "SignatureNum" to 4,
        "SnapGrid" to 480,
        "SongLength" to 3840,
        "Tempo" to 120.0,
        "TicksPerBeat" to 960,
    )
    val outputBus = sortedMapOf<String, Any?>(
        "Armed" to 0,
        "AutomationMode" to 0,
        "Automations" to emptyList<Any>(),
        "Color" to 0x5672BE,
        "EffectPostFaderIndex" to 0,
        "Effects" to emptyList<Any>(),
        "FreezesBusId" to 0,
        "FrozenByBusId" to 0,
        "Id" to 1,
        "Metronome" to true,
        "Monitoring" to false,
        "Mute" to 0,
        "Name" to "Output 1",
        "Number" to 1,
        "Outputs" to emptyList<Any>(),
        "Pan" to 0.0,
        "Solo" to false,
        "TextNotes" to "",
        "Track" to null,
        "Type" to 3,
        "Volume" to 1.0,
    )
    val uiParams = sortedMapOf<String, Any?>(
        "AudioEditorSnapGrid" to 480,
        "AutomationEditorSnapGrid" to 480,
        "KeyboardLeft" to 28.0,
        "KeyboardRight" to 43.0,
        "KeyboardTransposition" to 0,
        "MidiEditorQuantEnds" to false,
        "MidiEditorQuantGrid" to 240,
        "MidiEditorQuantHardness" to 1.0,
        "MidiEditorQuantSwing" to 0.0,
        "MidiEditorSnapGrid" to 480,
        "TrackHeight" to 1.0,
    )
    val project = sortedMapOf<String, Any?>(
        "Arranger" to arranger,
        "Buses" to listOf(outputBus),
        "CubasisVersion" to CUBASIS_PROJECT_VERSION,
        "ProjectName" to DEFAULT_TEMPLATE_FILE,
        "UIParams" to uiParams,
        "UndoCursor" to 0,
        "UndoId" to 0,
    )

    val cbor = ByteArrayOutputStream().also { it.writeCbor(project) }.toByteArray()
    return PROJECT_MAGIC + ByteArray(cbor.size) { (cbor[it].toInt() xor PROJECT_XOR_KEY).toByte() }
}

private fun ByteArrayOutputStream.writeCbor(value: Any?) {
    when (value) {
        null -> write(0xF6)
        is Boolean -> write(if (value) 0xF5 else 0xF4)
        is Int -> writeCborHead(0, value.toLong())
        is Double -> {
            write(0xFB)
            write(ByteBuffer.allocate(Double.SIZE_BYTES).putDouble(value).array())
        }
        is String -> {
            val bytes = value.toByteArray()
            writeCborHead(3, bytes.size.toLong())
            write(bytes)
        }
        is List<*> -> {
            writeCborHead(4, value.size.toLong())
            value.forEach { writeCbor(it) }
        }
        is Map<*, *> -> {
            writeCborHead(5, value.size.toLong())
            value.forEach { (key, entry) ->
                writeCbor(key)
                writeCbor(entry)
            }
        }
        else -> throw PatchException("Unsupported project value: ${value::class}")
    }
}

private fun ByteArrayOutputStream.writeCborHead(majorType: Int, length: Long) {
    val type = majorType shl 5
    when {
        length < 24 -> write(type or length.toInt())
        length < 0x100 -> {
            write(type or 24)
            write(length.toInt())
        }
        length < 0x10000 -> {
            write(type or 25)
            write(ByteBuffer.allocate(Short.SIZE_BYTES).putShort(length.toShort()).array())
        }
        else -> {
            write(type or 26)
            write(ByteBuffer.allocate(Int.SIZE_BYTES).putInt(length.toInt()).array())
        }
    }
}
