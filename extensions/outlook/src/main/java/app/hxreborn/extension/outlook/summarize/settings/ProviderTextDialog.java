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
package app.hxreborn.extension.outlook.summarize.settings;

import java.util.ArrayList;
import java.util.List;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.res.ColorStateList;
import android.os.Build;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.autofill.AutofillManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.TextView;

import app.hxreborn.extension.outlook.summarize.PanelStyle;
import app.hxreborn.extension.outlook.summarize.SummaryStrings;
import app.hxreborn.extension.outlook.summarize.provider.ProviderEndpoint;
import app.hxreborn.extension.outlook.summarize.provider.ProviderPreset;
import app.hxreborn.extension.outlook.summarize.provider.QuickPrompt;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

public final class ProviderTextDialog {

    private static final int MULTI_LINE_MIN_LINES = 3;

    private static final int MULTI_LINE_MAX_LINES = 6;

    private static final int PREVIEW_TOP_MARGIN_DP = 4;

    private static final int ITEM_VERTICAL_PADDING_DP = 10;

    private static final int RADIO_GAP_DP = 12;

    private static final int FIELD_GAP_DP = 12;

    private final Activity activity;

    private final SettingsStyle style;

    private final SummaryStrings strings;

    private final PanelStyle panel;

    public ProviderTextDialog(Activity activity, SettingsStyle style, SummaryStrings strings) {
        this.activity = activity;
        this.style = style;
        this.strings = strings;
        this.panel = new PanelStyle(activity);
    }

    public void editModel(String title, String message, String text, TextEntryListener listener) {
        EditText editor = editor(title, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS, text);
        show(build(title, message, editor, inset(field(title, editor), null), listener));
    }

