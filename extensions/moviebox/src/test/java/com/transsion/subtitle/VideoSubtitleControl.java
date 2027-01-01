/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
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
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to
 * this code.
 */
package com.transsion.subtitle;

import com.transsion.baselib.db.download.DownloadBean;

public final class VideoSubtitleControl {

    private DownloadBean video;

    private boolean turnedOn;

    public void play(String subtitleResId) {
        this.video = new DownloadBean(subtitleResId);
        this.turnedOn = true;
    }

    public void turnOn() {
        this.turnedOn = true;
    }

    public boolean isTurnedOn() {
        return this.turnedOn && this.video != null;
    }

    public Object listener() {
        return new Runnable() {
            @Override
            public void run() {
                turn(true);
            }
        };
    }

    private void turn(boolean on) {
        this.turnedOn = on;
    }

}
