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
package app.hxreborn.extension.showly.backup;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.util.DisplayMetrics;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;

import app.hxreborn.extension.shared.dimensions.Dimensions;

final class BackupDialogs {

    private static final int SIDE_MARGIN_DP = 34;

    private static final int WIDEST_DP = 560;

    private final Activity activity;

    private AlertDialog progress;

    private DialogBody progressBody;

    BackupDialogs(Activity activity) {
        this.activity = activity;
    }

    void confirm(String title, String message, String action, Runnable confirmed) {
        show(builder().setTitle(title)
            .setMessage(message)
            .setNegativeButton(android.R.string.cancel, null)
            .setPositiveButton(action, (dialog, button) -> confirmed.run()));
    }

    void confirmImport(ImportPrompt prompt, ImportConfirmation confirmation) {
        AlertDialog.Builder builder = builder();
        DialogBody body = body(builder.getContext());
        body.addText(prompt.message);
        if (prompt.offersChoice()) {
            body.addChoice("Add to my library", prompt.addSummary, "Replace my library", prompt.replaceSummary);
        }
        if (!prompt.note.isEmpty()) {
            body.addNote(prompt.note);
        }
        show(builder.setTitle("Import this backup?")
            .setView(body.scrollable())
            .setNegativeButton(android.R.string.cancel, null)
            .setPositiveButton("Import", (dialog, button) -> confirmation
                .confirmed(body.isFirstChoiceSelected() ? ImportMode.ADD : ImportMode.REPLACE)));
    }

    void showResult(String title, String message) {
        show(builder().setTitle(title).setMessage(message).setPositiveButton(android.R.string.ok, null));
    }

    void showFinal(String title, String message, String action, Runnable next) {
        show(builder().setTitle(title)
            .setMessage(message)
            .setCancelable(false)
            .setPositiveButton(action, (dialog, button) -> next.run()));
    }

    void showProgress(String message) {
        showProgress(builder(), message);
    }

    void showProgress(String message, Runnable cancelled) {
        showProgress(builder().setNegativeButton(android.R.string.cancel, (dialog, button) -> cancelled.run()),
                message);
    }

    private void showProgress(AlertDialog.Builder builder, String message) {
        this.progressBody = body(builder.getContext());
        this.progressBody.addText(message);
        this.progressBody.addProgressBar();
        this.progress = show(builder.setCancelable(false).setView(this.progressBody.scrollable()));
        this.progress.getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    }

    void updateProgress(String message) {
        if (this.progress != null) {
            this.progressBody.updateText(message);
        }
    }

    void updateProgress(String message, int position, int total) {
        updateProgress(message);
        if (this.progress != null) {
            this.progressBody.updateProgressBar(position, total);
        }
    }

    void dismissProgress() {
        if (this.progress != null) {
            this.progress.dismiss();
            this.progress = null;
        }
    }

    private AlertDialog.Builder builder() {
        return new AlertDialog.Builder(this.activity, dialogStyle());
    }

    private DialogBody body(Context context) {
        return new DialogBody(context, this.activity.getColor(accentColor()),
                DialogBody.themeColor(this.activity, android.R.attr.textColorSecondary));
    }

    private AlertDialog show(AlertDialog.Builder builder) {
        AlertDialog dialog = builder.create();
        Window window = dialog.getWindow();
        window.setBackgroundDrawable(this.activity.getDrawable(dialogBackground()));
        dialog.show();
        window.setLayout(dialogWidth(), WindowManager.LayoutParams.WRAP_CONTENT);
        styleButton(dialog.getButton(DialogInterface.BUTTON_POSITIVE), accentColor());
        styleButton(dialog.getButton(DialogInterface.BUTTON_NEGATIVE), cancelColor());
        return dialog;
    }

    private int dialogWidth() {
        DisplayMetrics metrics = this.activity.getResources().getDisplayMetrics();
        return Math.min(metrics.widthPixels - Dimensions.dp(this.activity, 2 * SIDE_MARGIN_DP),
                Dimensions.dp(this.activity, WIDEST_DP));
    }

    private void styleButton(Button button, int color) {
        button.setAllCaps(false);
        button.setTextColor(this.activity.getColor(color));
    }

    private static int dialogStyle() {
        return 0;
    }

    private static int dialogBackground() {
        return 0;
    }

    private static int accentColor() {
        return 0;
    }

    private static int cancelColor() {
        return 0;
    }

}
