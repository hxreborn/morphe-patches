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
package hx.loopback;

import java.io.IOException;

import hx.dash.CdnFile;
import hx.dash.CdnRelay;
import hx.dash.DashFile;

public interface DashFileSource {

    DashFile open(String subjectId, int season, int episode, int height, String origin, long originSize,
            String resourceId, boolean fromStart) throws IOException;

    CdnFile openCdnFile(String subjectId, int season, int episode, String fileName, long start, boolean download)
            throws IOException;

    boolean relaysDownloads();

    CdnRelay openCdnRelay(String subjectId, int season, int episode, String fileName, String range, boolean fromStart)
            throws IOException;

}
