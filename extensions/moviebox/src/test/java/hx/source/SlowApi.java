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
package hx.source;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

final class SlowApi implements MobileApi {

    private static final long DELAY_S = 30L;

    private final MobileApi api;

    private final String slowText;

    SlowApi(MobileApi api, String slowText) {
        this.api = api;
        this.slowText = slowText;
    }

    @Override
    public String url(String pathAndQuery) {
        return this.api.url(pathAndQuery);
    }

    @Override
    public String get(String url) throws IOException {
        if (url.contains(this.slowText)) {
            try {
                TimeUnit.SECONDS.sleep(DELAY_S);
            } catch (InterruptedException ex) {
                throw new IOException(ex);
            }
        }
        return this.api.get(url);
    }

}
