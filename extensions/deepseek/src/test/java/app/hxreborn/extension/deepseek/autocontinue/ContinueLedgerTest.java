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
package app.hxreborn.extension.deepseek.autocontinue;

import org.junit.Assert;
import org.junit.Test;

public final class ContinueLedgerTest {

    private static final int MAX_CONTINUES = 3;

    private static final long MIN_GAP_MS = 1000;

    private static final int CAPACITY = 2;

    private static final String REPLY = "session:7";

    @Test
    public void allowTheFirstContinue() {
        ContinueLedger ledger = new ContinueLedger(MAX_CONTINUES, MIN_GAP_MS, CAPACITY);

        Assert.assertTrue(ledger.tryContinue(REPLY, 0));
    }

    @Test
    public void refuseAContinueInsideTheGap() {
        ContinueLedger ledger = new ContinueLedger(MAX_CONTINUES, MIN_GAP_MS, CAPACITY);
        ledger.tryContinue(REPLY, 0);

        Assert.assertFalse(ledger.tryContinue(REPLY, MIN_GAP_MS - 1));
    }

    @Test
    public void allowAContinueAfterTheGap() {
        ContinueLedger ledger = new ContinueLedger(MAX_CONTINUES, MIN_GAP_MS, CAPACITY);
        ledger.tryContinue(REPLY, 0);

        Assert.assertTrue(ledger.tryContinue(REPLY, MIN_GAP_MS));
    }

    @Test
    public void refuseAContinueInsideTheGapWithoutCountingIt() {
        ContinueLedger ledger = new ContinueLedger(MAX_CONTINUES, MIN_GAP_MS, CAPACITY);
        ledger.tryContinue(REPLY, 0);
        ledger.tryContinue(REPLY, 1);
        ledger.tryContinue(REPLY, 2);

        Assert.assertTrue(ledger.tryContinue(REPLY, MIN_GAP_MS));
        Assert.assertTrue(ledger.tryContinue(REPLY, 2 * MIN_GAP_MS));
    }

    @Test
    public void stopAtTheCapForOneReply() {
        ContinueLedger ledger = new ContinueLedger(MAX_CONTINUES, MIN_GAP_MS, CAPACITY);
        for (int attempt = 0; attempt < MAX_CONTINUES; attempt++) {
            Assert.assertTrue(ledger.tryContinue(REPLY, attempt * MIN_GAP_MS));
        }

        Assert.assertFalse(ledger.tryContinue(REPLY, MAX_CONTINUES * MIN_GAP_MS));
    }

    @Test
    public void countEachReplySeparately() {
        ContinueLedger ledger = new ContinueLedger(1, MIN_GAP_MS, CAPACITY);
        ledger.tryContinue(REPLY, 0);

        Assert.assertTrue(ledger.tryContinue("session:9", 0));
    }

    @Test
    public void startOverAfterAReset() {
        ContinueLedger ledger = new ContinueLedger(1, MIN_GAP_MS, CAPACITY);
        ledger.tryContinue(REPLY, 0);
        ledger.reset(REPLY);

        Assert.assertTrue(ledger.tryContinue(REPLY, 1));
    }

    @Test
    public void forgetTheOldestReplyBeyondTheCapacity() {
        ContinueLedger ledger = new ContinueLedger(1, MIN_GAP_MS, CAPACITY);
        ledger.tryContinue("a", 0);
        ledger.tryContinue("b", 0);
        ledger.tryContinue("c", 0);

        Assert.assertTrue(ledger.tryContinue("a", 0));
        Assert.assertFalse(ledger.tryContinue("c", 0));
    }

}
