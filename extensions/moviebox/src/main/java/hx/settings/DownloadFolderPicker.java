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
package hx.settings;

import android.app.Activity;
import android.app.AlertDialog;
import hx.downloads.DownloadFolder;

import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.RestartSetting;
import app.hxreborn.extension.shared.patchesmenu.storage.DocumentRequest;

final class DownloadFolderPicker {

    private static final int DEFAULT_FOLDER = 0;

    private final Activity activity;

    private final SettingsStyle style;

    private final Runnable refreshMenu;

    DownloadFolderPicker(Activity activity, SettingsStyle style, Runnable refreshMenu) {
        this.activity = activity;
        this.style = style;
        this.refreshMenu = refreshMenu;
    }

    String title() {
        return text("hx_moviebox_download_folder", "Download folder");
    }

    void show(RestartSetting setting) {
        String folder = DownloadFolder.label(this.activity);
        boolean usesDefault = DownloadFolder.isDefault(this.activity);
        String other = text("hx_moviebox_download_folder_other", "Other folder");
        String[] labels = { DownloadFolder.DEFAULT, usesDefault ? other : other + " (" + folder + ")" };
        this.style.styleDialog(new AlertDialog.Builder(this.activity, this.style.dialogTheme()).setTitle(title())
            .setSingleChoiceItems(labels, usesDefault ? DEFAULT_FOLDER : 1, (dialog, index) -> {
                dialog.dismiss();
                if (index == DEFAULT_FOLDER) {
                    finishSaving(DownloadFolder.useDefault(this.activity), setting);
                } else {
                    DocumentRequest.openTree(this.activity, (current, tree) -> {
                        if (tree != null) {
                            finishSaving(DownloadFolder.choose(this.activity, tree), setting);
                        }
                    });
                }
            })
            .setNegativeButton(text("hx_menu_cancel", "Cancel"), null)
            .show());
    }

    private void finishSaving(boolean saved, RestartSetting setting) {
        if (saved) {
            this.refreshMenu.run();
            setting.changed();
        }
    }

    private String text(String name, String english) {
        return MenuStrings.text(this.activity, name, english);
    }

}
