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
package com.ahe.android.hybridengine.widget;

import java.util.ArrayList;
import java.util.List;

public class AHEWidgetNode {

    private final List<AHEWidgetNode> children = new ArrayList<>();

    private final int backgroundColor;

    private AHEWidgetNode parent;

    private boolean onProfileScreen;

    public AHEWidgetNode(int backgroundColor) {
        this.backgroundColor = backgroundColor;
    }

    public AHEWidgetNode add(AHEWidgetNode child) {
        child.parent = this;
        this.children.add(child);
        return child;
    }

    public AHEWidgetNode onProfileScreen() {
        this.onProfileScreen = true;
        return this;
    }

    public boolean isOnProfileScreen() {
        AHEWidgetNode root = this;
        while (root.parent != null) {
            root = root.parent;
        }
        return root.onProfileScreen;
    }

    public AHEWidgetNode getParentWidget() {
        return this.parent;
    }

    public List<AHEWidgetNode> getChildren() {
        return this.children;
    }

    public int getBackGroundColor() {
        return this.backgroundColor;
    }

}
