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
package app.hxreborn.extension.shared.patchesmenu;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

public final class TestPatchesSettingsActivity extends PatchesSettingsActivityBase {

    private static final String KEY = "row_key";

    static boolean screenShownOnResume;

    boolean enabled = true;

    boolean optionalPatch = true;

    boolean resetSaves = true;

    boolean resetRefreshes = true;

    String resetMessage = PatchesMenuText.RESET_DESCRIPTION;

    public final List<String> extraPatchNames = new ArrayList<>();

    public boolean largeTopAppBar;

    boolean sectioned;

    String resetDeletions;

    int confirmationTheme;

    int themeRequests;

    int restarts;

    private static final int CONTENT_BOTTOM_PADDING_DP = 24;

    private static final int ROWS_PER_SECTION = 6;

    @Override
    protected boolean showScreenOnCreate() {
        return !screenShownOnResume;
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (screenShownOnResume) {
            setContentView(createScreen());
        }
    }

    @Override
    protected View createContent() {
        if (this.sectioned) {
            return createSections();
        }
        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setPadding(style().dp(app.hxreborn.extension.shared.patchesmenu.SettingsStyle.SCREEN_INSET_DP), 0,
                style().dp(app.hxreborn.extension.shared.patchesmenu.SettingsStyle.SCREEN_INSET_DP),
                style().dp(CONTENT_BOTTOM_PADDING_DP));

        LinearLayout appearance = rows().card();
        rows().switchRow(appearance, themeIconId(), settingTitle(), settingDescription(), isEnabled(),
                setting("test_setting", RestartPolicy.REQUIRED, this::isEnabled), this::setEnabled);
        addSection(column, "Appearance", appearance);

        LinearLayout about = rows().card();
        rows().actionRow(about, KEY, resetIconId(), "Reset to defaults", PatchesMenuText.RESET_DESCRIPTION,
                this::confirmReset);
        rows().valueRow(about, KEY, infoIconId(), "App version", appVersion());
        rows().valueRow(about, KEY, patchesIconId(), "Patch bundle", bundleVersion());
        addSection(column, "About", about);

        LinearLayout applied = rows().card();
        rows().patchRow(applied, KEY, 0, primaryPatchTitle(), settingDescription());
        if (optionalPatchApplied()) {
            rows().patchRow(applied, KEY, 0, optionalPatchTitle(), optionalPatchDescription());
        }
        addSection(column, "Applied patches", applied);

        LinearLayout pages = rows().card();
        rows().actionRow(pages, KEY, infoIconId(), "Open page", "", this::openTestPage);
        PageRoutes.opener(pages.getChildAt(0), "test");
        addSection(column, "Pages", pages);
        return column;
    }

    private View createSections() {
        SectionCards<TestSection> cards = new SectionCards<>(this, TestSection.class);
        for (int index = 0; index < ROWS_PER_SECTION; index++) {
            cards.addSwitch(TestSection.CHATS, new TestSwitch("Chat option " + index, true));
            cards.addSwitch(TestSection.PRIVACY, new TestSwitch("Privacy option " + index, true));
        }
        return createSectionedContent(cards.sections(), this::confirmReset);
    }

    private void openTestPage() {
        LinearLayout content = new LinearLayout(this);
        TextView body = new TextView(this);
        body.setText("Page body");
        content.addView(body);
        View page = LargeTitlePage.create(this, "Page", content);
        PageRoutes.page(page, "test");
        openPage(page);
    }

    private void addSection(LinearLayout column, String title, LinearLayout card) {
        if (card.getChildCount() == 0) {
            return;
        }
        column.addView(rows().sectionHeader(title));
        column.addView(card);
    }

    @Override
    protected void initializeSettings() {
    }

    @Override
    protected SettingsStyle createStyle() {
        return new SettingsStyle(this, false, 0, android.R.color.black, android.R.color.black, android.R.color.black,
                android.R.color.black) {
            @Override
            protected int backIconResource() {
                return 0;
            }

            @Override
            public Drawable hostIcon(int identifier, int tint) {
                return new ColorDrawable(tint);
            }
        };
    }

    @Override
    protected SettingsRows createRows(SettingsStyle style) {
        return new SettingsRows(this, style) {
            @Override
            protected void attachSwitch(LinearLayout row, boolean checked, int accent, SwitchChangeListener listener,
                    LinearLayout.LayoutParams params) {
                row.addView(new View(TestPatchesSettingsActivity.this), params);
                row.setOnClickListener((view) -> listener.onChanged(!checked));
            }
        };
    }

    private boolean isEnabled() {
        return this.enabled;
    }

    private void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    @Override
    protected boolean resetToDefaults() {
        this.enabled = true;
        return this.resetSaves;
    }

    @Override
    protected boolean refreshAfterReset() {
        return this.resetRefreshes;
    }

    @Override
    protected String resetDescription() {
        return this.resetMessage;
    }

    @Override
    protected String resetAlsoDeletes() {
        return this.resetDeletions;
    }

    @Override
    public int dialogTheme() {
        this.themeRequests++;
        return (this.confirmationTheme != 0) ? this.confirmationTheme : super.dialogTheme();
    }

    @Override
    public boolean usesLargeTopAppBar() {
        return this.largeTopAppBar;
    }

    @Override
    protected Collection<String> extraAppliedPatchNames() {
        return this.extraPatchNames;
    }

    @Override
    protected void restartApp() {
        this.restarts++;
    }

    private int themeIconId() {
        return 0;
    }

    private int resetIconId() {
        return 0;
    }

    private int infoIconId() {
        return 0;
    }

    private int patchesIconId() {
        return 0;
    }

    @Override
    protected String logTag() {
        return "test";
    }

    private String bundleVersion() {
        return "1.0";
    }

    private String settingTitle() {
        return "Test setting";
    }

    private String settingDescription() {
        return "Test description";
    }

    private String primaryPatchTitle() {
        return "First patch";
    }

    private String optionalPatchTitle() {
        return "Second patch";
    }

    private String optionalPatchDescription() {
        return "Optional description";
    }

    @Override
    protected String restartMessage() {
        return "Restart test app.";
    }

    private boolean optionalPatchApplied() {
        return this.optionalPatch;
    }

}
