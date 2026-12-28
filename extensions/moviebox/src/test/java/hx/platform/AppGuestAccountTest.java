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
package hx.platform;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import hx.gateway.GuestAccount;
import kotlin.Lazy;
import kotlin.LazyKt;
import org.assertj.core.api.Assertions;
import org.junit.Before;
import org.junit.Test;

public final class AppGuestAccountTest {

    private static final String CONFIG = "network_manager=n\nshared_headers=s\nbuild_tag_format=MILLIS\n"
            + "login_provider=" + LoginProvider.class.getName()
            + "\nlogin_current_user=i\nlogin_save_user=c\nlogin_accept_response=h\n";

    private final LoginProvider provider = LoginProvider.SINGLETON.getValue();

    private GuestAccount account;

    @Before
    public void openAccount() throws IOException {
        this.account = new AppGuestAccount(getClass().getClassLoader(),
                HostConfig.parse(new ByteArrayInputStream(CONFIG.getBytes(StandardCharsets.UTF_8))));
        this.provider.calls.clear();
    }

    @Test
    public void readsTheTokenOfAGuest() throws ReflectiveOperationException {
        // given
        this.provider.user = new User(0);

        // when
        String token = this.account.guestToken();

        // then
        Assertions.assertThat(token).isEqualTo("token");
    }

    @Test
    public void readsNoTokenOfASignedInUser() throws ReflectiveOperationException {
        // given
        this.provider.user = new User(1);

        // when
        String token = this.account.guestToken();

        // then
        Assertions.assertThat(token).isNull();
    }

    @Test
    public void readsNoTokenWithoutAUser() throws ReflectiveOperationException {
        // given
        this.provider.user = null;

        // when
        String token = this.account.guestToken();

        // then
        Assertions.assertThat(token).isNull();
    }

    @Test
    public void clearsTheUserBeforeTheAppReadsTheLogin() throws ReflectiveOperationException {
        // given
        this.provider.user = new User(0);

        // when
        this.account.replaceWith("login response");

        // then
        Assertions.assertThat(this.provider.calls).containsExactly("save null", "accept login response");
    }

    public static final class User {

        private final int type;

        User(int type) {
            this.type = type;
        }

        public int getUserType() {
            return this.type;
        }

        public String getToken() {
            return "token";
        }

    }

    public static final class LoginProvider {

        static final Lazy<LoginProvider> SINGLETON = LazyKt.lazyOf(new LoginProvider());

        final List<String> calls = new ArrayList<>();

        private final Lazy<String> service = LazyKt.lazyOf("service");

        private User user;

        public User i() {
            return this.user;
        }

        public void c(User user) {
            this.calls.add("save " + user);
        }

        public void h(String response) {
            this.calls.add("accept " + response);
        }

    }

}
