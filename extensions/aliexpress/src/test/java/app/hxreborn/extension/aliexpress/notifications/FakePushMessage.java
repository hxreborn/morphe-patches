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
package app.hxreborn.extension.aliexpress.notifications;

import java.util.Map;

final class FakePushMessage implements PushMessage {

    private final String type;

    private final String trackingData;

    private final Map<String, String> arguments;

    FakePushMessage(String type, String trackingData) {
        this(type, trackingData, null);
    }

    FakePushMessage(String type, String trackingData, Map<String, String> arguments) {
        this.type = type;
        this.trackingData = trackingData;
        this.arguments = arguments;
    }

    @Override
    public boolean patch_isPromotion() {
        return "icbu_ae_promotion".equals(this.type);
    }

    @Override
    public boolean patch_isTrendAlert() {
        return "icbu_ae_trends_alert".equals(this.type);
    }

    @Override
    public boolean patch_isOrderMsg() {
        return "icbu_ae_order_msg".equals(this.type);
    }

    @Override
    public boolean patch_isOrderStatusMsg() {
        return "icbu_ae_order".equals(this.type);
    }

    @Override
    public String patch_getSeid() {
        return this.trackingData;
    }

    @Override
    public Map<String, String> patch_getArgs() {
        return this.arguments;
    }

}
