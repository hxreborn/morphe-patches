/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.movieboxtv.misc.downloads

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.resource.PublicXmlManager
import app.morphe.patches.moviebox.shared.viewId
import app.morphe.patches.movieboxtv.misc.quality.fixQualitySelectionPatch
import app.morphe.patches.movieboxtv.misc.response.rewriteResponses
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.movieboxtvDownloadVideosExtensionPatch
import app.morphe.patches.shared.misc.smali.argumentRegister
import app.morphe.util.ResourceGroup
import app.morphe.util.adoptChild
import app.morphe.util.copyResources
import app.morphe.util.findElementByAttributeValueOrThrow
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val EXTENSION_CLASS = "Lhx/downloads/TvDownloads;"
private const val DOWNLOAD_SERVICE = "app.hxreborn.extension.movieboxtv.downloads.DownloadService"
private const val BUTTON_ID = "hx_moviebox_download"
private const val DOWNLOAD_ICON = "hx_moviebox_ic_download"
private const val DOWNLOAD_LABEL = "@string/download_movie"

@Suppress("unused")
val downloadVideosPatch = patch(
    name = "Download videos",
    description = "Adds a Download button to the page of a movie or episode. It saves the chosen quality to Movies/MovieBox.",
) {
    compatibleWith(AppCompatibilities.MOVIEBOX_TV)
    dependsOn(fixQualitySelectionPatch, movieboxtvDownloadVideosExtensionPatch)

    execute {
        copyResources("moviebox", ResourceGroup("drawable", "$DOWNLOAD_ICON.xml"))
        document("AndroidManifest.xml").use { it.declareDownloadService() }
        addButtonBesideFullScreen()
        val buttonId = PublicXmlManager(resourceFile("res/values/public.xml")).use { publicIds ->
            publicIds.createPublicId("id", BUTTON_ID)
            publicIds.getDefinedIds().getValue("id" to BUTTON_ID)
        }
        rewriteResponses(EXTENSION_CLASS)

        val playInfoRequest = PlayInfoRequestFingerprint.instructionMatches.single()
        val (subjectId, season, episode) = (1..3).map { playInfoRequest.instruction.argumentRegister(it) }
        PlayInfoRequestFingerprint.method.addInstruction(
            playInfoRequest.index,
            "invoke-static { v$subjectId, v$season, v$episode }, " +
                "$EXTENSION_CLASS->setShownVideo(Ljava/lang/String;Ljava/lang/Integer;Ljava/lang/Integer;)V",
        )

        val playButtonFocus = DetailButtonsFingerprint.instructionMatches.last()
        val playButton = playButtonFocus.instruction.argumentRegister(0)
        DetailButtonsFingerprint.method.addInstructions(
            playButtonFocus.index + 1,
            """
                const t0, $buttonId
                const t1, ${viewId("tvTitle")}
                invoke-static { v$playButton, t0, t1 }, $EXTENSION_CLASS->bindButton(Landroid/view/View;II)V
            """,
        )
    }
}

private fun Document.declareDownloadService() {
    documentElement.adoptChild("uses-permission") {
        setAttribute("android:name", "android.permission.FOREGROUND_SERVICE_DATA_SYNC")
    }
    getElementsByTagName("application").item(0).adoptChild("service") {
        setAttribute("android:name", DOWNLOAD_SERVICE)
        setAttribute("android:exported", "false")
        setAttribute("android:foregroundServiceType", "dataSync")
    }
}

private fun addButtonBesideFullScreen() = document("res/layout/fragment_detail.xml").use { layout ->
    val playButton = layout.getElementsByTagName("LinearLayout")
        .findElementByAttributeValueOrThrow("android:id", "@id/btnPlayFullScreen")
    val row = layout.createElement("LinearLayout").apply {
        setAttribute("android:layout_width", "match_parent")
        setAttribute("android:layout_height", "wrap_content")
    }
    playButton.parentNode.replaceChild(row, playButton)
    playButton.setAttribute("android:layout_width", "0.0dp")
    playButton.setAttribute("android:layout_weight", "1")
    val downloadButton = (playButton.cloneNode(true) as Element).apply {
        setAttribute("android:id", "@+id/$BUTTON_ID")
        setAttribute("android:layout_marginStart", "12.0dp")
        setAttribute("android:contentDescription", DOWNLOAD_LABEL)
    }
    val content = downloadButton.getElementsByTagName("*")
    content.findElementByAttributeValueOrThrow("android:id", "@id/ivPlayFullScreen").apply {
        removeAttribute("android:id")
        setAttribute("android:src", "@drawable/$DOWNLOAD_ICON")
        setAttribute("android:contentDescription", DOWNLOAD_LABEL)
    }
    content.findElementByAttributeValueOrThrow("android:id", "@id/tvPlayFullScreen").apply {
        setAttribute("android:id", "@android:id/text1")
        setAttribute("android:text", DOWNLOAD_LABEL)
    }
    row.appendChild(playButton)
    row.appendChild(downloadButton)
}
