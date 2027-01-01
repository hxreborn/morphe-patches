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
package hx.util;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

public final class Reflect {

    private static final String LAZY = "kotlin.Lazy";

    private Reflect() {
    }

    public static Object lazySingleton(Class<?> owner) throws ReflectiveOperationException {
        for (Field field : owner.getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers()) && LAZY.equals(field.getType().getName())) {
                field.setAccessible(true);
                Object lazy = field.get(null);
                return (lazy != null) ? call(lazy, "getValue") : null;
            }
        }
        return null;
    }

    public static Field staticField(Class<?> owner, Class<?> type) throws NoSuchFieldException {
        for (Field field : owner.getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers()) && type.isAssignableFrom(field.getType())) {
                field.setAccessible(true);
                return field;
            }
        }
        throw new NoSuchFieldException(owner.getName() + " has no static " + type.getName());
    }

    public static Object call(Object target, String method) throws ReflectiveOperationException {
        return target.getClass().getMethod(method).invoke(target);
    }

    public static Object call(Object target, String method, Class<?>[] types, Object... args)
            throws ReflectiveOperationException {
        return target.getClass().getMethod(method, types).invoke(target, args);
    }

    public static Object field(Object target, String name) throws ReflectiveOperationException {
        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(target);
    }

    public static Object fieldOfType(Object target, String type) throws ReflectiveOperationException {
        for (Field field : target.getClass().getDeclaredFields()) {
            if (type.equals(field.getType().getName())) {
                field.setAccessible(true);
                return field.get(target);
            }
        }
        throw new NoSuchFieldException(target.getClass().getName() + " has no " + type);
    }

    public static Object callDeclared(Object target, String name) throws ReflectiveOperationException {
        Method method = target.getClass().getDeclaredMethod(name);
        method.setAccessible(true);
        return method.invoke(target);
    }

    public static <T> T field(Object target, String name, Class<T> type) throws ReflectiveOperationException {
        return as(field(target, name), type);
    }

    public static <T> T callDeclared(Object target, String name, Class<T> type) throws ReflectiveOperationException {
        return as(callDeclared(target, name), type);
    }

    public static <T> T as(Object value, Class<T> type) throws ReflectiveOperationException {
        if (value != null && !type.isInstance(value)) {
            throw new ReflectiveOperationException(
                    "expected " + type.getName() + ", found " + value.getClass().getName());
        }
        return type.cast(value);
    }

}
