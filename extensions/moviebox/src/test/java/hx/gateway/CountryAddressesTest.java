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

import org.assertj.core.api.Assertions;
import org.junit.Test;

public final class CountryAddressesTest {

    private static final String NETHERLANDS_NETWORK = "145.112.0.";

    private static final int LAST_HOST = 254;

    @Test
    public void picksAHostInsideTheCountryNetwork() {
        // when
        String address = CountryAddresses.addressIn("NL");

        // then
        Assertions.assertThat(address).startsWith(NETHERLANDS_NETWORK);
        Assertions.assertThat(Integer.parseInt(address.substring(NETHERLANDS_NETWORK.length())))
            .isBetween(1, LAST_HOST);
    }

    @Test
    public void usesOneHostForEveryCountry() {
        // when
        String netherlands = CountryAddresses.addressIn("NL");
        String india = CountryAddresses.addressIn("IN");

        // then
        Assertions.assertThat(hostOf(netherlands)).isEqualTo(hostOf(india));
    }

    @Test
    public void hasNoAddressForAnUnknownCode() {
        // when
        String address = CountryAddresses.addressIn("N/A");

        // then
        Assertions.assertThat(address).isNull();
    }

    @Test
    public void offersOnlyCountriesWithACatalog() {
        Assertions.assertThat(CountryAddresses.countriesWithCatalog())
            .contains("IN", "BR")
            .doesNotContain("US", "GB", "BN");
    }

    private static String hostOf(String address) {
        return address.substring(address.lastIndexOf('.') + 1);
    }

}
