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
package app.hxreborn.extension.keepa.wishlist;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.text.InputType;
import android.view.View;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import org.json.JSONException;

import app.hxreborn.extension.keepa.theme.KeepaViews;
import app.hxreborn.extension.shared.patchesmenu.MenuLayout;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;

final class WishlistLinkDialog implements ReadListener {

    private static final int CONTENT_INSET_DP = 20;

    private static final int CONTENT_TOP_DP = 8;

    private static final int MESSAGE_INSET_DP = 4;

    private final Activity activity;

    private final KeepaViews views;

    private final SyncText syncText;

    private final WishlistStore store;

    private final ListReader reader;

    private final Runnable onChosen;

    private final EditText field;

    private final TextView message;

    private AlertDialog dialog;

    private Wishlist list;

    WishlistLinkDialog(Activity activity, KeepaViews views, WishlistStore store, ListReader reader, Runnable onChosen) {
        this.activity = activity;
        this.views = views;
        this.syncText = new SyncText(activity);
        this.store = store;
        this.reader = reader;
        this.onChosen = onChosen;
        this.field = createField();
        this.message = views.secondaryLine("");
        this.message.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
    }

    void show() {
        this.dialog = new AlertDialog.Builder(this.activity).setTitle(text("hx_keepa_wishlist_link", "Use a list link"))
            .setView(createContent())
            .setPositiveButton(text("hx_keepa_wishlist_link_use", "Use list"), null)
            .setNegativeButton(android.R.string.cancel, null)
            .setOnDismissListener((ignored) -> this.reader.stop())
            .create();
        this.dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
        this.dialog.show();
        useButton().setOnClickListener((ignored) -> readList());
        this.field.requestFocus();
    }

    void dismiss() {
        this.dialog.dismiss();
    }

    @Override
    public void onProgress(int products) {
        showMessage(this.syncText.reading(products), this.views.muted);
    }

    @Override
    public void onRead(WishlistRead read) {
        if (read.status != SyncStatus.DONE) {
            showRefusal(this.syncText.linkRefusal(read.status));
            return;
        }
        try {
            this.store.selectList(this.list.withContents(read.name, read.items.size()));
        } catch (JSONException ex) {
            throw new IllegalStateException("Cannot encode the chosen wishlist", ex);
        }
        this.dialog.dismiss();
        this.onChosen.run();
    }

    private void readList() {
        String pasted = this.field.getText().toString();
        this.list = WishlistLink.find(pasted);
        if (this.list == null) {
            showRefusal(WishlistLink.hasShortLink(pasted)
                    ? text("hx_keepa_wishlist_link_short",
                            "Short links do not work here. Open the link in a browser and paste the full address")
                    : text("hx_keepa_wishlist_link_unsupported",
                            "This is not a wishlist link from an Amazon site that Keepa supports"));
            return;
        }
        setEditable(false);
        onProgress(0);
        this.reader.read(this.list, this);
    }

    private void showRefusal(String refusal) {
        setEditable(true);
        this.field.requestFocus();
        showMessage(refusal, this.views.danger);
    }

    private void showMessage(String content, int color) {
        this.message.setText(content);
        this.message.setTextColor(color);
    }

    private void setEditable(boolean editable) {
        this.field.setEnabled(editable);
        useButton().setEnabled(editable);
    }

    private Button useButton() {
        return this.dialog.getButton(DialogInterface.BUTTON_POSITIVE);
    }

    private EditText createField() {
        EditText editor = new EditText(this.activity);
        editor.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        editor.setImeOptions(EditorInfo.IME_ACTION_DONE);
        editor.setHint(text("hx_keepa_wishlist_link_hint", "Amazon wishlist link"));
        editor.setTextColor(this.views.text);
        editor.setHintTextColor(this.views.muted);
        return editor;
    }

    private LinearLayout createContent() {
        LinearLayout content = MenuLayout.createColumn(this.activity);
        int inset = this.views.dp(CONTENT_INSET_DP);
        content.setPadding(inset, this.views.dp(CONTENT_TOP_DP), inset, 0);
        content.addView(this.field);
        int messageInset = this.views.dp(MESSAGE_INSET_DP);
        this.message.setPadding(messageInset, 0, messageInset, 0);
        content.addView(this.message);
        return content;
    }

    private String text(String name, String english) {
        return MenuStrings.text(this.activity, name, english);
    }

}
