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
package app.hxreborn.extension.outlook.summarize.settings;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.res.ColorStateList;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;

import app.hxreborn.extension.outlook.summarize.PanelStyle;
import app.hxreborn.extension.outlook.summarize.SummaryStrings;
import app.hxreborn.extension.outlook.summarize.chat.ChatBackend;
import app.hxreborn.extension.outlook.summarize.chat.ChatCall;
import app.hxreborn.extension.outlook.summarize.chat.ChatReply;
import app.hxreborn.extension.outlook.summarize.chat.ChatRequest;
import app.hxreborn.extension.outlook.summarize.chat.ModelList;
import app.hxreborn.extension.outlook.summarize.chat.RequestKind;
import app.hxreborn.extension.outlook.summarize.provider.ProviderEndpoint;
import app.hxreborn.extension.shared.patchesmenu.MaterialDialogStyle;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

public final class ModelPicker {

    private static final int LIST_HEIGHT_DP = 320;

    private static final int PROGRESS_SIZE_DP = 20;

    private static final int PROGRESS_GAP_DP = 12;

    private static final String DETAIL_SEPARATOR = ", ";

    private final Activity activity;

    private final SettingsStyle style;

    private final SummaryStrings strings;

    private final ChatBackend backend;

    private final Handler mainThread = new Handler(Looper.getMainLooper());

    private final ChatRequest request;

    private final List<String> matches = new ArrayList<>();

    private final ArrayAdapter<String> shown;

    private final LinearLayout progress;

    private final EditText filter;

    private final ListView list;

    private final TextView typeName;

    private ModelList models;

    private String current = "";

    private int fetchGeneration;

