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
package app.hxreborn.extension.imo.deleted;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public final class KeptDeletedMessagesTest {

    @Test
    public void keepsReceivedMessagesDeletedForEveryone() {
        assertTrue(KeptDeletedMessages.isDeletedBySender("RECEIVED", "REVOKE"));
    }

    @Test
    public void deletesMessagesTheUserDeletedOnAnotherDevice() {
        assertFalse(KeptDeletedMessages.isDeletedBySender("SENT", "REVOKE"));
        assertFalse(KeptDeletedMessages.isDeletedBySender("RECEIVED", "SYNC_DELETE"));
    }

    @Test
    public void deletesExpiredAndBurntMessages() {
        assertFalse(KeptDeletedMessages.isDeletedBySender("RECEIVED", "AUTO_DELETE"));
        assertFalse(KeptDeletedMessages.isDeletedBySender("RECEIVED", "BURNT"));
    }

    @Test
    public void deletesWhenTheDeletionHasNoDirectionOrType() {
        assertFalse(KeptDeletedMessages.isDeletedBySender(null, null));
    }

    @Test
    public void doesNotKeepAMissingMessage() {
        assertFalse(KeptDeletedMessages.keep(null, "RECEIVED", "REVOKE"));
        assertFalse(KeptDeletedMessages.isKept(null));
    }

}
