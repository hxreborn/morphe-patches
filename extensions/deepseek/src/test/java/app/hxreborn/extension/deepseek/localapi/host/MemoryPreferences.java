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
package app.hxreborn.extension.deepseek.localapi.host;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import android.content.SharedPreferences;

final class MemoryPreferences implements InvocationHandler {

    private final Map<String, String> values = new ConcurrentHashMap<>();

    private MemoryPreferences() {
    }

    static SharedPreferences create() {
        return (SharedPreferences) Proxy.newProxyInstance(MemoryPreferences.class.getClassLoader(),
                new Class<?>[] { SharedPreferences.class, SharedPreferences.Editor.class }, new MemoryPreferences());
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] arguments) {
        switch (method.getName()) {
            case "getString":
                String value = this.values.get((String) arguments[0]);
                return (value != null) ? value : arguments[1];
            case "putString":
                this.values.put((String) arguments[0], (String) arguments[1]);
                return proxy;
            case "edit":
                return proxy;
            case "commit":
                return true;
            default:
                throw new UnsupportedOperationException(method.getName());
        }
    }

}
