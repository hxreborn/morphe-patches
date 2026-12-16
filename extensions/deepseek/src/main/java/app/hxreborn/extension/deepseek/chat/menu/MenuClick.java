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
package app.hxreborn.extension.deepseek.chat.menu;

import java.lang.ref.WeakReference;

@SuppressWarnings("unused")
public final class MenuClick {

    private final WeakReference<Object> message;

    private final WeakReference<Object> session;

    private final MenuAction action;

    MenuClick(Object message, Object session, MenuAction action) {
        this.message = new WeakReference<>(message);
        this.session = new WeakReference<>(session);
        this.action = action;
    }

    public Object run() {
        Object clickedMessage = this.message.get();
        if (clickedMessage != null) {
            this.action.run(clickedMessage, this.session.get());
        }
        return null;
    }

}
