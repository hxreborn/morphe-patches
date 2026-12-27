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
package app.hxreborn.extension.deepseek.attachments;

import android.app.Activity;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.deepseek.settings.AppliedPatches;
import app.hxreborn.extension.deepseek.settings.SpeedChoiceDialog;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.PatchesMenuScreen;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.RestartSetting;

@SuppressWarnings("unused")
public final class AttachmentRows {

    private static final String FILE_TYPES_ICON = "hx_deepseek_ic_file_types";

    private final PatchesMenuScreen menu;

    private final Activity activity;

    private final Runnable refresh;

    private AttachmentRows(PatchesMenuScreen menu, Runnable refresh) {
        this.menu = menu;
        this.activity = menu.activity();
        this.refresh = refresh;
    }

    public static void add(LinearLayout card, PatchesMenuScreen menu, Runnable refresh) {
        new AttachmentRows(menu, refresh).addTo(card);
    }

    private void addTo(LinearLayout card) {
        String name = AppliedPatches.name(AppliedPatches.LIFT_ATTACHMENT_LIMITS);
        String key = PatchSettings.ACCEPT_EVERY_FILE_TYPE;
        this.menu.rows()
            .savedPatchSwitchRow(card, FILE_TYPES_ICON, name,
                    MenuStrings.patchDescription(this.activity, name,
                            AppliedPatches.description(AppliedPatches.LIFT_ATTACHMENT_LIMITS)),
                    PatchSettings.isEnabled(key),
                    this.menu.setting(key, RestartPolicy.LIVE, () -> PatchSettings.isEnabled(key) || anyLimitChosen()),
                    (enabled) -> PatchSettings.setEnabled(key, enabled));
        for (AttachmentLimit limit : AttachmentLimit.values()) {
            addChoiceRow(card, limit);
        }
    }

    private static boolean anyLimitChosen() {
        for (AttachmentLimit limit : AttachmentLimit.values()) {
            if (limit.saved() != AttachmentLimit.APP_DEFAULT) {
                return true;
            }
        }
        return false;
    }

    private void addChoiceRow(LinearLayout card, AttachmentLimit limit) {
        String title = MenuStrings.text(this.activity, limit.titleResource, limit.titleEnglish);
        RestartSetting restart = this.menu.setting(limit.preferenceKey, RestartPolicy.REQUIRED, limit::saved);
        TextView value = this.menu.rows()
            .choiceRow(card, limit.iconName, title,
                    MenuStrings.text(this.activity, limit.descriptionResource, limit.descriptionEnglish),
                    label(limit, limit.saved()), restart, (change) -> show(limit, title, change));
        this.menu.rows().showAsDefault(value, limit.saved() == AttachmentLimit.APP_DEFAULT);
    }

    private void show(AttachmentLimit limit, String title, RestartSetting change) {
        String[] labels = new String[limit.choiceCount() + 1];
        for (int index = 0; index < labels.length; index++) {
            labels[index] = label(limit, index - 1);
        }
        new SpeedChoiceDialog(this.activity, this.menu.style()).show(title, labels, limit.saved() + 1,
                (which) -> limit.save(which - 1), () -> {
                    this.refresh.run();
                    change.changed();
                });
    }

    private String label(AttachmentLimit limit, int index) {
        if (index == AttachmentLimit.APP_DEFAULT) {
            return MenuStrings.text(this.activity, "hx_deepseek_attachments_default", "App default");
        }
        return limit.labelAt(index);
    }

}