    public void pickProvider(String title, String baseUrl, TextEntryListener onPreset, Runnable onCustom) {
        ProviderPreset current = ProviderPreset.forBaseUrl(baseUrl);
        ProviderPreset[] presets = ProviderPreset.values();
        List<View> rows = new ArrayList<>();
        int inset = PanelStyle.dialogPadding(this.activity);
        for (ProviderPreset preset : presets) {
            rows.add(choiceRow(this.activity, this.style, inset, preset.label(),
                    ProviderEndpoint.host(preset.baseUrl()), preset == current));
        }
        boolean custom = current == null && !baseUrl.isEmpty();
        String customHost = custom ? ProviderEndpoint.host(baseUrl) : null;
        rows.add(choiceRow(this.activity, this.style, inset, this.strings.custom(),
                (customHost != null) ? customHost : this.strings.customProviderHint(), custom));
        ArrayAdapter<View> adapter = new ArrayAdapter<View>(this.activity, 0, rows) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                return getItem(position);
            }
        };
        AlertDialog dialog = new AlertDialog.Builder(this.activity).setTitle(title)
            .setAdapter(adapter, (shown, which) -> {
                if (which < presets.length) {
                    onPreset.onSave(presets[which].baseUrl());
                } else {
                    onCustom.run();
                }
            })
            .setNegativeButton(this.strings.cancel(), null)
            .create();
        show(dialog);
    }

    public void editAddress(String title, String message, String hint, String text, TextEntryListener listener) {
        EditText editor = editor(title,
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS,
                text);
        editor.setHint(hint);
        FrameLayout field = field(title, editor);
        TextView preview = this.panel.helperText(this.style, addressHelp(text), false);
        TextView suggestion = this.style.text("", SettingsStyle.BODY_SP, this.style.accent, null);
        suggestion.setPaddingRelative(this.style.dp(PanelStyle.FIELD_TEXT_INSET_DP), 0, 0, 0);
        suggestion.setMinHeight(this.style.dp(PanelStyle.TOUCH_TARGET_DP));
        suggestion.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout content = inset(field, preview);
        content.addView(suggestion, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        AlertDialog dialog = build(title, message, editor, content, listener);
        editor.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence typed, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence typed, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable typed) {
                showAddressState(dialog, field, editor, preview, suggestion);
            }
        });
        show(dialog);
        showAddressState(dialog, field, editor, preview, suggestion);
    }

    private void showAddressState(AlertDialog dialog, FrameLayout field, EditText editor, TextView preview,
            TextView suggestion) {
        String typed = editor.getText().toString();
        preview.setText(addressHelp(typed));
        boolean savable = isSavableAddress(typed);
        preview.setTextColor(savable ? this.style.secondaryText : this.panel.danger());
        field.setActivated(!savable);
        Button save = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        if (save != null) {
            save.setEnabled(savable);
        }
        String normalized = ProviderEndpoint.normalize(typed);
        ProviderPreset preset = ProviderPreset.missingPathFor(normalized);
        if (preset == null) {
            preview.setVisibility(View.VISIBLE);
            suggestion.setVisibility(View.GONE);
            suggestion.setOnClickListener(null);
            return;
        }
        preview.setVisibility(View.GONE);
        suggestion.setText(this.strings.baseUrlUsePreset(preset.baseUrl()));
        suggestion.setVisibility(View.VISIBLE);
        suggestion.setOnClickListener((tapped) -> {
            editor.setText(preset.baseUrl());
            editor.setSelection(editor.length());
        });
    }

    static boolean isSavableAddress(String text) {
        if (text.trim().isEmpty()) {
            return true;
        }
        String normalized = ProviderEndpoint.normalize(text);
        return ProviderEndpoint.requestUrl(normalized) != null && ProviderEndpoint.allowsCleartext(normalized);
    }

    public void editMultiLine(String title, String message, String hint, String text, int maxLength,
            TextEntryListener listener) {
        EditText editor = multiLineEditor(title, text, maxLength);
        editor.setHint(hint);
        show(build(title, message, editor, inset(field(title, editor), null), listener));
    }

    public void editResettable(String title, String message, String text, int maxLength, TextEntryListener listener,
            Runnable onReset) {
        EditText editor = multiLineEditor(title, text, maxLength);
        AlertDialog dialog = build(title, message, editor, inset(field(title, editor), null), listener);
        if (onReset != null) {
            dialog.setButton(AlertDialog.BUTTON_NEUTRAL, this.strings.resetToDefault(),
                    (shown, which) -> onReset.run());
        }
        show(dialog);
    }

    public void editQuickPrompt(String title, String label, String text, QuickPromptListener listener,
            Runnable onDelete) {
        EditText labelEditor = editor(this.strings.quickPromptLabel(),
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES, label);
        labelEditor.setFilters(new InputFilter[] { new InputFilter.LengthFilter(QuickPrompt.MAX_LABEL_CHARS) });
        labelEditor.setSingleLine(true);
        EditText textEditor = multiLineEditor(this.strings.quickPromptText(), (text != null) ? text : "",
                QuickPrompt.MAX_TEXT_CHARS);
        LinearLayout content = inset(field(this.strings.quickPromptLabel(), labelEditor), null);
        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        textParams.topMargin = this.style.dp(FIELD_GAP_DP);
        content.addView(field(this.strings.quickPromptText(), textEditor), textParams);
        AlertDialog dialog = build(title, null, textEditor, content,
                (typed) -> listener.onSave(labelEditor.getText().toString(), typed));
        if (onDelete != null) {
            dialog.setButton(AlertDialog.BUTTON_NEUTRAL, this.strings.quickPromptDelete(),
                    (shown, which) -> onDelete.run());
        }
        show(dialog);
        Button save = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        TextWatcher watcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence typed, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence typed, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable typed) {
                save.setEnabled(
                        QuickPrompt.of(labelEditor.getText().toString(), textEditor.getText().toString()) != null);
            }
        };
        labelEditor.addTextChangedListener(watcher);
        textEditor.addTextChangedListener(watcher);
        watcher.afterTextChanged(null);
    }

    private EditText multiLineEditor(String title, String text, int maxLength) {
        EditText editor = editor(title, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES, null);
        editor.setFilters(new InputFilter[] { new InputFilter.LengthFilter(maxLength) });
        editor.setGravity(Gravity.TOP | Gravity.START);
        editor.setMinLines(MULTI_LINE_MIN_LINES);
        editor.setMaxLines(MULTI_LINE_MAX_LINES);
        editor.setText(text);
        editor.setSelection(editor.length());
        return editor;
    }

    public void editSecret(String title, String message, String savedHint, TextEntryListener listener,
            Runnable onRemove) {
        EditText editor = editor(title, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD, "");
        editor.setSaveEnabled(false);
        boolean saved = savedHint != null;
        if (saved) {
            editor.setHint(savedHint);
        }
        AlertDialog dialog = build(title, message, editor, inset(field(title, editor), null), (text) -> {
            cancelAutofill();
            if (!saved || !text.trim().isEmpty()) {
                listener.onSave(text);
            }
        });
        if (saved) {
            dialog.setButton(AlertDialog.BUTTON_NEUTRAL, this.strings.apiKeyRemove(), (shown, which) -> {
                cancelAutofill();
                onRemove.run();
            });
        }
        dialog.setOnDismissListener((closed) -> cancelAutofill());
        show(dialog);
    }

    static View choiceRow(Activity activity, SettingsStyle style, int horizontalInset, String title, String detail,
            boolean checked) {
        LinearLayout row = new LinearLayout(activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(style.dp(PanelStyle.TOUCH_TARGET_DP));
        int vertical = style.dp(ITEM_VERTICAL_PADDING_DP);
        row.setPaddingRelative(horizontalInset, vertical, horizontalInset, vertical);
        row.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setCheckable(true);
                info.setChecked(checked);
            }
        });
        RadioButton radio = new RadioButton(activity);
        radio.setChecked(checked);
        radio.setClickable(false);
        radio.setFocusable(false);
        radio.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        radio.setButtonTintList(ColorStateList.valueOf(checked ? style.accent : style.secondaryText));
        LinearLayout.LayoutParams radioParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        radioParams.setMarginEnd(style.dp(RADIO_GAP_DP));
        row.addView(radio, radioParams);
        LinearLayout labels = new LinearLayout(activity);
        labels.setOrientation(LinearLayout.VERTICAL);
        TextView titleView = style.text(title, SettingsStyle.BODY_SP, style.primaryText, null);
        titleView.setSingleLine(true);
        titleView.setEllipsize(TextUtils.TruncateAt.MIDDLE);
        labels.addView(titleView);
        if (!detail.isEmpty()) {
            TextView detailView = style.text(detail, PanelStyle.SUPPORTING_SP, style.secondaryText, null);
            detailView.setSingleLine(true);
            detailView.setEllipsize(TextUtils.TruncateAt.MIDDLE);
            labels.addView(detailView);
        }
        row.addView(labels, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return row;
    }

    private String addressHelp(String text) {
        String trimmed = (text != null) ? text.trim() : "";
        if (trimmed.isEmpty()) {
            return this.strings.baseUrlAddsPath();
        }
        String normalized = ProviderEndpoint.normalize(trimmed);
        if (ProviderEndpoint.requestUrl(normalized) == null) {
            return ProviderEndpoint.hasWebScheme(normalized) ? this.strings.baseUrlInvalid()
                    : this.strings.baseUrlNeedsScheme();
        }
        if (!ProviderEndpoint.allowsCleartext(normalized)) {
            return this.strings.baseUrlCleartext();
        }
        return ProviderEndpoint.endsWithCompletionsPath(normalized) ? this.strings.baseUrlRemovePath()
                : this.strings.baseUrlAddsPath();
    }

    private EditText editor(String title, int inputType, String text) {
        EditText editor = new EditText(this.activity);
        editor.setInputType(inputType);
        editor.setContentDescription(title);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            editor.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
        }
        if (text != null) {
            editor.setText(text);
            editor.setSelection(editor.length());
        }
        return editor;
    }

    private AlertDialog build(String title, String message, EditText editor, View content, TextEntryListener listener) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this.activity).setTitle(title)
            .setView(content)
            .setPositiveButton(this.strings.save(), (shown, which) -> listener.onSave(editor.getText().toString()))
            .setNegativeButton(this.strings.cancel(), null);
        if (message != null) {
            builder.setMessage(message);
        }
        AlertDialog dialog = builder.create();
        excludeFromAutofill(dialog, content);
        return dialog;
    }

    private void show(AlertDialog dialog) {
        dialog.show();
        this.panel.styleDialog(dialog, this.style);
    }

    private void excludeFromAutofill(AlertDialog dialog, View content) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return;
        }
        content.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO_EXCLUDE_DESCENDANTS);
        Window window = dialog.getWindow();
        if (window != null) {
            window.getDecorView().setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO_EXCLUDE_DESCENDANTS);
        }
    }

    private void cancelAutofill() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return;
        }
        AutofillManager autofill = this.activity.getSystemService(AutofillManager.class);
        if (autofill != null) {
            autofill.cancel();
        }
    }

    private FrameLayout field(String title, EditText editor) {
        return this.panel.outlinedField(this.style, title, editor);
    }

    private LinearLayout inset(View field, TextView preview) {
        int horizontal = PanelStyle.dialogPadding(this.activity);
        LinearLayout container = new LinearLayout(this.activity);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(horizontal, 0, horizontal, 0);
        container.addView(field, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        if (preview != null) {
            LinearLayout.LayoutParams previewParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            previewParams.topMargin = this.style.dp(PREVIEW_TOP_MARGIN_DP);
            container.addView(preview, previewParams);
        }
        return container;
    }

}
