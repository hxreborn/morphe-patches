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
package app.hxreborn.extension.protonvpn.splittunneling;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

final class SplitTunnelingBankingApps {

    static final Set<String> PACKAGES = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "ag.jup.jupiter.android", "az.kapitalbank.mbanking", "bjj.bank.digital.indo.prod", "br.com.bb.android",
            "br.com.gabba.Caixa", "br.com.intermedium", "ca.koho", "capitec.acuity.mobile.prod", "cards.uni.app.credit",
            "co.tide.tideplatform.eu", "co.uk.getmondo", "co.uk.mycashplus.maapp", "com.abacusbank.imobile",
            "com.adcb.bank", "com.afterpaymobile.uk", "com.alahli.rf", "com.alinma.retail.mobile.v4",
            "com.anna.money.app", "com.aubank.aupay.bhimupi", "com.ausmallfinancebank.amb", "com.axis.mobile",
            "com.bancodebogota.bancamovil", "com.bandhan.mBandhan", "com.bankera.wallet", "com.bankofbaroda.upi",
            "com.barclays.android.barclaysmobilebanking", "com.bbva.bbvacontigo", "com.binance.dev",
            "com.bitget.exchange", "com.bitsacard.BitsaApp", "com.bKash.customerapp", "com.bochk.bocpay",
            "com.boursorama.android.clients", "com.bunq.android", "com.canarabank.mobility",
            "com.canarabhim.upiapp.mobility", "com.chase.intl", "com.chase.sig.android", "com.cibc.android.mobi",
            "com.cimb.cimbocto", "com.cimb.sg.clicksMobile", "com.citizensbank.androidapp", "com.countingup.app",
            "com.csam.icici.bank.imobile", "com.dbs.dbspaylah", "com.dbs.sg.dbsmbanking", "com.dreamplug.androidapp",
            "com.eg.android.AlipayGphone", "com.epifi.paisa", "com.etoro.openbook", "com.fedmobile",
            "com.freecharge.android", "com.globe.gcash.android", "com.google.android.apps.nbu.paisa.user",
            "com.google.android.apps.walletnfcrel", "com.hbl.android.hblmobilebanking", "com.hdbank.dihdbank",
            "com.hdfcbank.android.now", "com.hdfcbank.payzapp", "com.imaginecurve.curve.prd", "com.infrasoft.uboi",
            "com.kasikornbank.kplus.vn", "com.kbzbank.kpaycustomer", "com.kotak.bank.mobile",
            "com.kotak811mobilebankingapp.instantsavingsupiscanandpayrecharge", "com.kraken.pay.app",
            "com.kreditbee.android", "com.kubi.kucoin", "com.kvb.mobilebanking", "com.mbmobile", "com.mexcpro.client",
            "com.mobikwik_new", "com.moneybookers.skrillpayments", "com.moneybookers.skrillpayments.neteller",
            "com.moonpay", "com.mservice.momotransfer", "com.msf.kbank.mobile", "com.myklarnamobile", "com.nbk.weyay",
            "com.nu.production", "com.ocb.liobank", "com.okinc.okex.gp", "com.papaya.blackcatcard",
            "com.payoneer.android", "com.paypal.android.p2pmobile", "com.paysend.app", "com.pbb.mypb",
            "com.phonepe.app", "com.pockit.mobile.android", "com.questrade.questmobile", "com.rbc.mobile.android",
            "com.rbs.mobile.android.natwest", "com.rbs.mobile.android.rbs", "com.rcbc.pulz", "com.remitly.androidapp",
            "com.revolut.business", "com.revolut.revolut", "com.revolut.revolutx", "com.robinhood.android",
            "com.robinhood.global", "com.sacombank.ewallet", "com.sbg.mobile.phone", "com.sbi.lotusintouch",
            "com.sbi.SBIFreedomPlus", "com.sbi.upi", "com.securitybank.bbx", "com.snapwork.hdfc", "com.snapwork.IDBI",
            "com.squareup.cash", "com.starlingbank.android", "com.suryoday.MB", "com.td", "com.tideplatform.banking",
            "com.tpb.mb.gprsandroid", "com.transfergo.android", "com.transferwise.android", "com.vakifbank.mobile",
            "com.VCB", "com.vib.myvib2", "com.vietinbank.ipay", "com.virginmoney.uk.mobile.android",
            "com.vivawallet.business", "com.vnpay.Agribank3g", "com.vnpay.bidv", "com.vnpay.vpbankonline",
            "com.wealthsimple.trade", "com.worldfirst.mobile", "com.xoom.android.app", "com.yesbank.yespaynext",
            "com.zen.application", "de.number26.android", "de.traderepublic.app", "eu.eleader.mobilebanking.nbk",
            "eu.mobile.icard", "eu.mobile.mypos", "exodusmovement.exodus", "hr.asseco.android.intesa.isbd.cib",
            "id.bmri.livin", "id.co.bri.brimo", "id.dana", "in.hsbc.hsbcindia", "in.jfs.jiofinance",
            "in.org.npci.upiapp", "invo8.meezan.mb", "iq.qicard.qipay.prod", "lt.lemonlabs.android.paysera",
            "mobile.acb.com.vn", "money.jupiter", "my.com.cimb.ngb",
            "net.inverline.bancosabadell.officelocator.android", "net.one97.paytm", "ph.allbank.mbapp",
            "ph.com.bdo.pay", "ph.com.bdo.retail", "ph.com.gotyme", "ph.com.metrobank.mcc.mbonline", "pro.bingbon.app",
            "ro.btrl.mobile", "ro.btrl.pay", "ru.ozon.fintech.finance", "sa.com.stcbank",
            "uk.co.hsbc.hsbcukmobilebanking", "uk.co.metrobankonline.mobile.android.production", "uk.co.mettle.app",
            "uk.co.santander.santanderUK", "uk.co.tsb.newmobilebank", "vivid.money", "vn.cimbbank.octo",
            "vn.com.lpb.lienviet24h", "vn.com.msb.smartBanking", "vn.com.ocb.awe", "vn.com.techcombank.bb.app",
            "vn.com.vng.zalopay", "vn.shb.mbanking", "vn.shb.saha.mbanking", "vn.tnex.consumer", "xyz.be.cake",
            "zebpay.Application")));

    private SplitTunnelingBankingApps() {

    }

}
