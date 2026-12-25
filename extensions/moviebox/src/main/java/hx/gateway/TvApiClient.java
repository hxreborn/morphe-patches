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
package hx.gateway;

import java.io.IOException;
import java.net.URL;

import hx.source.MobileApi;

public final class TvApiClient implements MobileApi {

    private static final String BASE_URL = "https://tv.aoneroom.com/";

    private static final String VISITOR_LOGIN = "/wefeed-tv-bff/user/visitor-login";

    private final GatewayClient gateway;

    private final String baseUrl;

    public TvApiClient(BuildTag buildTag) {
        this(new GatewayHeaders(ClientInfo.forTvApp(), buildTag), SigningKey.VALUE, BASE_URL);
    }

    TvApiClient(GatewayHeaders headers, byte[] signingKey, String baseUrl) {
        this.gateway = new GatewayClient(headers, signingKey, VISITOR_LOGIN);
        this.baseUrl = baseUrl;
    }

    @Override
    public String url(String pathAndQuery) {
        return this.baseUrl + pathAndQuery;
    }

    @Override
    public String get(String url) throws IOException {
        return this.gateway.get(new URL(url));
    }

}
