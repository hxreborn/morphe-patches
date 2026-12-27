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
package app.hxreborn.extension.shared.patchesmenu;

import android.content.Context;

public final class SectionInfo {

    private static final String SUMMARY_PREFIX = "summary_";

    final String iconName;

    private final String resourcePrefix;

    private final String title;

    private final String summary;

    public SectionInfo(String title, String summary, String iconName) {
        this(null, title, summary, iconName);
    }

    public SectionInfo(String resourcePrefix, String title, String summary, String iconName) {
        this.resourcePrefix = resourcePrefix;
        this.title = title;
        this.summary = summary;
        this.iconName = iconName;
    }

    public String title(Context context) {
        return text(context, "", this.title);
    }

    String summary(Context context) {
        return text(context, SUMMARY_PREFIX, this.summary);
    }

    private String text(Context context, String namePrefix, String english) {
        if (this.resourcePrefix == null) {
            return english;
        }
        return MenuStrings.text(context, MenuStrings.resourceName(this.resourcePrefix + namePrefix, this.title),
                english);
    }

}
