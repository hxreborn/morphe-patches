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
package app.hxreborn.extension.protonvpn.serversorting;

import java.lang.reflect.Method;

import app.hxreborn.extension.shared.proxy.ProxyHandler;

final class InfoClick extends ProxyHandler {

    private final Object header;

    private final Object onOpenInfo;

    InfoClick(Object header, Object onOpenInfo) {
        this.header = header;
        this.onOpenInfo = onOpenInfo;
    }

    @Override
    protected Object handle(Method method, Object[] args) {
        HostUi.openInfo(this.header, this.onOpenInfo);
        return null;
    }

}
