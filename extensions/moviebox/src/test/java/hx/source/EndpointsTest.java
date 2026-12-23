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

import org.assertj.core.api.Assertions;
import org.junit.Test;

public final class EndpointsTest {

    private static final String API = "/wefeed-mobile-bff/subject-api/";

    @Test
    public void matchesResourceListsWithAnyOrNoVersion() {
        Assertions.assertThat(Endpoints.isResourceList(API + "resource")).isTrue();
        Assertions.assertThat(Endpoints.isResourceList(API + "resource/v1")).isTrue();
        Assertions.assertThat(Endpoints.isResourceList(API + "resource/v2")).isTrue();
        Assertions.assertThat(Endpoints.isResourceList(API + "resource/v3")).isTrue();
        Assertions.assertThat(Endpoints.isResourceList(API + "resource/v10/")).isTrue();
        Assertions.assertThat(Endpoints.isResourceList("/api/wefeed-mobile-bff/subject-api/resource/v10")).isTrue();
    }

    @Test
    public void leavesOtherResourceEndpointsOutOfResourceLists() {
        Assertions.assertThat(Endpoints.isResourceList(API + "resource-position")).isFalse();
        Assertions.assertThat(Endpoints.isResourceList(API + "resource-position/v2")).isFalse();
        Assertions.assertThat(Endpoints.isResourceList(API + "resource/v2/detail")).isFalse();
        Assertions.assertThat(Endpoints.isResourceList(API + "resources")).isFalse();
        Assertions.assertThat(Endpoints.isResourceList(API + "resource/v2.1")).isFalse();
        Assertions.assertThat(Endpoints.isResourceList(API + "resource//v2")).isFalse();
        Assertions.assertThat(Endpoints.isResourceList("/api//wefeed-mobile-bff/subject-api/resource/v2")).isFalse();
        Assertions.assertThat(Endpoints.isResourceList("/other/subject-api/resource/v2")).isFalse();
        Assertions.assertThat(Endpoints.isResourceList("/wefeed-mobile-bff/subject-api-test/resource/v2")).isFalse();
        Assertions.assertThat(Endpoints.isResourceList(API + "RESOURCE/v2")).isFalse();
        Assertions.assertThat(Endpoints.isResourceList(API + "resource%2Fv2")).isFalse();
        Assertions.assertThat(Endpoints.isResourceList("https://subject-api/resource/v2")).isFalse();
        Assertions.assertThat(Endpoints.isResourceList("/other?next=" + API + "resource/v2")).isFalse();
    }

    @Test
    public void matchesOnlyTheUnversionedResourceListAsLegacy() {
        Assertions.assertThat(Endpoints.isLegacyResourceList(API + "resource")).isTrue();
        Assertions.assertThat(Endpoints.isLegacyResourceList(API + "resource/v2")).isFalse();
        Assertions.assertThat(Endpoints.isLegacyResourceList(API + "resource-position")).isFalse();
    }

    @Test
    public void matchesResourcePositionsWithAnyOrNoVersion() {
        Assertions.assertThat(Endpoints.isResourcePosition(API + "resource-position")).isTrue();
        Assertions.assertThat(Endpoints.isResourcePosition(API + "resource-position/v2")).isTrue();
        Assertions.assertThat(Endpoints.isResourcePosition(API + "resource-position/v3")).isTrue();
        Assertions.assertThat(Endpoints.isResourcePosition(API + "resource-position/v10/")).isTrue();
        Assertions.assertThat(Endpoints.isResourcePosition(API + "resource/v2")).isFalse();
        Assertions.assertThat(Endpoints.isResourcePosition(API + "resource-position/v2.1")).isFalse();
        Assertions.assertThat(Endpoints.isResourcePosition(API + "resource%2Dposition/v2")).isFalse();
    }

    @Test
    public void matchesPlayInfoWithAnyOrNoVersion() {
        Assertions.assertThat(Endpoints.isPlayInfo(API + "play-info")).isTrue();
        Assertions.assertThat(Endpoints.isPlayInfo(API + "play-info/v2")).isTrue();
        Assertions.assertThat(Endpoints.isPlayInfo(API + "play-info/v3")).isTrue();
        Assertions.assertThat(Endpoints.isPlayInfo(API + "play-info/v10/")).isTrue();
        Assertions.assertThat(Endpoints.isPlayInfo(API + "play-info-extra")).isFalse();
        Assertions.assertThat(Endpoints.isPlayInfo(API + "play-info-ext/v2")).isFalse();
        Assertions.assertThat(Endpoints.isPlayInfo(API + "play-info/v2.1")).isFalse();
        Assertions.assertThat(Endpoints.isPlayInfo(API + "play-info//v2")).isFalse();
        Assertions.assertThat(Endpoints.isPlayInfo(API + "PLAY-INFO/v2")).isFalse();
        Assertions.assertThat(Endpoints.isPlayInfo(API + "play%2Dinfo/v2")).isFalse();
    }

    @Test
    public void limitsStreamsAndLinkListsByLocation() {
        Assertions.assertThat(Endpoints.limitsStreamsByLocation(API + "play-info/v3")).isTrue();
        Assertions.assertThat(Endpoints.limitsStreamsByLocation(API + "resource/v3")).isTrue();
        Assertions.assertThat(Endpoints.limitsStreamsByLocation(API + "resource-position/v3")).isTrue();
        Assertions.assertThat(Endpoints.limitsStreamsByLocation(API + "bottom-tab")).isFalse();
        Assertions.assertThat(Endpoints.listsResourceLinks(API + "play-info/v2")).isFalse();
    }

    @Test
    public void issuesLinksFromStreamAndUserUploadEndpoints() {
        Assertions.assertThat(Endpoints.issuesLinks(API + "play-info/v2")).isTrue();
        Assertions.assertThat(Endpoints.issuesLinks(API + "resource/v2")).isTrue();
        Assertions.assertThat(Endpoints.issuesLinks("/" + Endpoints.UPLOAD_OF_SUBJECT)).isTrue();
        Assertions.assertThat(Endpoints.issuesLinks("/" + Endpoints.UPLOAD_DOWNLOADS)).isTrue();
        Assertions.assertThat(Endpoints.issuesLinks("/" + Endpoints.UPLOAD_COLLECTION_DOWNLOADS)).isTrue();
        Assertions.assertThat(Endpoints.issuesLinks("/" + Endpoints.SUBJECT)).isFalse();
        Assertions.assertThat(Endpoints.issuesLinks("/" + Endpoints.OPERATING_PAGE)).isFalse();
    }

}
