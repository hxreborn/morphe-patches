/*
 * Copyright (C) 2026 hxreborn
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
 * Additional term under GPLv3 Section 7(b): When conveying this material
 * or modified versions, preserve this notice and credit hxreborn for this
 * material in any Appropriate Legal Notices displayed by works containing it.
 */
package hx.downloads;

final class DefaultDownloadKey {

    private final DefaultKeyNames names;

    DefaultDownloadKey(DefaultKeyNames names) {
        this.names = names;
    }

    byte[] read(ClassLoader hostLoader) throws ReflectiveOperationException {
        if (this.names == null) {
            throw new ClassNotFoundException("This MovieBox version has no download key holder");
        }
        Class<?> holder = Class.forName(this.names.holder(), true, hostLoader);
        Object instance = holder.getField(this.names.instance()).get(null);
        Object key = holder.getMethod(this.names.method()).invoke(instance);
        if (!(key instanceof byte[])) {
            throw new IllegalStateException(
                    this.names.holder() + "." + this.names.method() + " returned no byte array");
        }
        return (byte[]) key;
    }

}
