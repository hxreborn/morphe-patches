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

import hx.gateway.GuestAccount;
import hx.util.Reflect;

public final class AppGuestAccount implements GuestAccount {

    private final ClassLoader loader;

    private final HostConfig hostConfig;

    public AppGuestAccount(ClassLoader loader, HostConfig hostConfig) {
        this.loader = loader;
        this.hostConfig = hostConfig;
    }

    @Override
    public String guestToken() throws ReflectiveOperationException {
        Object user = Reflect.call(loginProvider(), this.hostConfig.currentUserMethod());
        boolean guest = user != null && (Integer) Reflect.call(user, "getUserType") == USER_TYPE;
        return guest ? (String) Reflect.call(user, "getToken") : null;
    }

    @Override
    public void replaceWith(Object loginResponse) throws ReflectiveOperationException {
        Object provider = loginProvider();
        Class<?> userClass = provider.getClass().getMethod(this.hostConfig.currentUserMethod()).getReturnType();
        Reflect.call(provider, this.hostConfig.saveUserMethod(), new Class<?>[] { userClass }, (Object) null);
        Reflect.call(provider, this.hostConfig.acceptResponseMethod(), new Class<?>[] { loginResponse.getClass() },
                loginResponse);
    }

    private Object loginProvider() throws ReflectiveOperationException {
        Object provider = Reflect.lazySingleton(Class.forName(this.hostConfig.loginProvider(), false, this.loader));
        if (provider == null) {
            throw new ReflectiveOperationException("no login provider");
        }
        return provider;
    }

}
