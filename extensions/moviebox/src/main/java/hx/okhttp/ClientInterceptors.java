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
package hx.okhttp;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.List;

import hx.util.Reflect;

public final class ClientInterceptors {

    private static final String INTERCEPTOR = "okhttp3.Interceptor";

    private ClientInterceptors() {
    }

    public static Object proxy(ClassLoader loader, InvocationHandler handler) throws ClassNotFoundException {
        Class<?> interceptorClass = Class.forName(INTERCEPTOR, false, loader);
        return Proxy.newProxyInstance(loader, new Class<?>[] { interceptorClass }, handler);
    }

    public static Object addFirst(Object client, Object interceptor) throws ReflectiveOperationException {
        Object builder = Reflect.call(client, "newBuilder");
        insert(Reflect.call(builder, "interceptors"), 0, interceptor);
        return Reflect.call(builder, "build");
    }

    public static Object addBeforeTerminal(Object client, Object interceptor) throws ReflectiveOperationException {
        Object builder = Reflect.call(client, "newBuilder");
        Object interceptors = Reflect.call(builder, "interceptors");
        int terminal = (Integer) Reflect.call(interceptors, "size") - 1;
        insert(interceptors, Math.max(terminal, 0), interceptor);
        return Reflect.call(builder, "build");
    }

    public static Object onlyBeforeTerminal(Object client, Object interceptor) throws ReflectiveOperationException {
        Object builder = Reflect.call(client, "newBuilder");
        List<?> interceptors = (List<?>) Reflect.call(builder, "interceptors");
        interceptors.subList(0, Math.max(interceptors.size() - 1, 0)).clear();
        insert(interceptors, 0, interceptor);
        return Reflect.call(builder, "build");
    }

    private static void insert(Object interceptors, int index, Object interceptor) throws ReflectiveOperationException {
        Reflect.call(interceptors, "add", new Class<?>[] { int.class, Object.class }, index, interceptor);
    }

}
