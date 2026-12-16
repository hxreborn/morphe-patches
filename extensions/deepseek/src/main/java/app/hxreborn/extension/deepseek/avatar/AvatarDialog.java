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
package app.hxreborn.extension.deepseek.avatar;

import android.app.Activity;
import android.app.AlertDialog;
import android.widget.Toast;

import app.hxreborn.extension.shared.patchesmenu.MaterialDialogStyle;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

final class AvatarDialog {

    private final Activity activity;

    private final SettingsStyle style;

    AvatarDialog(Activity activity, SettingsStyle style) {
        this.activity = activity;
        this.style = style;
    }

    void show(String title, Runnable onChanged) {
        AvatarMode[] modes = AvatarMode.values();
        String[] labels = new String[modes.length];
        for (int index = 0; index < modes.length; index++) {
            labels[index] = label(this.activity, modes[index]);
        }
        AlertDialog dialog = new AlertDialog.Builder(this.activity, this.style.dialogTheme()).setTitle(title)
            .setSingleChoiceItems(labels, AssistantAvatar.mode().ordinal(), (choices, which) -> {
                choices.dismiss();
                choose(modes[which], onChanged);
            })
            .setNegativeButton(MenuStrings.text(this.activity, "hx_menu_cancel", "Cancel"), null)
            .show();
        MaterialDialogStyle.apply(dialog, this.style);
    }

    static String label(Activity activity, AvatarMode mode) {
        return MenuStrings.text(activity, mode.labelName(), mode.englishLabel());
    }

    private void choose(AvatarMode mode, Runnable onChanged) {
        if (mode == AvatarMode.CUSTOM && !AvatarImage.hasSavedPicture()) {
            AvatarPicker.pick(this.activity);
            return;
        }
        if (!AssistantAvatar.saveMode(mode)) {
            Toast
                .makeText(this.activity,
                        MenuStrings.text(this.activity, "hx_menu_save_failed", "Couldn't save settings. Try again"),
                        Toast.LENGTH_SHORT)
                .show();
            return;
        }
        onChanged.run();
    }

}