    public ModelPicker(Activity activity, SettingsStyle style, SummaryStrings strings, ChatBackend backend) {
        this.activity = activity;
        this.style = style;
        this.strings = strings;
        this.backend = backend;
        this.request = new ChatRequest(this.mainThread, null, backend.requestLog(), RequestKind.MODEL_LIST);
        this.shown = new ArrayAdapter<String>(activity, 0, this.matches) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                return choiceRow(getItem(position));
            }
        };
        this.progress = progressRow();
        this.filter = new EditText(activity);
        this.list = new ListView(activity);
        this.typeName = style.text(strings.enterModelName(), SettingsStyle.BODY_SP, style.accentText, null);
    }

    public void show(String currentModel, Map<String, ModelList> lists, TextEntryListener onPicked,
            TextEntryListener onTypeName) {
        String baseUrl = this.backend.settings().baseUrl();
        if (ProviderEndpoint.host(baseUrl) == null) {
            onTypeName.onSave(this.strings.baseUrlFirst());
            return;
        }
        this.current = currentModel;
        configureFilter();
        this.list.setAdapter(this.shown);
        AlertDialog dialog = new AlertDialog.Builder(this.activity).setTitle(this.strings.pickModelTitle())
            .setView(content())
            .setNegativeButton(this.strings.cancel(), null)
            .setNeutralButton(this.strings.refreshModels(), null)
            .create();
        this.list.setOnItemClickListener((parent, item, position, id) -> {
            dialog.dismiss();
            onPicked.onSave(this.matches.get(position));
        });
        this.typeName.setOnClickListener((view) -> {
            dialog.dismiss();
            onTypeName.onSave("");
        });
        dialog.setOnDismissListener((closed) -> this.request.close());
        dialog.show();
        MaterialDialogStyle.apply(dialog, this.style);
        dialog.getButton(DialogInterface.BUTTON_NEUTRAL).setOnClickListener((button) -> {
            lists.remove(baseUrl);
            fetch(dialog, baseUrl, lists, onTypeName);
        });
        ModelList cached = lists.get(baseUrl);
        if (cached != null) {
            showModels(cached);
            return;
        }
        fetch(dialog, baseUrl, lists, onTypeName);
    }

    private void fetch(AlertDialog dialog, String baseUrl, Map<String, ModelList> lists, TextEntryListener onTypeName) {
        int generation = ++this.fetchGeneration;
        this.progress.setVisibility(View.VISIBLE);
        this.filter.setVisibility(View.GONE);
        this.list.setVisibility(View.GONE);
        this.backend.runInBackground(() -> {
            if (this.request.isClosed()) {
                return;
            }
            ChatCall call = this.backend.newCall(this.backend.settings().readConfig());
            ModelList found = this.request.listModels(call);
            this.mainThread.post(() -> {
                if (this.activity.isDestroyed() || this.activity.isFinishing()) {
                    this.request.close();
                    return;
                }
                if (this.request.isClosed() || generation != this.fetchGeneration) {
                    return;
                }
                String failure = failureText(found);
                if (failure != null) {
                    dialog.dismiss();
                    onTypeName.onSave(failure);
                    return;
                }
                lists.put(baseUrl, found);
                showModels(found);
            });
        });
    }

    private String failureText(ModelList found) {
        if (found.isSuccess()) {
            return found.ids().isEmpty() ? this.strings.noModels() : null;
        }
        ChatReply reply = found.failure();
        switch (reply.failure()) {
            case NOT_CONFIGURED:
                return this.strings.baseUrlFirst();
            case NOT_FOUND:
                return this.strings.modelsNotListed();
            default:
                String text = this.strings.failure(reply, "");
                return (text != null) ? text : this.strings.modelsNotListed();
        }
    }

    private void showModels(ModelList found) {
        this.models = found;
        this.progress.setVisibility(View.GONE);
        this.filter.setVisibility(View.VISIBLE);
        this.list.setVisibility(View.VISIBLE);
        applyFilter();
        int selected = this.matches.indexOf(this.current);
        if (selected >= 0) {
            this.list.setSelection(selected);
        }
    }

    private void configureFilter() {
        this.filter.setHint(this.strings.modelFilterHint());
        this.filter.setSingleLine(true);
        this.filter.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        this.filter.setContentDescription(this.strings.modelFilterHint());
        this.filter.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence text, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence text, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable text) {
                applyFilter();
            }
        });
    }

    private void applyFilter() {
        String needle = this.filter.getText().toString().trim().toLowerCase(Locale.ROOT);
        this.matches.clear();
        if (this.models == null) {
            this.shown.notifyDataSetChanged();
            return;
        }
        for (String id : this.models.ids()) {
            if (needle.isEmpty() || id.toLowerCase(Locale.ROOT).contains(needle)
                    || this.models.displayName(id).toLowerCase(Locale.ROOT).contains(needle)) {
                this.matches.add(id);
            }
        }
        this.shown.notifyDataSetChanged();
        fitListHeight();
    }

    private void fitListHeight() {
        int maxHeight = this.style.dp(LIST_HEIGHT_DP);
        int listWidth = this.list.getWidth();
        int widthSpec = (listWidth > 0) ? View.MeasureSpec.makeMeasureSpec(listWidth, View.MeasureSpec.EXACTLY)
                : View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED);
        int heightSpec = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED);
        int height = this.list.getPaddingTop() + this.list.getPaddingBottom();
        for (int index = 0; index < this.shown.getCount(); index++) {
            View row = this.shown.getView(index, null, this.list);
            row.measure(widthSpec, heightSpec);
            int rowHeight = row.getMeasuredHeight() + ((index > 0) ? this.list.getDividerHeight() : 0);
            if (index > 0 && height + rowHeight > maxHeight) {
                break;
            }
            height += rowHeight;
        }
        ViewGroup.LayoutParams params = this.list.getLayoutParams();
        if (params == null) {
            return;
        }
        params.height = height;
        this.list.setLayoutParams(params);
    }

    private View content() {
        LinearLayout content = new LinearLayout(this.activity);
        content.setOrientation(LinearLayout.VERTICAL);
        int horizontal = PanelStyle.dialogPadding(this.activity);
        content.setPadding(horizontal, 0, horizontal, 0);
        content.addView(this.progress, matchWidth(ViewGroup.LayoutParams.WRAP_CONTENT));
        this.filter.setVisibility(View.GONE);
        content.addView(this.filter, matchWidth(ViewGroup.LayoutParams.WRAP_CONTENT));
        this.list.setVisibility(View.GONE);
        this.list.setVerticalScrollBarEnabled(true);
        this.list.setScrollbarFadingEnabled(false);
        this.list.addOnLayoutChangeListener((view, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
            if (right - left != oldRight - oldLeft) {
                view.post(this::fitListHeight);
            }
        });
        content.addView(this.list, matchWidth(this.style.dp(LIST_HEIGHT_DP)));
        this.typeName.setMinHeight(this.style.dp(PanelStyle.TOUCH_TARGET_DP));
        this.typeName.setGravity(Gravity.CENTER_VERTICAL);
        content.addView(this.typeName, matchWidth(ViewGroup.LayoutParams.WRAP_CONTENT));
        return content;
    }

    private View choiceRow(String id) {
        String name = this.models.displayName(id);
        List<String> details = new ArrayList<>();
        if (!name.isEmpty()) {
            details.add(id);
        }
        if (this.models.isFree(id)) {
            details.add(this.strings.modelFree());
        }
        if (this.models.supportsThinking(id)) {
            details.add(this.strings.thinking());
        }
        boolean selected = id.equals(this.current);
        View row = ProviderTextDialog.choiceRow(this.activity, this.style, 0, name.isEmpty() ? id : name,
                TextUtils.join(DETAIL_SEPARATOR, details), selected);
        if (selected) {
            row.setContentDescription((name.isEmpty() ? id : name) + ". " + this.strings.modelSelected());
        }
        return row;
    }

    private LinearLayout progressRow() {
        LinearLayout row = new LinearLayout(this.activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(this.style.dp(PanelStyle.TOUCH_TARGET_DP));
        ProgressBar spinner = new ProgressBar(this.activity, null, android.R.attr.progressBarStyleSmall);
        spinner.setIndeterminate(true);
        spinner.setIndeterminateTintList(ColorStateList.valueOf(this.style.accent));
        int size = this.style.dp(PROGRESS_SIZE_DP);
        LinearLayout.LayoutParams spinnerParams = new LinearLayout.LayoutParams(size, size);
        spinnerParams.setMarginEnd(this.style.dp(PROGRESS_GAP_DP));
        row.addView(spinner, spinnerParams);
        row.addView(this.style.text(this.strings.loadingModelsFree(), SettingsStyle.BODY_SP, this.style.secondaryText,
                null));
        return row;
    }

    private static LinearLayout.LayoutParams matchWidth(int height) {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, height);
    }

}
