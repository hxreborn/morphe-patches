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
package hx.subtitles;

import java.io.IOException;
import java.io.InputStream;

import hx.platform.AssetConfig;

final class SubtitlesOffConfig {

    static final String ASSET = "hx_subtitles_off";

    final int panelId;

    final String managerHolderClass;

    final String listenerClass;

    final String shownMethod;

    final String switchMethod;

    private SubtitlesOffConfig(AssetConfig config) throws IOException {
        this.panelId = config.requireId("panel_id");
        this.managerHolderClass = config.require("manager_holder_class");
        this.listenerClass = config.require("listener_class");
        this.shownMethod = config.require("shown_method");
        this.switchMethod = config.require("switch_method");
    }

    static SubtitlesOffConfig parse(InputStream asset) throws IOException {
        return new SubtitlesOffConfig(AssetConfig.parse(ASSET, asset));
    }

}
