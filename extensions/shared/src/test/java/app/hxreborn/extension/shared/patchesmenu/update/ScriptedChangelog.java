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

package app.hxreborn.extension.shared.patchesmenu.update;

import java.io.IOException;

import android.content.Context;

public final class ScriptedChangelog {

    public final ChangelogLoader loader;

    private final FakeTransport transport = new FakeTransport();

    private final FakeClock clock = new FakeClock();

    public ScriptedChangelog(Context context, CheckScope checkScope) {
        ChangelogCollaborators collaborators = new ChangelogCollaborators(ChangelogHistoryCache.of(context),
                this.transport, this.clock, Runnable::run, Runnable::run, new RunningRequest<ChangelogLoader>());
        this.loader = new ChangelogLoader(context, checkScope, collaborators);
    }

    public void failNext() {
        this.transport.enqueue(FakeTransport.DEV_CHANGELOG, new IOException("offline"));
    }

    public void answerNext(String body) {
        this.transport.enqueue(FakeTransport.DEV_CHANGELOG, FakeTransport.markdown(body));
    }

    public void advance(long millis) {
        this.clock.advance(millis);
    }

    public int requestCount() {
        return this.transport.requests.size();
    }

}
