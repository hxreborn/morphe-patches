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
package app.hxreborn.extension.aliexpress.search;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

final class FakeTemplateNode implements TemplateNode {

    private final List<FakeTemplateNode> children = new ArrayList<>();

    private final double weight;

    private Map<String, Object> templateData;

    FakeTemplateNode(double weight) {
        this.weight = weight;
    }

    FakeTemplateNode add(FakeTemplateNode child) {
        this.children.add(child);
        return this;
    }

    FakeTemplateNode withTemplateData(Map<String, Object> templateData) {
        this.templateData = templateData;
        return this;
    }

    @Override
    public List<?> patch_getChildren() {
        return this.children;
    }

    @Override
    public double patch_getWeight() {
        return this.weight;
    }

    @Override
    public void patch_setVisibility(int visibility) {
    }

    @Override
    public Map<String, Object> patch_getTemplateData() {
        return this.templateData;
    }

}
