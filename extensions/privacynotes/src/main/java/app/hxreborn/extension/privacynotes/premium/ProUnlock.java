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
package app.hxreborn.extension.privacynotes.premium;

import android.webkit.WebView;
import app.morphe.extension.shared.Logger;

import app.hxreborn.extension.privacynotes.WebAssets;

@SuppressWarnings("unused")
public final class ProUnlock {

    private ProUnlock() {
    }

    public static void unlock(WebView view) {
        try {
            view.evaluateJavascript(WebAssets.PRIVACYNOTES_PRO_WEBVIEW, null);
        } catch (Throwable ex) {
            Logger.printException(() -> "Could not inject the Privacy Notes Pro script", ex);
        }
    }

}
