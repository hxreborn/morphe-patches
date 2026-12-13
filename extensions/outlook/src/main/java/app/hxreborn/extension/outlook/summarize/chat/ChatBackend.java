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
package app.hxreborn.extension.outlook.summarize.chat;

import java.util.concurrent.Executor;

import android.content.Context;

import app.hxreborn.extension.outlook.summarize.provider.KeyState;
import app.hxreborn.extension.outlook.summarize.provider.ProviderConfig;
import app.hxreborn.extension.outlook.summarize.provider.ProviderSettings;

public final class ChatBackend {

    private static final String BACKGROUND_THREAD_NAME = "hxOutlookSummary";

    private final ProviderSettings settings;

    private final ChatCallFactory callFactory;

    private final Executor backgroundExecutor;

    private final RequestLog requestLog;

    private final SavedSummaries savedSummaries;

    ChatBackend(ProviderSettings settings, ChatCallFactory callFactory, Executor backgroundExecutor,
            RequestLog requestLog, SavedSummaries savedSummaries) {
        this.settings = settings;
        this.callFactory = callFactory;
        this.backgroundExecutor = backgroundExecutor;
        this.requestLog = requestLog;
        this.savedSummaries = savedSummaries;
    }

    public static ChatBackend forContext(Context context) {
        return new ChatBackend(new ProviderSettings(context), ChatClient::new,
                (task) -> new Thread(task, BACKGROUND_THREAD_NAME).start(), RequestLog.forContext(context),
                SavedSummaries.forContext(context));
    }

    public ProviderSettings settings() {
        return this.settings;
    }

    public RequestLog requestLog() {
        return this.requestLog;
    }

    public SavedSummaries savedSummaries() {
        return this.savedSummaries;
    }

    public ChatCall newCall(ProviderConfig config) {
        return this.callFactory.create(config);
    }

    public void runInBackground(Runnable task) {
        this.backgroundExecutor.execute(task);
    }

    public static ChatFailure failureBeforeSending(ProviderConfig config) {
        if (!config.isConfigured()) {
            return ChatFailure.NOT_CONFIGURED;
        }
        if (config.keyState() == KeyState.UNREADABLE) {
            return ChatFailure.KEY_UNREADABLE;
        }
        return null;
    }

}
