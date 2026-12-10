/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 *
 * Additional term under GPLv3 Section 7(b): When conveying this material
 * or modified versions, preserve this notice and credit hxreborn for this
 * material in any Appropriate Legal Notices displayed by works containing it.
 */
package app.hxreborn.extension.localsend.receive;

import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.app.PendingIntent;
import android.content.Intent;
import android.os.Build;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

import app.hxreborn.extension.localsend.PatchSettings;

@TargetApi(Build.VERSION_CODES.N)
public final class ReceiveTileService extends TileService {

    private static volatile ReceiveTileService listening;

    public static void refresh() {
        ReceiveTileService tile = listening;
        if (tile != null) {
            tile.render();
        }
    }

    @Override
    public void onStartListening() {
        listening = this;
        render();
    }

    @Override
    public void onStopListening() {
        listening = null;
    }

    @TargetApi(Build.VERSION_CODES.Q)
    private void render() {
        Tile tile = getQsTile();
        if (tile == null) {
            return;
        }
        ReceiveStrings strings = new ReceiveStrings(this);
        String detail;
        if (ReceiveService.isRunning()) {
            detail = strings.tileRunning(strings.clock(ReceiveService.endWallMs()));
            tile.setState(Tile.STATE_ACTIVE);
        } else if (PatchSettings.receiveInBackground(this)) {
            detail = strings.tileIdle(PatchSettings.sessionMinutes(this));
            tile.setState(Tile.STATE_INACTIVE);
        } else {
            detail = strings.tileOff();
            tile.setState(Tile.STATE_UNAVAILABLE);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.setLabel(strings.tileLabel());
            tile.setSubtitle(detail);
        } else {
            tile.setLabel(ReceiveService.isRunning() ? detail : strings.tileLabel());
        }
        tile.updateTile();
    }

    @Override
    public void onClick() {
        if (ReceiveService.isRunning()) {
            ReceiveService.stop(this);
        } else if (!PatchSettings.receiveInBackground(this)) {
            render();
        } else if (HostPresence.isAlive()) {
            ReceiveService.start(this);
        } else {
            openLauncher();
        }
    }

    @SuppressLint("StartActivityAndCollapseDeprecated")
    @SuppressWarnings("deprecation")
    private void openLauncher() {
        Intent launcher = new Intent(this, ReceiveLauncherActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startActivityAndCollapse(PendingIntent.getActivity(this, 0, launcher, PendingIntent.FLAG_IMMUTABLE));
        } else {
            startActivityAndCollapse(launcher);
        }
    }

}
