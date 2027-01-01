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
package app.hxreborn.extension.shared.patchesmenu.storage;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

import android.app.Activity;
import android.net.Uri;
import android.text.format.Formatter;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import app.hxreborn.extension.shared.patchesmenu.LargeTitlePage;
import app.hxreborn.extension.shared.patchesmenu.MenuConfirmation;
import app.hxreborn.extension.shared.patchesmenu.MenuLayout;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.PatchesMenuScreen;
import app.hxreborn.extension.shared.patchesmenu.SettingsRows;

public final class SavedDataPage {

    private static final String EXPORT_KEY = "data_export";

    private static final String IMPORT_KEY = "data_import";

    private static final String CLEAR_KEY = "data_clear";

    private final PatchesMenuScreen menu;

    private final SavedData data;

    private final SavedDataLabels labels;

    private final Activity activity;

    private TextView size;

    public SavedDataPage(PatchesMenuScreen menu, SavedData data, SavedDataLabels labels) {
        this.menu = menu;
        this.data = data;
        this.labels = labels;
        this.activity = menu.activity();
    }

    public void open() {
        this.menu.openPage(create());
    }

    private View create() {
        SettingsRows rows = this.menu.rows();
        LinearLayout column = MenuLayout.createColumn(this.activity);
        LinearLayout backup = rows.card();
        rows.actionRow(backup, EXPORT_KEY, this.labels.exportIcon(), text("hx_menu_data_export", "Export database"),
                text("hx_menu_data_export_summary", "Saves everything to a file you choose"), this::chooseExportFile);
        rows.actionRow(backup, IMPORT_KEY, this.labels.importIcon(), text("hx_menu_data_import", "Import database"),
                text("hx_menu_data_import_summary", "Adds the entries of an exported file"), this::chooseImportFile);
        column.addView(rows.sectionHeader(text("hx_menu_data_backup", "Backup")));
        column.addView(backup);
        LinearLayout dangerZone = rows.card();
        this.size = rows.valueActionRow(dangerZone, CLEAR_KEY, this.labels.clearIcon(),
                text("hx_menu_data_clear", "Clear database"),
                text("hx_menu_data_clear_summary", "Deletes everything saved here"), this::confirmClear);
        showSize();
        column.addView(rows.sectionHeader(text("hx_menu_data_danger_zone", "Danger zone")));
        column.addView(dangerZone);
        rows.footerNote(column, this.labels.note);
        return LargeTitlePage.create(this.menu, this.labels.title, column);
    }

    private void showSize() {
        this.size.setText(Formatter.formatShortFileSize(this.activity, this.data.sizeBytes()));
    }

    private void confirmClear() {
        this.menu.confirm(MenuConfirmation.action(this.activity, text("hx_menu_data_clear_question", "Clear database?"),
                text("hx_menu_data_clear_message", "Deletes everything saved here. You can't undo this"),
                text("hx_menu_data_clear_confirm", "Clear"), this::clear));
    }

    private void clear() {
        boolean cleared = this.data.clear();
        showSize();
        toast(cleared ? text("hx_menu_data_cleared", "Cleared")
                : text("hx_menu_data_clear_failed", "Couldn't clear. Try again"));
    }

    private void chooseExportFile() {
        DocumentRequest.create(this.activity, this.data.exportMimeType(), this.data.exportFileName(),
                (current, document) -> exportTo(document));
    }

    private void chooseImportFile() {
        DocumentRequest.open(this.activity, (current, document) -> importFrom(document));
    }

    private void exportTo(Uri document) {
        try (OutputStream output = openOutput(document)) {
            this.data.exportTo(output);
            toast(text("hx_menu_data_exported", "Exported"));
        } catch (IOException | SecurityException ex) {
            Log.w(SettingsRows.LOG_TAG, "Saved data export failed", ex);
            toast(text("hx_menu_data_export_failed", "Couldn't export. Try again"));
        }
    }

    private void importFrom(Uri document) {
        try (InputStream input = openInput(document)) {
            int added = this.data.importFrom(input);
            showSize();
            toast((added > 0) ? text("hx_menu_data_imported", "Added entries: %1$d", added)
                    : text("hx_menu_data_import_nothing", "Nothing new in this file"));
        } catch (IOException | SecurityException ex) {
            Log.w(SettingsRows.LOG_TAG, "Saved data import failed");
            toast(text("hx_menu_data_import_failed", "Couldn't import. Choose a file exported from this screen"));
        }
    }

    private OutputStream openOutput(Uri document) throws IOException {
        OutputStream output = (document != null) ? this.activity.getContentResolver().openOutputStream(document) : null;
        if (output == null) {
            throw new IOException("No output stream for the export file");
        }
        return output;
    }

    private InputStream openInput(Uri document) throws IOException {
        InputStream input = (document != null) ? this.activity.getContentResolver().openInputStream(document) : null;
        if (input == null) {
            throw new IOException("No input stream for the import file");
        }
        return input;
    }

    private String text(String name, String english, Object... arguments) {
        return MenuStrings.text(this.activity, name, english, arguments);
    }

    private void toast(String message) {
        Toast.makeText(this.activity, message, Toast.LENGTH_SHORT).show();
    }

}
