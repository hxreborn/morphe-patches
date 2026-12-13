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
package app.hxreborn.extension.outlook.summarize;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import app.hxreborn.extension.outlook.settings.PatchSettings;
import app.hxreborn.extension.outlook.summarize.message.MessageSource;
import app.hxreborn.extension.outlook.summarize.panel.SummaryPanel;

@SuppressWarnings("unused")
public final class SummarizeAction {

    private final Object sheetHost;

    private SummarizeAction(Object sheetHost) {
        this.sheetHost = sheetHost;
    }

    public static Object sheetClick(Object sheetHost) {
        return new SummarizeAction(sheetHost);
    }

    public static boolean showsInSheet(Object sheetHost) {
        return showsInSheet(PatchSettings.summarizeMessagesWithAi(), isReadingPaneHost(sheetHost),
                listSelection(sheetHost));
    }

    static boolean showsInSheet(boolean enabled, boolean readingPane, Collection<?> selection) {
        return enabled && (readingPane || hasSelection(selection));
    }

    static boolean showsInSelectionMenu(boolean enabled, Collection<?> selection) {
        return enabled && hasSelection(selection);
    }

    private static boolean hasSelection(Collection<?> selection) {
        return selection != null && !selection.isEmpty();
    }

    public Object invoke(Object clicked) {
        Activity activity = (clicked instanceof View) ? activityOf(((View) clicked).getContext()) : null;
        if (!showSelection(activity, listSelection(this.sheetHost))) {
            open(activity, sheetMessage(this.sheetHost), sheetThread(this.sheetHost));
        }
        return null;
    }

    private static boolean showSelection(Activity activity, Collection<?> selection) {
        if (!hasSelection(selection)) {
            return false;
        }
        show(activity, new ListMessage(new ArrayList<>(selection), activity));
        return true;
    }

    private static List<Object> sheetThread(Object sheetHost) {
        try {
            List<?> platformMessages = sheetMessages(sheetHost);
            if (platformMessages == null) {
                return Collections.emptyList();
            }
            List<Object> thread = new ArrayList<>(platformMessages.size());
            for (Object platformMessage : platformMessages) {
                Object message = olmMessage(platformMessage);
                if (message != null) {
                    thread.add(message);
                }
            }
            return thread;
        } catch (RuntimeException ex) {
            Log.w(PatchSettings.LOG_TAG, "Reading the reading pane thread failed");
            return Collections.emptyList();
        }
    }

    private static List<Object> loadedThread(List<?> messages) {
        return (messages != null) ? new ArrayList<>(messages) : Collections.emptyList();
    }

    static Activity activityOf(Context context) {
        Context current = context;
        while (current instanceof ContextWrapper) {
            if (current instanceof Activity) {
                return (Activity) current;
            }
            current = ((ContextWrapper) current).getBaseContext();
        }
        return null;
    }

    public static void prepareMenuItem(Menu menu) {
        int id = itemId();
        if (menu == null || id == 0) {
            return;
        }
        MenuItem item = menu.findItem(id);
        if (item == null) {
            return;
        }
        item.setVisible(PatchSettings.summarizeMessagesWithAi());
    }

    public static void prepareSelectionMenu(Menu menu, Object composer) {
        int itemId = itemId();
        Collection<?> selection = actionModeSelection(composer);
        if (menu == null || selection == null || itemId == 0) {
            return;
        }
        boolean visible = showsInSelectionMenu(PatchSettings.summarizeMessagesWithAi(), selection);
        MenuItem item = menu.findItem(itemId);
        if (item != null) {
            item.setVisible(visible);
        } else if (visible) {
            addSelectionItem(menu, composer, itemId);
        }
    }

    private static void addSelectionItem(Menu menu, Object composer, int itemId) {
        Activity activity = actionModeActivity(composer);
        if (activity == null) {
            Log.w(PatchSettings.LOG_TAG, "Selection menu has no activity");
            return;
        }
        MenuItem item = menu.add(Menu.NONE, itemId, Menu.NONE, new SummaryStrings(activity).action());
        item.setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
        item.setIcon(overflowIcon(activity));
        item.setOnMenuItemClickListener((clicked) -> {
            showSelection(actionModeActivity(composer), actionModeSelection(composer));
            return true;
        });
    }

    private static Drawable overflowIcon(Context context) {
        Drawable icon = context.getDrawable(itemIcon());
        if (icon == null) {
            return null;
        }
        Drawable drawable = icon.mutate();
        Drawable frame = context.getDrawable(overflowIconFrame());
        if (frame instanceof LayerDrawable) {
            LayerDrawable layers = (LayerDrawable) frame.mutate();
            layers.setDrawableByLayerId(overflowIconLayer(), drawable);
            drawable = layers;
        }
        drawable.setTintList(context.getColorStateList(overflowIconTint()));
        return drawable;
    }

    public static boolean isSummarizeItem(MenuItem item) {
        int id = itemId();
        return item != null && id != 0 && item.getItemId() == id;
    }

    public static void openFromDialog(Activity activity, Object message, Object dialog) {
        List<Object> thread;
        try {
            thread = loadedThread(dialogThread(dialog));
        } catch (RuntimeException ex) {
            Log.w(PatchSettings.LOG_TAG, "Reading the conversation thread failed");
            thread = Collections.emptyList();
        }
        open(activity, message, thread);
    }

    private static void open(Activity activity, Object message, List<Object> thread) {
        show(activity, (message != null) ? new OpenMessage(message, thread) : null);
    }

    private static void show(Activity activity, MessageSource message) {
        if (activity == null || activity.isFinishing()) {
            Log.w(PatchSettings.LOG_TAG, "Summary panel has no activity to open in");
            return;
        }
        try {
            SummaryPanel.show(activity, message);
        } catch (RuntimeException ex) {
            Log.w(PatchSettings.LOG_TAG, "Summary panel failed to open");
        }
    }

    private static int itemId() {
        return 0;
    }

    public static Object sheetEntry(Object entriesHost) {
        return null;
    }

    private static Object sheetMessage(Object sheetHost) {
        return null;
    }

    private static List<?> sheetMessages(Object sheetHost) {
        return null;
    }

    private static Object olmMessage(Object platformMessage) {
        return null;
    }

    private static List<?> dialogThread(Object dialog) {
        return null;
    }

    private static boolean isReadingPaneHost(Object sheetHost) {
        return false;
    }

    private static Collection<?> listSelection(Object sheetHost) {
        return null;
    }

    private static Collection<?> actionModeSelection(Object composer) {
        return null;
    }

    private static Activity actionModeActivity(Object composer) {
        return null;
    }

    private static int itemIcon() {
        return 0;
    }

    private static int overflowIconFrame() {
        return 0;
    }

    private static int overflowIconLayer() {
        return 0;
    }

    private static int overflowIconTint() {
        return 0;
    }

}
