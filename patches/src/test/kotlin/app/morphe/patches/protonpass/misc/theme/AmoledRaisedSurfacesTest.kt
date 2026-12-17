/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonpass.misc.theme

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patches.idlefish.body
import app.morphe.patches.idlefish.patchedClasses
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import kotlin.test.Test
import kotlin.test.assertEquals

private const val PALETTE = "Lfixture/PassPalette;"
private const val COLORS = "Lfixture/PassColors;"
private const val THEME = "Lfixture/PassTheme;"
private const val COLOR_ROLES = 68
private const val LAST_REGISTER = 1 + COLOR_ROLES * 2 + 1
private const val TRANSFORM_NAME = "transformPackedRaisedSurface"
private const val TRANSFORM = "Lfixture/AmoledTheme;->$TRANSFORM_NAME(J)J"
private val CONSTRUCTOR = "<init>(${"J".repeat(COLOR_ROLES)}Ljava/lang/Object;Ljava/lang/Object;)V"

private val PALETTE_COLORS = mapOf(
    "inputBackgroundNorm" to (36 to 0xFF222230L),
    "inputBackgroundStrong" to (37 to 0xFF282839L),
    "backgroundWeak" to (42 to 0xFF1F1F31L),
    "backgroundMedium" to (43 to 0xFF302D45L),
    "bottomBarBackground" to (63 to 0xFF13131DL),
    "bottomSheetBackground" to (64 to 0xFF1F1F31L),
)

private fun roleRegister(role: Int) = 1 + role * 2

private val paletteFields = PALETTE_COLORS.keys.joinToString("\n") { ".field public static $it:J" }

private val paletteAssignments = PALETTE_COLORS.entries.joinToString("\n") { (name, roleColor) ->
    """
    const-wide v0, ${roleColor.second}L
    invoke-static {v0, v1}, Landroidx/compose/ui/graphics/ColorKt;->Color(J)J
    move-result-wide v0
    sput-wide v0, $PALETTE->$name:J
    """
}

private val paletteReads = PALETTE_COLORS.entries.joinToString("\n") { (name, roleColor) ->
    "sget-wide v${roleRegister(roleColor.first)}, $PALETTE->$name:J"
}

private val paletteSmali = """
    .class public final $PALETTE
    .super Ljava/lang/Object;
    $paletteFields

    .method static constructor <clinit>()V
        .registers 2
        $paletteAssignments
        return-void
    .end method
"""

private val colorsSmali = """
    .class public final $COLORS
    .super Ljava/lang/Object;

    .method public constructor $CONSTRUCTOR
        .registers ${LAST_REGISTER + 1}
        return-void
    .end method
"""

private val themeSmali = """
    .class public final $THEME
    .super Ljava/lang/Object;
    .field public static DARK:$COLORS

    .method static constructor <clinit>()V
        .registers ${LAST_REGISTER + 1}
        new-instance v0, $COLORS
        $paletteReads
        const/16 v${LAST_REGISTER - 1}, 0x0
        const/16 v$LAST_REGISTER, 0x0
        invoke-direct/range {v0 .. v$LAST_REGISTER}, $COLORS->$CONSTRUCTOR
        sput-object v0, $THEME->DARK:$COLORS
        return-void
    .end method
"""

class AmoledRaisedSurfacesTest {

    @Test
    fun dimsCardsBarsAndSheetsOfTheDarkPassColors() {
        val raisedSurfaces = patch {
            execute { PassColorsInitializerFingerprint.method.transformPassColors(DARK_RAISED_SURFACE_ROLES, TRANSFORM) }
        }

        val initializer = patchedClasses(raisedSurfaces, listOf(paletteSmali, colorsSmali, themeSmali))
            .single { it.type == THEME }.methods.single { it.name == "<clinit>" }
        val dimmedRegisters = initializer.body()
            .filter { it.opcode == Opcode.INVOKE_STATIC_RANGE }
            .filter { it.getReference<MethodReference>()?.name == TRANSFORM_NAME }
            .map { (it as RegisterRangeInstruction).startRegister }
            .toSet()

        assertEquals(PALETTE_COLORS.values.map { roleRegister(it.first) }.toSet(), dimmedRegisters)
    }
}
