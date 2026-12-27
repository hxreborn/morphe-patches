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

import org.json.JSONObject;

final class PatchScope {

    private String path = "";

    private String operation = "SET";

    void inherit(JSONObject patch) {
        Object newPath = patch.opt("p");
        if (newPath instanceof String) {
            this.path = (String) newPath;
        }
        Object newOperation = patch.opt("o");
        if (newOperation instanceof String) {
            this.operation = (String) newOperation;
        }
    }

    String path() {
        return this.path;
    }

    String operation() {
        return this.operation;
    }

}
