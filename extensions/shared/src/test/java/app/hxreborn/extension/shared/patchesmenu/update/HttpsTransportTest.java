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
package app.hxreborn.extension.shared.patchesmenu.update;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ProxySelector;

import org.assertj.core.api.Assertions;
import org.junit.After;
import org.junit.Test;

public final class HttpsTransportTest {

    private final ProxySelector original = ProxySelector.getDefault();

    @After
    public void restoreTheProxySelector() {
        ProxySelector.setDefault(this.original);
    }

    @Test
    public void onlyTheFirstAddressOfEachFamilyIsTried() throws IOException {
        InetAddress[] addresses = { InetAddress.getByName("2001:db8::1"), InetAddress.getByName("2001:db8::2"),
                InetAddress.getByName("192.0.2.1"), InetAddress.getByName("192.0.2.2") };

        Assertions.assertThat(HttpsTransport.firstOfEachFamily(addresses)).containsExactly(addresses[0], addresses[2]);
    }

    @Test
    public void hostWithoutAProxySelectorIsAskedDirectly() {
        ProxySelector.setDefault(null);

        Assertions.assertThatThrownBy(() -> new HttpsTransport().post("https://127.0.0.1/", "q=text"))
            .isInstanceOf(IOException.class);
    }

}
