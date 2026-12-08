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
package hx.gateway;

import java.util.Arrays;
import java.util.Collections;

import org.assertj.core.api.Assertions;
import org.junit.Test;

public final class LinkProfilesTest {

    private long nowMs = 1000L;

    private final LinkProfiles profiles = new LinkProfiles(() -> this.nowMs);

    @Test
    public void triesTheWithheldAddressFirstAndEveryProfileInOrder() {
        // then
        Assertions.assertThat(this.profiles.attemptOrder()).containsExactly(LinkProfile.values());
    }

    @Test
    public void triesTheIssuingProfileFirstAndSkipsTheWithheldOnes() {
        // when
        this.profiles.recordLinks(LinkProfile.VIEWER_IN_NL, Collections.singletonList(LinkProfile.ADDRESS_WITHHELD));

        // then
        Assertions.assertThat(this.profiles.attemptOrder())
            .containsExactly(LinkProfile.VIEWER_IN_NL, LinkProfile.VIEWER_IN_DE, LinkProfile.VIEWER_IN_ES);
    }

    @Test
    public void triesAWithheldProfileAgainAfterTheCooldown() {
        // given
        this.profiles.recordLinks(LinkProfile.VIEWER_IN_DE,
                Arrays.asList(LinkProfile.ADDRESS_WITHHELD, LinkProfile.VIEWER_IN_NL));

        // when
        this.nowMs += LinkProfiles.GATED_COOLDOWN_MS;

        // then
        Assertions.assertThat(this.profiles.attemptOrder())
            .containsExactly(LinkProfile.VIEWER_IN_DE, LinkProfile.ADDRESS_WITHHELD, LinkProfile.VIEWER_IN_NL,
                    LinkProfile.VIEWER_IN_ES);
    }

    @Test
    public void triesOnlyThePreferredProfileWhileEveryProfileIsWithheld() {
        // when
        this.profiles.recordWithheldEverywhere(Arrays.asList(LinkProfile.values()));

        // then
        Assertions.assertThat(this.profiles.attemptOrder()).containsExactly(LinkProfile.ADDRESS_WITHHELD);
    }

    @Test
    public void triesEveryProfileAgainAfterTheCooldownWhenAllWereWithheld() {
        // given
        this.profiles.recordWithheldEverywhere(Arrays.asList(LinkProfile.values()));

        // when
        this.nowMs += LinkProfiles.GATED_COOLDOWN_MS;

        // then
        Assertions.assertThat(this.profiles.attemptOrder()).containsExactly(LinkProfile.values());
    }

    @Test
    public void keepsThePreferredProfileWhenItIssuesLinksAgain() {
        // given
        this.profiles.recordLinks(LinkProfile.VIEWER_IN_NL, Collections.singletonList(LinkProfile.ADDRESS_WITHHELD));

        // when
        this.profiles.recordLinks(LinkProfile.VIEWER_IN_NL, Collections.emptyList());

        // then
        Assertions.assertThat(this.profiles.preferred()).isEqualTo(LinkProfile.VIEWER_IN_NL);
    }

}
