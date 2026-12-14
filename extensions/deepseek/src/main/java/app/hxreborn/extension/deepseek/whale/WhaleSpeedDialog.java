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
package app.hxreborn.extension.deepseek.whale;

import android.app.Activity;
import android.app.AlertDialog;
import android.widget.Toast;

import app.hxreborn.extension.shared.patchesmenu.MaterialDialogStyle;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

final class WhaleSpeedDialog {

    private final Activity activity;

    private final SettingsStyle style;

    WhaleSpeedDialog(Activity activity, SettingsStyle style) {
        this.activity = activity;
        this.style = style;
    }

    void show(String title, Runnable onSaved) {
        WhaleSpeed[] speeds = WhaleSpeed.values();
        String[] labels = new String[speeds.length];
        for (int index = 0; index < speeds.length; index++) {
            labels[index] = label(speeds[index]);
        }
        AlertDialog dialog = new AlertDialog.Builder(this.activity, this.style.dialogTheme()).setTitle(title)
            .setSingleChoiceItems(labels, WhaleSpeed.saved().ordinal(), (shown, which) -> {
                shown.dismiss();
                save(speeds[which], onSaved);
            })
            .setNegativeButton(MenuStrings.text(this.activity, "hx_menu_cancel", "Cancel"), null)
            .show();
        MaterialDialogStyle.apply(dialog, this.style);
    }

    String label(WhaleSpeed speed) {
        return MenuStrings.text(this.activity, "hx_deepseek_whale_speed_" + speed.key(), speed.label());
    }

    private void save(WhaleSpeed speed, Runnable onSaved) {
        if (!WhaleSpeed.save(speed)) {
            Toast
                .makeText(this.activity,
                        MenuStrings.text(this.activity, "hx_menu_save_failed", "Couldn't save settings. Try again"),
                        Toast.LENGTH_SHORT)
                .show();
            return;
        }
        onSaved.run();
    }

}
