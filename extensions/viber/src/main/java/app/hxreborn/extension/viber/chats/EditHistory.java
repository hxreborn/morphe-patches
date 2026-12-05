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
package app.hxreborn.extension.viber.chats;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

import android.app.Activity;
import android.content.Context;
import android.text.SpannableStringBuilder;
import android.text.TextUtils;
import android.view.View;

import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.PatchesMenuScreen;
import app.hxreborn.extension.shared.patchesmenu.storage.SavedDataLabels;
import app.hxreborn.extension.shared.patchesmenu.storage.SavedDataPage;
import app.hxreborn.extension.viber.PatchSettings;

@SuppressWarnings("unused")
public final class EditHistory {

    private static final ThreadLocal<MessageBeforeEdit> BEFORE_EDIT = new ThreadLocal<>();

    private static final int MENU_ITEM_ID = View.generateViewId();

    private static final long UNSENT_EDIT_TOKEN = 0L;

    private static final String ICON_PREFIX = "hx_viber_ic_";

    private EditHistory() {
    }

    public static void captureBeforeEdit(Object message) {
    }

    public static void captureAfterEdit(Object message, Object edit) {
    }

    public static void captureOlderEdit(Object message, Object edit) {
    }

    public static void rememberBeforeEdit(long messageToken, String body, String description, long sentDate,
            long editToken) {
        BEFORE_EDIT.set(new MessageBeforeEdit(messageToken, body, description, sentDate, editToken));
    }

    public static void recordEdit(long messageToken, String body, String description, long editToken, long editDate) {
        MessageBeforeEdit before = BEFORE_EDIT.get();
        BEFORE_EDIT.remove();
        EditHistoryStore store = store();
        if (before == null || before.messageToken != messageToken || store == null) {
            return;
        }
        List<EditVersion> stored = store.readVersions(messageToken);
        EditVersion latestStored = stored.isEmpty() ? null : stored.get(stored.size() - 1);
        long storedToken = (editToken != UNSENT_EDIT_TOKEN) ? editToken : before.tokenAfter(latestStored);
        List<EditVersion> versions = before.versionsAfter(body, description, storedToken, editDate, latestStored);
        if (!versions.isEmpty()) {
            store.add(messageToken, versions);
        }
    }

    public static void recordOlderEdit(long messageToken, long lastEditToken, long editToken, String text,
            long editDate, String messageSender, String editSender) {
        if (editToken == UNSENT_EDIT_TOKEN || editToken >= lastEditToken
                || !Objects.equals(messageSender, editSender)) {
            return;
        }
        EditHistoryStore store = store();
        if (store != null) {
            store.add(messageToken, Collections.singletonList(new EditVersion(editToken, text, editDate)));
        }
    }

    public static boolean hasHistory(long messageToken) {
        EditHistoryStore store = store();
        return store != null && !store.readVersions(messageToken).isEmpty();
    }

    public static int menuItemId() {
        return MENU_ITEM_ID;
    }

    public static CharSequence menuTitle(Context context, int hostLabelId, CharSequence hostTitle) {
        String label = MenuStrings.text(context, "hx_viber_edit_history_title", "Edit history");
        String hostLabel = context.getString(hostLabelId);
        int start = TextUtils.indexOf(hostTitle, hostLabel);
        if (start < 0) {
            return label;
        }
        return new SpannableStringBuilder(hostTitle).replace(start, start + hostLabel.length(), label);
    }

    public static void showHistory(Activity activity, long messageToken) {
        if (activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        new EditHistoryDialog(activity, new EditHistoryStore(activity).readVersions(messageToken)).show();
    }

    public static void openSavedVersions(PatchesMenuScreen menu) {
        Activity activity = menu.activity();
        SavedDataLabels labels = new SavedDataLabels(
                MenuStrings.text(activity, "hx_viber_edit_history_title", "Edit history"),
                MenuStrings.text(activity, "hx_viber_edit_history_note",
                        "Local SQLite database, outside Viber backups. Export writes unencrypted JSON."),
                ICON_PREFIX);
        new SavedDataPage(menu, new EditHistoryStore(activity), labels).open();
    }

    private static EditHistoryStore store() {
        Context context = PatchSettings.applicationContext();
        return (context != null) ? new EditHistoryStore(context) : null;
    }

}
