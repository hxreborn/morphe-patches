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
package app.hxreborn.extension.deepseek.attachments;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.deepseek.settings.AppliedPatches;

enum AttachmentLimit {

    FILE_COUNT(PatchSettings.ATTACHMENT_COUNT, "hx_deepseek_ic_file_count", "hx_deepseek_attachments_count_title",
            "Attachments per message", "hx_deepseek_attachments_count_description", "Most files in one message",
            new int[] { 100, 200, 500, 1000 }, new String[] { "100", "200", "500", "1000" }),

    FILE_SIZE(PatchSettings.ATTACHMENT_SIZE, "hx_deepseek_ic_storage", "hx_deepseek_attachments_size_title",
            "Attachment size", "hx_deepseek_attachments_size_description", "Largest file the app accepts",
            new int[] { 209715200, 524288000, 1073741824, Integer.MAX_VALUE },
            new String[] { "200 MB", "500 MB", "1 GB", "2 GB" });

    static final int APP_DEFAULT = -1;

    final String preferenceKey;

    final String iconName;

    final String titleResource;

    final String titleEnglish;

    final String descriptionResource;

    final String descriptionEnglish;

    private final int[] values;

    private final String[] labels;

    AttachmentLimit(String preferenceKey, String iconName, String titleResource, String titleEnglish,
            String descriptionResource, String descriptionEnglish, int[] values, String[] labels) {
        this.preferenceKey = preferenceKey;
        this.iconName = iconName;
        this.titleResource = titleResource;
        this.titleEnglish = titleEnglish;
        this.descriptionResource = descriptionResource;
        this.descriptionEnglish = descriptionEnglish;
        this.values = values;
        this.labels = labels;
    }

    int saved() {
        int index = PatchSettings.integer(this.preferenceKey, APP_DEFAULT);
        return (index >= 0 && index < this.values.length) ? index : APP_DEFAULT;
    }

    boolean save(int index) {
        return PatchSettings.setInteger(this.preferenceKey, index);
    }

    int choiceCount() {
        return this.values.length;
    }

    String labelAt(int index) {
        return this.labels[index];
    }

    boolean isChosen() {
        return AppliedPatches.liftAttachmentLimits() && !PatchSettings.paused() && saved() != APP_DEFAULT;
    }

    int chosenValue() {
        return this.values[saved()];
    }

}
