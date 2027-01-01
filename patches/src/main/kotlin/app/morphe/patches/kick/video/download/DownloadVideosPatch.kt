/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.kick.video.download

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.kick.audio.EXO_PLAYER_CLASS
import app.morphe.patches.kick.audio.MEDIA_PLAYER_CLASS
import app.morphe.patches.kick.misc.settings.markPatchApplied
import app.morphe.patches.kick.misc.settings.openLinksWith
import app.morphe.patches.kick.misc.settings.patchesSettingsPatch
import app.morphe.patches.kick.video.quality.VIDEO_PLAYER_CLASS
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.kickDownloadVideosExtensionPatch
import app.morphe.patches.shared.misc.hermes.replaceHermesBundle
import app.morphe.patches.shared.misc.requireStandardInstall
import app.morphe.patches.shared.misc.smali.makePublic
import app.morphe.patches.shared.misc.smali.replaceStub
import app.morphe.util.adoptChild
import org.w3c.dom.Document

private const val DOWNLOAD_SERVICE = "app.hxreborn.extension.kick.download.DownloadService"
private const val DOWNLOAD_ROW_CLASS = "Lapp/hxreborn/extension/kick/download/DownloadRow;"
private const val HOST_VIDEO_CLASS = "Lapp/hxreborn/extension/kick/download/HostVideo;"
private const val VIDEO_MANAGER_CLASS = "Lcom/kick/mobile/playerv3/managers/VideoManager;"
private const val PLAYERS_FIELD = "videoPlayersToVideoViews"
private const val MEDIA_ITEM_CLASS = "Landroidx/media3/common/MediaItem;"
private const val LOCAL_CONFIGURATION_CLASS = "Landroidx/media3/common/MediaItem\$LocalConfiguration;"
private const val MEDIA_METADATA_CLASS = "Landroidx/media3/common/MediaMetadata;"
private const val TRACK_SELECTION_CLASS = "Landroidx/media3/common/TrackSelectionParameters;"

private const val LOAD_PLAYER = """
    check-cast p0, $VIDEO_PLAYER_CLASS
    invoke-virtual { p0 }, $VIDEO_PLAYER_CLASS->getPlayer()$EXO_PLAYER_CLASS
    move-result-object p0
"""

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

private fun connectHostVideo() = mutableClassDefBy(HOST_VIDEO_CLASS).apply {
    mutableClassDefBy(VIDEO_MANAGER_CLASS).fields.single { it.name == PLAYERS_FIELD }.makePublic()
    replaceStub(
        "players",
        1,
        """
            sget-object v0, $VIDEO_MANAGER_CLASS->$PLAYERS_FIELD:Ljava/util/Map;
            invoke-interface { v0 }, Ljava/util/Map;->keySet()Ljava/util/Set;
            move-result-object v0
            return-object v0
        """,
    )
    replaceStub(
        "playerId",
        1,
        """
            check-cast p0, $VIDEO_PLAYER_CLASS
            invoke-virtual { p0 }, $VIDEO_PLAYER_CLASS->getPlayerId()Ljava/lang/String;
            move-result-object p0
            return-object p0
        """,
    )
    replaceStub(
        "url",
        1,
        """
            $LOAD_PLAYER
            invoke-interface { p0 }, $MEDIA_PLAYER_CLASS->getCurrentMediaItem()$MEDIA_ITEM_CLASS
            move-result-object p0
            if-eqz p0, :none
            iget-object p0, p0, $MEDIA_ITEM_CLASS->localConfiguration:$LOCAL_CONFIGURATION_CLASS
            if-eqz p0, :none
            iget-object p0, p0, $LOCAL_CONFIGURATION_CLASS->uri:Landroid/net/Uri;
            invoke-virtual { p0 }, Landroid/net/Uri;->toString()Ljava/lang/String;
            move-result-object p0
            return-object p0
            :none
            const/4 p0, 0x0
            return-object p0
        """,
    )
    replaceStub(
        "title",
        1,
        """
            $LOAD_PLAYER
            invoke-interface { p0 }, $MEDIA_PLAYER_CLASS->getMediaMetadata()$MEDIA_METADATA_CLASS
            move-result-object p0
            iget-object p0, p0, $MEDIA_METADATA_CLASS->title:Ljava/lang/CharSequence;
            return-object p0
        """,
    )
    replaceStub(
        "maxQuality",
        2,
        """
            $LOAD_PLAYER
            invoke-interface { p0 }, $MEDIA_PLAYER_CLASS->getTrackSelectionParameters()$TRACK_SELECTION_CLASS
            move-result-object p0
            iget v0, p0, $TRACK_SELECTION_CLASS->maxVideoWidth:I
            iget p0, p0, $TRACK_SELECTION_CLASS->maxVideoHeight:I
            invoke-static { v0, p0 }, Ljava/lang/Math;->min(II)I
            move-result p0
            return p0
        """,
    )
}

@Suppress("unused")
val downloadVideosPatch: Patch = patch(
    name = "Download videos",
    description = "Adds Download to the player settings of clips and past broadcasts. " +
        "Saves the video in the chosen quality to the Movies folder. " +
        "Disables over-the-air updates that would remove the change.",
) {
    compatibleWith(AppCompatibilities.KICK)
    availability(requireStandardInstall)
    dependsOn(patchesSettingsPatch, kickDownloadVideosExtensionPatch)

    execute {
        markPatchApplied("downloadVideos", downloadVideosPatch)
        document("AndroidManifest.xml").use { it.declareDownloadService() }
        replaceHermesBundle(::addDownloadRow)
        connectHostVideo()
        openLinksWith("$DOWNLOAD_ROW_CLASS->open")
    }
}
