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
package app.hxreborn.extension.deepseek.statistics;

import java.io.File;

import android.app.Activity;
import android.app.AlertDialog;

import app.hxreborn.extension.shared.patchesmenu.MaterialDialogStyle;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

final class StatisticsDialog {

    private static final String WORKER_NAME = "hxDeepSeekStatistics";

    private final Activity activity;

    private final SettingsStyle style;

    StatisticsDialog(Activity activity, SettingsStyle style) {
        this.activity = activity;
        this.style = style;
    }

    void show(String title) {
        StatisticsReport report = new StatisticsReport(this.activity);
        AlertDialog dialog = new AlertDialog.Builder(this.activity, this.style.dialogTheme()).setTitle(title)
            .setMessage(report.progress())
            .setPositiveButton(MenuStrings.text(this.activity, "hx_menu_ok", "OK"), null)
            .show();
        MaterialDialogStyle.apply(dialog, this.style);
        File directory = this.activity.getDatabasePath(ChatDatabases.FILE_PREFIX).getParentFile();
        Thread worker = new Thread(() -> {
            String text = report.build(ChatDatabases.read(directory), AccountNames.read());
            this.activity.runOnUiThread(() -> showResult(dialog, text));
        }, WORKER_NAME);
        worker.setDaemon(true);
        worker.start();
    }

    private void showResult(AlertDialog dialog, String text) {
        if (this.activity.isFinishing() || this.activity.isDestroyed()) {
            return;
        }
        dialog.setMessage(text);
    }

}
