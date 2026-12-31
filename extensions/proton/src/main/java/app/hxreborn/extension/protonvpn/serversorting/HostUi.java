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

import java.lang.reflect.Proxy;

import app.hxreborn.extension.shared.proxy.ProxyHandler;

final class HostUi {

    static final long NO_TINT = 0x10L;

    private HostUi() {

    }

    static long color(int argb) {
        return (long) argb << Integer.SIZE;
    }

    static Object button(Object modifier, String label, ProxyHandler onClick) {
        return clickable(modifier, label,
                Proxy.newProxyInstance(HostUi.class.getClassLoader(), new Class<?>[] { clickType() }, onClick));
    }

    static Class<?> clickType() {
        return null;
    }

    static boolean isDark(Object composer) {
        return true;
    }

    static Object modifier() {
        return null;
    }

    static Object padding(Object modifier, float startDp, float topDp, float endDp, float bottomDp) {
        return null;
    }

    static Object size(Object modifier, float sizeDp) {
        return null;
    }

    static Object background(Object modifier, long color) {
        return null;
    }

    static Object clickable(Object modifier, String label, Object onClick) {
        return null;
    }

    static void text(String text, Object modifier, long color, boolean small, Object composer) {

    }

    static void icon(int drawable, String description, Object modifier, long tint, Object composer) {

    }

    static void latency(int latencyMs, Object modifier, Object composer) {

    }

    static void load(int loadPercent, Object modifier, Object composer) {

    }

    static void tagRow(Object serverRowItem, Object composer) {

    }

    static void loadWithoutBar(int loadPercent, Object modifier, Object composer) {

    }

    static long weakColor(Object composer) {
        return 0L;
    }

    static int infoIcon() {
        return 0;
    }

    static int infoLabel() {
        return 0;
    }

    static Object info(Object header) {
        return null;
    }

    static void openInfo(Object header, Object onOpenInfo) {

    }

}
