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
package app.hxreborn.extension.deepseek.localapi.openai;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

final class ToolOptions {

    static final ToolOptions NO_TOOLS = new ToolOptions(Collections.emptyList(), false, null, true);

    final List<ToolDefinition> tools;

    final boolean callRequired;

    final String requiredTool;

    final boolean parallelCalls;

    ToolOptions(List<ToolDefinition> tools, boolean callRequired, String requiredTool, boolean parallelCalls) {
        this.tools = Collections.unmodifiableList(new ArrayList<>(tools));
        this.callRequired = callRequired;
        this.requiredTool = requiredTool;
        this.parallelCalls = parallelCalls;
    }

    boolean mayCall() {
        return !this.tools.isEmpty();
    }

    boolean lists(String name) {
        return contains(this.tools, name);
    }

    static boolean contains(List<ToolDefinition> tools, String name) {
        for (ToolDefinition tool : tools) {
            if (tool.name.equals(name)) {
                return true;
            }
        }
        return false;
    }

}
