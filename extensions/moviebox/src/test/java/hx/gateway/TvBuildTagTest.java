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

import java.nio.charset.StandardCharsets;

import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public final class TvBuildTagTest {

    private static final byte[] STOCK_CERTIFICATE = "stock-certificate".getBytes(StandardCharsets.UTF_8);

    private static final byte[] OTHER_CERTIFICATE = "other-certificate".getBytes(StandardCharsets.UTF_8);

    @Test
    public void acceptsATagOfTheStockCertificate() {
        Assertions.assertThat(TvBuildTag.isSignedWith(STOCK_CERTIFICATE, tagOf(STOCK_CERTIFICATE))).isTrue();
    }

    @Test
    public void rejectsATagOfAnotherCertificate() {
        Assertions.assertThat(TvBuildTag.isSignedWith(STOCK_CERTIFICATE, tagOf(OTHER_CERTIFICATE))).isFalse();
    }

    @Test
    public void rejectsAMissingOrUnreadableTag() {
        Assertions.assertThat(TvBuildTag.isSignedWith(STOCK_CERTIFICATE, null)).isFalse();
        Assertions.assertThat(TvBuildTag.isSignedWith(STOCK_CERTIFICATE, "")).isFalse();
        Assertions.assertThat(TvBuildTag.isSignedWith(STOCK_CERTIFICATE, "1700000000")).isFalse();
    }

    @Test
    public void dropsTheSavedTagWithoutAPackagedCertificate() {
        Assertions.assertThat(TvBuildTag.keepStockTag(tagOf(OTHER_CERTIFICATE))).isEmpty();
        Assertions.assertThat(TvBuildTag.create()).isNull();
    }

    private static String tagOf(byte[] certificate) {
        return BuildTag.fromCertificate(certificate, BuildTagFormat.MICROS_WITH_NONCE).next();
    }

}
