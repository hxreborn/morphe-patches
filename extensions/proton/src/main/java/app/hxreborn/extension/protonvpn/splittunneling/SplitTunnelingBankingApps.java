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
            "ag.jup.jupiter.android", "app.indie.my", "app.phantom", "app.zeusln.zeus", "atws.app",
            "az.kapitalbank.mbanking", "bjj.bank.digital.indo.prod", "br.com.bb.android", "br.com.gabba.Caixa",
            "br.com.intermedium", "ca.koho", "capitec.acuity.mobile.prod", "cards.uni.app.credit", "casa.keymaster",
            "ch.shiftcrypto.bitboxapp", "co.mona.android", "co.tide.tideplatform.eu", "co.uk.getmondo",
            "co.uk.mycashplus.maapp", "co.x1.x1card", "com.abacusbank.imobile", "com.acorns.android", "com.activehours",
            "com.adcb.bank", "com.affirm.central", "com.afterpaymobile.uk", "com.alahli.rf",
            "com.alinma.retail.mobile.v4", "com.ally.MobileBanking", "com.americanexpress.android.acctsvcs.us",
            "com.anna.money.app", "com.aubank.aupay.bhimupi", "com.ausmallfinancebank.amb", "com.axis.mobile",
            "com.bancodebogota.bancamovil", "com.bandhan.mBandhan", "com.bankera.wallet", "com.bankofbaroda.upi",
            "com.barclaycardus", "com.barclays.android.barclaysmobilebanking", "com.bbva.bbvacontigo",
            "com.bestegg.app", "com.bethpage.bethpage", "com.betterment", "com.binance.dev", "com.binance.us",
            "com.bitget.exchange", "com.bitsacard.BitsaApp", "com.bKash.customerapp", "com.bmoharris.digital",
            "com.bochk.bocpay", "com.boursorama.android.clients", "com.breez.client", "com.bunq.android",
            "com.bybit.app", "com.canarabank.mobility", "com.canarabhim.upiapp.mobility", "com.chase.intl",
            "com.chase.sig.android", "com.cibc.android.mobi", "com.cimb.cimbocto", "com.cimb.sg.clicksMobile",
            "com.citi.citimobile", "com.citizensbank.androidapp", "com.clairmail.fth", "com.coinbase.android",
            "com.coolbitx.cwsapp", "com.countingup.app", "com.creditkarma.mobile", "com.creditsesame",
            "com.csam.icici.bank.imobile", "com.current.app", "com.dave", "com.dbs.dbspaylah", "com.dbs.sg.dbsmbanking",
            "com.debank.rabbymobile", "com.devexperts.tdmobile.platform.android.thinkorswim",
            "com.discoverfinancial.mobile", "com.dreamplug.androidapp", "com.eg.android.AlipayGphone",
            "com.ellipal.wallet", "com.epifi.paisa", "com.etoro.openbook", "com.etrade.mobilepro.activity",
            "com.experian.android", "com.fedmobile", "com.fidelity.android", "com.firstdata.moneynetwork",
            "com.firstrade.android", "com.fold", "com.frec.app", "com.freecharge.android", "com.fundrise.android",
            "com.gemini.android.app", "com.globe.gcash.android", "com.golden1.mobilebanking",
            "com.google.android.apps.nbu.paisa.user", "com.google.android.apps.walletnfcrel", "com.gpshopper.moneygram",
            "com.grasshopper.mobile", "com.greenaddress.greenbits_android_wallet", "com.greendot.intuit.turbocard",
            "com.greendotcorp.go2bank", "com.greendotcorp.walmart", "com.gs.pwmdigital.external.android",
            "com.hbl.android.hblmobilebanking", "com.hdbank.dihdbank", "com.hdfcbank.android.now",
            "com.hdfcbank.payzapp", "com.hellobrigit.Brigit", "com.huntington.m", "com.ifs.banking.fiid1649",
            "com.ig.tastyworks.app", "com.imaginecurve.curve.prd", "com.infonow.bofa", "com.infrasoft.uboi",
            "com.jpm.sig.android", "com.kasikornbank.kplus.vn", "com.kbzbank.kpaycustomer", "com.key.android",
            "com.keystone.wallet", "com.kikoff", "com.konylabs.capitalone", "com.kotak.bank.mobile",
            "com.kotak811mobilebankingapp.instantsavingsupiscanandpayrecharge", "com.kraken.invest.app",
            "com.kraken.pay.app", "com.kreditbee.android", "com.kubi.kucoin", "com.kvb.mobilebanking",
            "com.ledger.live", "com.livingroomofsatoshi.wallet", "com.lonoperationsllc.breadmobile",
            "com.m1finance.android", "com.marcus.android", "com.masterworks", "com.mbmobile", "com.meetalbert",
            "com.meetcleo.cleo", "com.mercury.bank", "com.mexcpro.client", "com.ml.mobile.edge", "com.mobikwik_new",
            "com.mobile.lightspeed", "com.mobile.lightspeedlst", "com.mobilecreditcards",
            "com.moneybookers.skrillpayments", "com.moneybookers.skrillpayments.neteller", "com.moneylion",
            "com.moomoo.trade", "com.moonpay", "com.morganstanley.clientmobile.prod", "com.mservice.momotransfer",
            "com.msf.kbank.mobile", "com.mtb.mbanking.sc.retail.prod", "com.myklarnamobile", "com.navyfederal.android",
            "com.nbk.weyay", "com.netspend.product.android", "com.nexowallet", "com.novo.android", "com.ntrs.ecp",
            "com.nu.production", "com.ocb.liobank", "com.okinc.okex.gp", "com.okx.wallet", "com.onedebit.chime",
            "com.onefinance.one", "com.papaya.blackcatcard", "com.participantmobileapp", "com.payoneer.android",
            "com.paypal.android.p2pmobile", "com.paypal.merchant.client", "com.paysend.app", "com.pbb.mypb",
            "com.petalcard.petal", "com.phonepe.app", "com.plutus.wallet", "com.pnc.ecommerce.mobile",
            "com.pockit.mobile.android", "com.possible_mobile", "com.projectfinance.android.dcu",
            "com.prosper.android.investorapp", "com.prosper.borrower.mobile", "com.prosper.cardhub", "com.public.app",
            "com.pwb.android.app.PwbMobileWebView", "com.q2e.firsttradeunionbank3351.mobile.production",
            "com.quadpay.quadpay", "com.questrade.questmobile", "com.quickenloans.myql", "com.rbc.mobile.android",
            "com.rbs.mobile.android.natwest", "com.rbs.mobile.android.rbs", "com.rcbc.pulz", "com.regions.mobbanking",
            "com.relayfi.relay", "com.remitly.androidapp", "com.revolut.business", "com.revolut.revolut",
            "com.revolut.revolutx", "com.ria.moneytransfer", "com.river.riverapp", "com.robinhood.android",
            "com.robinhood.global", "com.sacombank.ewallet", "com.samsung.android.spay", "com.sbg.mobile.phone",
            "com.sbi.lotusintouch", "com.sbi.SBIFreedomPlus", "com.sbi.upi", "com.schwab.mobile",
            "com.securitybank.bbx", "com.selflender.thor", "com.sezzle.sezzlemobile", "com.snapwork.hdfc",
            "com.snapwork.IDBI", "com.sofi.mobile", "com.sovereign.santander", "com.squareup.cash",
            "com.starlingbank.android", "com.stash.stashinvest", "com.step.step", "com.suryoday.MB",
            "com.swanbitcoin.android", "com.syf.mysynchrony", "com.syf.synchronybank", "com.td",
            "com.tideplatform.banking", "com.titannative", "com.tomocredit.boost", "com.tpb.mb.gprsandroid",
            "com.tradestation.MobileTrading", "com.transfergo.android", "com.transferwise.android", "com.truebill",
            "com.truist.mobile", "com.unchained.Unchained", "com.upgrademobile", "com.uphold.wallet",
            "com.upstart.mobile", "com.usaa.mobile.android.usaa", "com.usbank.mobilebanking", "com.vakifbank.mobile",
            "com.vanguard", "com.varomoney.bank", "com.VCB", "com.venmo", "com.vib.myvib2", "com.vietinbank.ipay",
            "com.virginmoney.uk.mobile.android", "com.vivawallet.business", "com.vnpay.Agribank3g", "com.vnpay.bidv",
            "com.vnpay.vpbankonline", "com.wallet.crypto.trustapp", "com.wealthfront", "com.wealthsimple.trade",
            "com.westernunion.android.mtapp", "com.westernunion.oneapp.us", "com.wf.wellsfargomobile",
            "com.worldfirst.mobile", "com.xoom.android.app", "com.yesbank.yespaynext", "com.yieldstreet",
            "com.zen.application", "de.number26.android", "de.traderepublic.app", "eu.eleader.mobilebanking.nbk",
            "eu.mobile.icard", "eu.mobile.mypos", "exodusmovement.exodus", "finance.empower",
            "fr.acinq.phoenix.mainnet", "global.safe.mobileapp", "hr.asseco.android.intesa.isbd.cib", "id.bmri.livin",
            "id.co.bri.brimo", "id.dana", "im.argent.contractwalletclient", "im.token.app", "in.hsbc.hsbcindia",
            "in.jfs.jiofinance", "in.org.npci.upiapp", "inc.zerofinancial.level", "invo8.meezan.mb",
            "io.aquawallet.android", "io.atomicwallet", "io.bluewallet.bluewallet", "io.ledn.app", "io.metamask",
            "io.muun.apollo", "io.ngrave.liquid", "io.nunchuk.android", "io.safepal.wallet", "io.trezor.suite",
            "io.zerion.android", "iq.qicard.qipay.prod", "lili.co", "lt.lemonlabs.android.paysera", "me.greenlight",
            "me.rainbow", "mobile.acb.com.vn", "money.jupiter", "my.com.cimb.ngb", "net.bitstamp.app",
            "net.inverline.bancosabadell.officelocator.android", "net.one97.paytm", "org.alliant.mobile",
            "org.becu.androidapp", "org.bluevine.depositapp", "org.dayup.stocks", "org.electrum.electrum",
            "org.penfed.mobile.banking", "org.schoolsfirstfcu.mobile.banking.isam", "org.toshi", "ph.allbank.mbapp",
            "ph.com.bdo.pay", "ph.com.bdo.retail", "ph.com.gotyme", "ph.com.metrobank.mcc.mbonline", "pro.bingbon.app",
            "ro.btrl.mobile", "ro.btrl.pay", "ru.ozon.fintech.finance", "sa.com.stcbank", "so.onekey.app.wallet",
            "uk.co.hsbc.hsbcukmobilebanking", "uk.co.metrobankonline.mobile.android.production", "uk.co.mettle.app",
            "uk.co.santander.santanderUK", "uk.co.tsb.newmobilebank", "us.groundfloor.merlin", "us.hsbc.hsbcus",
            "vip.mytokenpocket", "vivid.money", "vn.cimbbank.octo", "vn.com.lpb.lienviet24h", "vn.com.msb.smartBanking",
            "vn.com.ocb.awe", "vn.com.techcombank.bb.app", "vn.com.vng.zalopay", "vn.shb.mbanking",
            "vn.shb.saha.mbanking", "vn.tnex.consumer", "world.bitkey.app", "xyz.be.cake", "zapsolutions.strike",
            "zebpay.Application")));

    private SplitTunnelingBankingApps() {

    }

}
