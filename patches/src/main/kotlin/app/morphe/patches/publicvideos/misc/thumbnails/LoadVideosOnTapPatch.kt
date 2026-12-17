/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.publicvideos.misc.thumbnails

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableField.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patcher.util.numberOfParameterRegisters
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.smali.addStaticMethod
import app.morphe.patches.shared.misc.smali.descriptor
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.immutable.ImmutableField

private const val STRING_TYPE = "Ljava/lang/String;"
private const val DEFER_LOAD_METHOD = "hxDeferLoad"
private const val LOAD_DEFERRED_METHOD = "hxLoadDeferred"
private const val DEFER_LOAD_LOCAL_REGISTERS = 2
private const val DEFERRED_URL_FIELD = "hxDeferredUrl"
private const val DEFERRED_SUBTITLE_FIELD = "hxDeferredSubtitle"
private const val REPLAYING_FIELD = "hxReplayingDeferredLoad"
private const val DEFERRED_EXTRA_FIELD_PREFIX = "hxDeferredExtra"
private val DEFERRED_FLAG_FIELDS = listOf(
    "hxDeferredForceReload",
    "hxDeferredLoop",
    "hxDeferredAutoplay",
    "hxDeferredRetryWithoutSubtitle",
)

@Suppress("unused")
val loadVideosOnTapPatch = patch(
    name = "Load videos on tap",
    description = "Loads feed videos only after a tap when Autoplay is set to Off in the app's settings. " +
        "YouTube videos are not affected.",
) {
    compatibleWith(AppCompatibilities.PUBLIC)

    execute {
        val load = PlayerLoadFingerprint.match()
        val loadImplementation = checkNotNull(load.method.implementation) { "${descriptor(load.method)} has no body" }
        if (loadImplementation.registerCount - load.method.numberOfParameterRegisters < 1) {
            throw PatchException("${descriptor(load.method)} has no local register for the injected result")
        }
        val extraParameters = load.method.parameterTypes.drop(PLAYER_LOAD_PARAMETERS.size).map { it.toString() }
        if (extraParameters.any { it.length == 1 }) {
            throw PatchException("${descriptor(load.method)} has a primitive parameter after the known ones")
        }
        val togglePlayback = PlayerTogglePlaybackFingerprint.method
        val autoplayAllowed = AutoplayAllowedFingerprint.method

        val player = mutableClassDefBy(load.classDef)
        val playerType = player.type
        listOf(DEFERRED_URL_FIELD to STRING_TYPE, DEFERRED_SUBTITLE_FIELD to STRING_TYPE, REPLAYING_FIELD to "Z")
            .plus(DEFERRED_FLAG_FIELDS.map { it to "Z" })
            .plus(extraParameters.mapIndexed { index, type -> "$DEFERRED_EXTRA_FIELD_PREFIX$index" to type })
            .forEach { (name, type) ->
                player.fields.add(ImmutableField(playerType, name, type, AccessFlags.PUBLIC.value, null, null, null).toMutable())
            }
        val urlField = "$playerType->$DEFERRED_URL_FIELD:$STRING_TYPE"
        val subtitleField = "$playerType->$DEFERRED_SUBTITLE_FIELD:$STRING_TYPE"
        val replayingField = "$playerType->$REPLAYING_FIELD:Z"
        val (forceReloadField, loopField, autoplayField, retryWithoutSubtitleField) = DEFERRED_FLAG_FIELDS.map { "$playerType->$it:Z" }
        val extraFields = extraParameters.mapIndexed { index, type -> "$playerType->$DEFERRED_EXTRA_FIELD_PREFIX$index:$type" }
        val lastParameter = PLAYER_LOAD_PARAMETERS.size + extraParameters.size
        val storeExtras = extraFields.mapIndexed { index, field ->
            "iput-object p${PLAYER_LOAD_PARAMETERS.size + 1 + index}, p0, $field"
        }.joinToString("\n")
        val readExtras = extraFields.mapIndexed { index, field ->
            "iget-object v${PLAYER_LOAD_PARAMETERS.size + 1 + index}, p0, $field"
        }.joinToString("\n")
        val clearExtras = extraFields.joinToString("\n") { "iput-object v0, p0, $it" }

        val deferLoad = player.addStaticMethod(
            DEFER_LOAD_METHOD,
            listOf(playerType) + PLAYER_LOAD_PARAMETERS + extraParameters,
            "Z",
            lastParameter + 1 + DEFER_LOAD_LOCAL_REGISTERS,
            """
                iget-boolean v0, p0, $replayingField
                if-nez v0, :load
                if-eqz p1, :load
                invoke-static {}, ${descriptor(autoplayAllowed)}
                move-result v0
                if-nez v0, :load
                const-string v0, "youtube.com"
                invoke-virtual {p1, v0}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
                move-result v0
                if-nez v0, :load
                iput-object p1, p0, $urlField
                iput-object p2, p0, $subtitleField
                iput-boolean p3, p0, $forceReloadField
                iput-boolean p4, p0, $loopField
                iput-boolean p5, p0, $autoplayField
                iput-boolean p6, p0, $retryWithoutSubtitleField
                $storeExtras
                const/4 v0, 0x1
                return v0
                :load
                const/4 v0, 0x0
                iput-object v0, p0, $urlField
                return v0
            """,
        )

        val loadDeferred = player.addStaticMethod(
            LOAD_DEFERRED_METHOD,
            listOf(playerType),
            "V",
            lastParameter + 2,
            """
                iget-object v1, p0, $urlField
                if-eqz v1, :done
                iget-object v2, p0, $subtitleField
                iget-boolean v3, p0, $forceReloadField
                iget-boolean v4, p0, $loopField
                iget-boolean v5, p0, $autoplayField
                iget-boolean v6, p0, $retryWithoutSubtitleField
                $readExtras
                const/4 v0, 0x0
                iput-object v0, p0, $urlField
                iput-object v0, p0, $subtitleField
                $clearExtras
                const/4 v0, 0x1
                iput-boolean v0, p0, $replayingField
                move-object v0, p0
                invoke-virtual/range {v0 .. v$lastParameter}, ${descriptor(load.method)}
                const/4 v0, 0x0
                iput-boolean v0, p0, $replayingField
                :done
                return-void
            """,
        )

        load.method.addInstructions(
            0,
            """
                invoke-static/range {p0 .. p$lastParameter}, $deferLoad
                move-result v0
                if-eqz v0, :load
                const/4 v0, 0x0
                return v0
            """,
            ExternalLabel("load", load.method.getInstruction(0)),
        )

        togglePlayback.addInstructions(0, "invoke-static {p0}, $loadDeferred")
    }
}
