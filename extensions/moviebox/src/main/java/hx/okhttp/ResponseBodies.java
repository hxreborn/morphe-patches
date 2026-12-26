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

import java.lang.reflect.Method;

import hx.util.Reflect;

public final class ResponseBodies {

    private static final String RESPONSE_BODY = "okhttp3.ResponseBody";

    private static final String MEDIA_TYPE = "okhttp3.MediaType";

    private final ClassLoader loader;

    public ResponseBodies(ClassLoader loader) {
        this.loader = loader;
    }

    public Object replace(Object response, Object body, byte[] payload) throws ReflectiveOperationException {
        Object newBody = create(Reflect.call(body, "contentType"), payload);
        Object builder = Reflect.call(response, "newBuilder");
        Class<?> bodyClass = Class.forName(RESPONSE_BODY, false, this.loader);
        Reflect.call(builder, "body", new Class<?>[] { bodyClass }, newBody);
        Reflect.call(builder, "removeHeader", new Class<?>[] { String.class }, "Content-Length");
        return Reflect.call(builder, "build");
    }

    private Object create(Object mediaType, byte[] bytes) throws ReflectiveOperationException {
        Class<?> bodyClass = Class.forName(RESPONSE_BODY, false, this.loader);
        Class<?> mediaTypeClass = Class.forName(MEDIA_TYPE, false, this.loader);
        for (Method create : bodyClass.getMethods()) {
            Class<?>[] parameters = create.getParameterTypes();
            if (!"create".equals(create.getName()) || parameters.length != 2) {
                continue;
            }
            if (parameters[0] == mediaTypeClass && parameters[1] == byte[].class) {
                return create.invoke(null, mediaType, bytes);
            }
            if (parameters[0] == byte[].class && parameters[1] == mediaTypeClass) {
                return create.invoke(null, bytes, mediaType);
            }
        }
        throw new IllegalStateException("no ResponseBody.create(byte[], MediaType) overload");
    }

}
