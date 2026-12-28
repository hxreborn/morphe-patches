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

import java.io.IOException;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import android.net.Uri;
import hx.util.Reflect;

public abstract class ChainInterceptor implements InvocationHandler {

    private static final long REFUSAL_PEEKED_BYTES = 1024;

    private final String description;

    private final String failureMessage;

    public ChainInterceptor(String description, String failureMessage) {
        this.description = description;
        this.failureMessage = failureMessage;
    }

    @Override
    public final Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        String name = method.getName();
        int count = (args != null) ? args.length : 0;
        if (count == 0 && "toString".equals(name)) {
            return this.description;
        }
        if (count == 0 && "hashCode".equals(name)) {
            return System.identityHashCode(proxy);
        }
        if (count == 1 && "equals".equals(name)) {
            return proxy == args[0];
        }
        if (count != 1) {
            return null;
        }
        return interceptAsIoFailure(args[0]);
    }

    protected abstract Object intercept(Object chain) throws Throwable;

    protected static Uri urlOf(Object request) throws ReflectiveOperationException {
        return Uri.parse(String.valueOf(Reflect.call(request, "url")));
    }

    protected static Object request(Object chain) throws ReflectiveOperationException {
        return Reflect.call(chain, "request");
    }

    protected static String path(Object request) throws ReflectiveOperationException {
        return (String) Reflect.call(Reflect.call(request, "url"), "encodedPath");
    }

    protected static Object proceed(Object chain, Object request) throws ReflectiveOperationException {
        return Reflect.call(chain, "proceed", new Class<?>[] { request.getClass() }, request);
    }

    protected static String header(Object request, String name) throws ReflectiveOperationException {
        return (String) Reflect.call(request, "header", new Class<?>[] { String.class }, name);
    }

    protected static void setHeader(Object builder, String name, String value) throws ReflectiveOperationException {
        Reflect.call(builder, "header", new Class<?>[] { String.class, String.class }, name, value);
    }

    protected static boolean isSuccessful(Object response) throws ReflectiveOperationException {
        return (Boolean) Reflect.call(response, "isSuccessful");
    }

    protected static boolean isRefusedWith(Object response, int code, String message)
            throws ReflectiveOperationException {
        if ((Integer) Reflect.call(response, "code") != code || Reflect.call(response, "body") == null) {
            return false;
        }
        Object peeked = Reflect.call(response, "peekBody", new Class<?>[] { long.class }, REFUSAL_PEEKED_BYTES);
        return ((String) Reflect.call(peeked, "string")).contains(message);
    }

    private Object interceptAsIoFailure(Object chain) throws IOException {
        try {
            return intercept(chain);
        } catch (InvocationTargetException ex) {
            throw asIoException((ex.getCause() != null) ? ex.getCause() : ex);
        } catch (Throwable ex) {
            throw asIoException(ex);
        }
    }

    private IOException asIoException(Throwable failure) {
        return (failure instanceof IOException) ? (IOException) failure : new IOException(this.failureMessage, failure);
    }

}
