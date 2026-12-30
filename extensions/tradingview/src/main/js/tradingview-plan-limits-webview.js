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
(function () {
  if (window.hxPlanLimits) return;
  window.hxPlanLimits = true;
  var CHART_HOST = 'widgetdata.tradingview.com';
  var REPLAY_HOST = 'history-data.tradingview.com';
  var BACKUP_HOST_DELAY_MS = 1500;
  var HOST_RETRY_MS = 30000;
  var REPLAY_SESSION_TIMEOUT_MS = 15000;
  var REPLAY_ANSWER_TIMEOUT_MS = 5000;
  var REPLAY_CONNECT_DELAY_MS = 100;
  var RELATED_UPDATES_WINDOW_MS = 250;
  var REPLAY_PREFIX = '{"m":"replay_';
  var REPLAY_CREATE_PREFIX = '{"m":"replay_create_session"';
  var REPLAY_DELETE_PREFIX = '{"m":"replay_delete_session"';
  var SERVER_LIMITED_FEATURES = [
    'BAR_REPLAY_1S', 'BAR_REPLAY_1T',
    'SERVER_SIDE_ALERTS', 'NEWS_ALERTS', 'ALERTS_AI_CREATION', 'ALERTS_MULTICONDITIONS', 'ALERTS_ON_SECONDS',
    'ALERTS_NO_EXPIRATION', 'ALERTS_WEBHOOK', 'ALERTS_ON_EARNINGS', 'ALERTS_ON_FUNDAMENTAL_METRICS',
    'MULTIPLE_WATCHLISTS', 'IMPORT_WATCHLISTS', 'WATCHLIST_SYMBOLS',
    'MULTICOLOR_FLAGGED_SYMBOLS', 'MULTIFLAGGED_SYMBOLS_LISTS'
  ];
  var serverPlanFeatures = {};
  var barTools = null;
  var NativeWebSocket = window.WebSocket;
  var FRAME = '~m~';
  var LOOKBACK_BARS = 1500;
  var FULL_HISTORY_RANGE = 'r,0:1';
  var LONGEST_RESOLUTION = '12M';
  var DEPTH_SESSION_PREFIX = 'hx_depth_';
  var SERVER_MINUTES = [240, 180, 120, 60, 45, 30, 15, 5, 3, 1];
  var MINUTE_AND_HOUR_UNITS = ['', 'h'];
  var FIRST_BARS = 300;
  var MOST_BARS = 10000;
  var FUTURE_BARS = 10;
  var MOST_FUTURE_BARS = 1000;
  var MISSING_PLOT_VALUE = 1e100;
  var FINAL_INDICATOR_DELAY_MS = 2000;
  var RELOAD_TURNAROUND = 'hx_reload';
  var SESSION_WITH_MIDDAY_BREAK = /[,U]/;
  var SPREAD_SYMBOL = /[*\/^+]|:.*-.*:/;
  var REFUSED_INDICATOR = "This indicator isn't available on this interval";
  var EVENT_INDICATORS = ['Dividends', 'Splits', 'Earnings', 'BarSetContinuousRollDates'];
  var COMPARE_VALUES = {
    open: function (values) { return values[0]; },
    high: function (values) { return Math.max.apply(null, values); },
    low: function (values) { return Math.min.apply(null, values); },
    close: function (values) { return values[values.length - 1]; }
  };
  var LOCAL_COMMANDS = ['replay_step', 'replay_start', 'replay_stop', 'replay_reset'];
  function localReplaySeconds(resolution) {
    if (serverAllows('BAR_REPLAY_INTRADAY') || !/^\d+$/.test(resolution)) return 0;
    return Number(resolution) * 60;
  }
  function decodeFrames(data) {
    var bodies = [];
    while (data) {
      var end = data.indexOf(FRAME, FRAME.length);
      var length = Number(data.substring(FRAME.length, end));
      if (data.indexOf(FRAME) !== 0 || end < 0 || !(length >= 0) || end + FRAME.length + length > data.length) return null;
      bodies.push(data.substr(end + FRAME.length, length));
      data = data.substring(end + FRAME.length + length);
    }
    return bodies;
  }
  function encodeFrames(bodies) {
    var data = '';
    for (var i = 0; i < bodies.length; i++) data += FRAME + bodies[i].length + FRAME + bodies[i];
    return data;
  }
  function frame(method, params) {
    return encodeFrames([JSON.stringify({m: method, p: params})]);
  }
  function replaceFrames(data, replacementsOf) {
    var bodies = decodeFrames(data);
    if (!bodies) return data;
    var replaced = [];
    bodies.forEach(function (body) {
      var message = body.charAt(0) === '{' ? parseMessage(body) : null;
      replaced = replaced.concat(message ? replacementsOf(message, body) : body);
    });
    return encodeFrames(replaced);
  }
  function filterFrames(data, keep) {
    return replaceFrames(data, function (message, body) { return keep(message, body) || []; });
  }
  function translateFrames(data, translate) {
    return replaceFrames(data, function (message, body) {
      if (!message.m) return body;
      return translate(message).map(function (result) { return result === message ? body : JSON.stringify(result); });
    });
  }
  function timescale(index, zoffset, changes, marks) {
    return {index: index, zoffset: zoffset, changes: changes, marks: marks, index_diff: [], last_session_switches: {}};
  }
  function parseMessage(body) {
    try { return originalParse(body); } catch (e) { return null; }
  }
  function serverAllows(feature) {
    var plan = (window.user && window.user.pro_plan) || 'free';
    return !!serverPlanFeatures[plan] && !!serverPlanFeatures[plan][feature];
  }
  function finerResolutions(resolution) {
    var minutes = Number(resolution);
    if (serverAllows('CUSTOM_INTERVALS') || !/^\d+$/.test(resolution) || SERVER_MINUTES.indexOf(minutes) >= 0) return [];
    return SERVER_MINUTES.filter(function (finer) { return minutes % finer === 0; }).map(String);
  }
  function findPageExport(load, name) {
    var declaration = new RegExp('[{,]' + name + ':\\(\\)=>');
    for (var id in load.m) if (declaration.test(Function.prototype.toString.call(load.m[id]))) return load(id)[name];
  }
  function loadBarTools() {
    if (barTools || !window.webpackChunktradingview) return barTools;
    try {
      var load;
      window.webpackChunktradingview.push([[Symbol()], {}, function (require) { load = require; }]);
      var tools = {newBarBuilder: findPageExport(load, 'newBarBuilder'), SessionInfo: findPageExport(load, 'SessionInfo')};
      if (tools.newBarBuilder && tools.SessionInfo) barTools = tools;
    } catch (e) {}
    return barTools;
  }
  function barSpans(symbol, resolution) {
    var hours = (symbol.subsessions || []).find(function (subsession) { return subsession.id === symbol.subsession_id; });
    var corrections = symbol.corrections || (hours && hours['session-correction']);
    var session = new barTools.SessionInfo(symbol.timezone, symbol.session, symbol.session_holidays, corrections);
    var builder = barTools.newBarBuilder(resolution, session, session);
    var spans = new Map();
    var span = {start: 0, end: 0};
    function findSpan(time) {
      if (span.start <= time && time < span.end) return span;
      builder.moveTo(time * 1000);
      var index = builder.indexOfBar(time * 1000);
      return index < 0 ? {start: time, end: time + 60 * resolution}
        : {start: builder.startOfBar(index) / 1000, end: builder.endOfBar(index) / 1000};
    }
    return function (time) {
      if (!spans.has(time)) spans.set(time, findSpan(time));
      span = spans.get(time);
      return span;
    };
  }
  function lowerBound(sorted, value) {
    var low = 0;
    var high = sorted.length;
    while (low < high) {
      var middle = (low + high) >> 1;
      if (sorted[middle] < value) low = middle + 1;
      else high = middle;
    }
    return low;
  }
  function mergeCandles(candles) {
    var merged = candles[0].slice();
    for (var i = 1; i < candles.length; i++) {
      merged[2] = Math.max(merged[2], candles[i][2]);
      merged[3] = Math.min(merged[3], candles[i][3]);
      merged[4] = candles[i][4];
      if (merged.length > 5) merged[5] += candles[i][5];
    }
    return merged;
  }
  function pageIndicator(id) {
    var charts = (window.TradingViewApi && window.TradingViewApi._chartWidgetCollection.getAll()) || [];
    for (var i = 0; i < charts.length; i++) {
      var source = charts[i].hasModel() && charts[i].model().model().dataSourceForId(id);
      if (source) return source.metaInfo();
    }
    return null;
  }
  function usesOtherIndicator(inputs) {
    return Object.values(inputs).some(function (input) { return /\$\d+$/.test(input && input.t === 'source' ? input.v : input); });
  }
  function describeIndicator(study, seriesId) {
    var name = study.type.split('@')[0];
    if (study.parent !== seriesId || usesOtherIndicator(study.inputs)) return {kind: 'refused'};
    if (EVENT_INDICATORS.indexOf(name) >= 0) return {kind: 'events'};
    if (name === 'Volume') return {kind: 'volume'};
    if (name === 'Overlay') return {kind: 'candles'};
    if (name === 'Compare' && study.inputs.source in COMPARE_VALUES) return {kind: 'compare', pick: COMPARE_VALUES[study.inputs.source]};
    var indicator = name === 'Script' && pageIndicator(study.id);
    var timeframe = indicator && indicator.inputs.find(function (input) { return input.isMTFResolution; });
    var gaps = indicator && indicator.inputs.find(function (input) { return input.isMTFGaps; });
    if (!timeframe || !gaps || !study.inputs[timeframe.id]) return {kind: 'refused'};
    return {kind: 'timeframe', timeframe: timeframe.id, gaps: gaps.id, followsChart: !study.inputs[timeframe.id].v};
  }
  function inputsForResolution(study, resolution) {
    var indicator = study.indicator;
    if (indicator.kind !== 'timeframe' || !indicator.followsChart) return study.inputs;
    var inputs = Object.assign({}, study.inputs);
    function setValue(id, value) { inputs[id] = Object.assign({}, inputs[id], {v: value}); }
    setValue(indicator.timeframe, resolution);
    setValue(indicator.gaps, false);
    return inputs;
  }
  function createBuiltChart(series, studies, symbolOf) {
    var ratio = Number(series.resolution) / Number(series.finer);
    var spanOf = null;
    var finerSpanOf = null;
    var finerTimes, finerMarks, bars, studyBars, pointsets, starts, positions, firstIndex, marks, lastBarTime, firstFinerIndex, lastFinerIndex, heldTimeframe;
    function reset() {
      finerTimes = {};
      finerMarks = {};
      bars = {};
      studyBars = {};
      pointsets = {};
      starts = [];
      positions = {};
      firstIndex = 0;
      marks = [];
      lastBarTime = 0;
      firstFinerIndex = Infinity;
      lastFinerIndex = -Infinity;
      heldTimeframe = null;
    }
    reset();
    function addRow(groups, row, isLive) {
      var time = row.v[0];
      var span = spanOf(time);
      var group = groups[span.start] || (groups[span.start] = {end: span.end, rows: {}});
      group.rows[time] = {v: row.v, isFinal: isLive || finerSpanOf(time).end >= span.end};
      return span.start;
    }
    function rowValues(group) {
      return Object.values(group.rows).map(function (row) { return row.v; });
    }
    function candleAt(start) {
      return mergeCandles(rowValues(bars[start]));
    }
    function timeframeValue(study, groups, start) {
      var last = Object.values(groups[start] ? groups[start].rows : {}).pop();
      if (last && (last.isFinal || !study.indicator.followsChart)) return last.v;
      var next = study.indicator.followsChart && groups[starts[positions[start] - firstIndex + 1]];
      var first = next && Object.values(next.rows)[0];
      return first && !first.isFinal ? first.v : null;
    }
    function volumeValues(study, groups) {
      var order = Object.keys(groups).map(Number);
      var volumes = [];
      var isFirstWhole = order.length > 0 && Number(Object.keys(groups[order[0]].rows)[0]) === order[0];
      function volumeAt(offset) {
        if (volumes[offset] === undefined) volumes[offset] = groupVolume(groups[order[offset]]);
        return volumes[offset];
      }
      return function (start) {
        if (!groups[start] || !bars[start]) return null;
        var candle = candleAt(start);
        var before = starts[positions[start] - firstIndex - 1];
        var reference = study.inputs.col_prev_close && bars[before] ? candleAt(before)[4] : candle[1];
        var end = lowerBound(order, start) + 1;
        var from = end - study.inputs.length;
        var hasAverage = from > 0 || (from === 0 && isFirstWhole);
        var total = 0;
        for (var offset = Math.max(from, 0); offset < end; offset++) total += volumeAt(offset);
        return [start, volumeAt(end - 1), candle[4] < reference ? 1 : 0, hasAverage ? total / study.inputs.length : MISSING_PLOT_VALUE];
      };
    }
    function groupVolume(group) {
      return rowValues(group).reduce(function (sum, values) { return sum + values[1]; }, 0);
    }
    function studyValues(study) {
      var groups = studyBars[study.id] || {};
      var kind = study.indicator.kind;
      if (kind === 'volume') return volumeValues(study, groups);
      return function (start) {
        if (kind === 'timeframe') return timeframeValue(study, groups, start);
        if (!groups[start]) return null;
        var values = rowValues(groups[start]);
        if (kind === 'candles') return mergeCandles(values);
        if (kind === 'compare') return [start, study.indicator.pick(values.map(function (value) { return value[1]; }))];
        return values[values.length - 1];
      };
    }
    function rowAt(start, values) {
      return {i: positions[start], v: [start].concat(values.slice(1))};
    }
    function builtIndex(finerIndex) {
      if (typeof finerIndex !== 'number' || !starts.length) return finerIndex;
      var last = firstIndex + starts.length - 1;
      if (finerIndex > lastFinerIndex) return last + Math.ceil((finerIndex - lastFinerIndex) / ratio);
      if (finerTimes[finerIndex] === undefined) return firstIndex - Math.ceil((firstFinerIndex - finerIndex) / ratio);
      var index = positions[spanOf(finerTimes[finerIndex]).start];
      return index === undefined ? firstIndex - 1 : index;
    }
    function recordTime(index, time) {
      finerTimes[index] = time;
      firstFinerIndex = Math.min(firstFinerIndex, index);
    }
    function buildPointset(pointset) {
      return {plots: pointset.plots.map(function (plot) {
        return {index: plot.index, value: [builtIndex(plot.value[0])].concat(plot.value.slice(1))};
      }), t: pointset.t};
    }
    function recordTimes(scale) {
      if (!scale) return;
      var changes = scale.changes || [];
      changes.forEach(function (time, offset) { recordTime(scale.index + offset, time); });
      var end = scale.index + changes.length - 1;
      if (changes.length && scale.index >= 0) {
        for (var index = end + 1; index <= lastFinerIndex; index++) {
          delete finerTimes[index];
          delete finerMarks[index];
        }
        lastFinerIndex = end;
      }
      (scale.marks || []).forEach(function (mark) { finerMarks[mark[2]] = mark; });
    }
    function updateTimeline() {
      var nextStarts = [];
      var nextMarks = [];
      var weight = 0;
      var current = null;
      Object.keys(finerTimes).map(Number).sort(function (a, b) { return a - b; }).forEach(function (index) {
        var time = finerTimes[index];
        var mark = finerMarks[index] || [0, time];
        var start = spanOf(time).start;
        weight = Math.max(weight, mark[0]);
        if (start === current) return;
        var isWhole = current !== null || time === start;
        current = start;
        if (isWhole) {
          nextStarts.push(start);
          nextMarks.push([weight, mark[1] - time + start]);
        }
        weight = 0;
      });
      var added = Math.max(0, nextStarts.indexOf(starts[0]));
      var kept = 0;
      while (kept < starts.length && starts[kept] === nextStarts[added + kept]) kept++;
      var scales = [];
      var tail = nextStarts.slice(added + kept);
      if (added) scales.push({index: firstIndex - added, changes: nextStarts.slice(0, added)});
      if (tail.length) scales.push({index: firstIndex + kept, changes: tail});
      var previousMarks = marks;
      firstIndex -= added;
      starts = nextStarts;
      positions = {};
      starts.forEach(function (start, offset) { positions[start] = firstIndex + offset; });
      marks = nextMarks.map(function (mark, offset) { return [mark[0], mark[1], firstIndex + offset]; });
      if (!scales.length && JSON.stringify(marks) !== JSON.stringify(previousMarks)) scales.push({index: firstIndex, changes: []});
      return scales;
    }
    function buildScale(scale) {
      return timescale(scale.index, -firstIndex, scale.changes, marks);
    }
    function buildSourceUpdate(source, key, touched, valueAt, turnaround) {
      var rows = [];
      Object.keys(touched).map(Number).sort(function (a, b) { return a - b; }).forEach(function (start) {
        var values = positions[start] === undefined ? null : valueAt(start);
        if (values) rows.push(rowAt(start, values));
      });
      if (!rows.length && !source) return null;
      var nonSeries = (source && source.ns) || {d: '', indexes: 'nochange'};
      var update = {ns: {d: nonSeries.d, indexes: nonSeries.indexes === 'nochange' ? 'nochange' : []}, t: turnaround};
      update[key] = rows;
      return update;
    }
    function lastBarStart() {
      return lastBarTime && spanOf(lastBarTime).start;
    }
    function belongsHere(turnaround) {
      return turnaround === series.turnaround || String(turnaround).indexOf(series.turnaround + '_') === 0;
    }
    function prepareSpans() {
      if (SESSION_WITH_MIDDAY_BREAK.test(symbolOf().session) && series.finer > 60) throw new Error('Indicators skip bars around a midday break');
      spanOf = barSpans(symbolOf(), series.resolution);
      finerSpanOf = barSpans(symbolOf(), series.finer);
    }
    function translateData(message) {
      var sources = message.p[1];
      var scale = message.m === 'timescale_update' ? message.p[2] : null;
      if (scale && !scale.changes.length && !scale.marks.length && !(scale.index_diff || []).length) {
        reset();
        return [message];
      }
      if (!spanOf) prepareSpans();
      var touched = {};
      var hasNewTimes = !!scale;
      var openBar = lastBarStart();
      recordTimes(scale);
      for (var id in sources) {
        var source = sources[id];
        if (source.plots) pointsets[id] = {source: source, sent: null};
        else if (!belongsHere(source.t)) continue;
        else if (id === series.id) {
          hasNewTimes = hasNewTimes || (source.s || []).some(isNewTime);
          touched[id] = recordBars(source.s || []);
        }
        else if (studies[id] && studies[id].indicator.kind !== 'refused') touched[id] = recordStudy(studies[id], source);
      }
      if (openBar && lastBarStart() > openBar) series.onBarClosed();
      var scales = hasNewTimes ? updateTimeline() : [];
      touchAddedBars(scales, touched);
      var updates = {};
      if (touched[series.id]) {
        var built = buildSourceUpdate(sources[series.id], 's', touched[series.id], candleAt, series.turnaround);
        if (built) {
          if (touched[series.id][lastBarStart()]) built.lbs = {bar_close_time: bars[lastBarStart()].end};
          updates[series.id] = built;
        }
      }
      for (var studyId in touched) {
        if (studyId === series.id) continue;
        var update = buildSourceUpdate(sources[studyId], 'st', touched[studyId], studyValues(studies[studyId]), studies[studyId].shownTurnaround);
        if (update) updates[studyId] = update;
      }
      for (var pointsetId in pointsets) {
        var pointset = buildPointset(pointsets[pointsetId].source);
        var text = JSON.stringify(pointset);
        if (text !== pointsets[pointsetId].sent) updates[pointsetId] = pointset;
        pointsets[pointsetId].sent = text;
      }
      var messages = scales.map(function (change, offset) {
        return {m: 'timescale_update', p: [message.p[0], offset === scales.length - 1 ? updates : {}, buildScale(change)]};
      });
      if (!scales.length && Object.keys(updates).length) messages.push({m: 'du', p: [message.p[0], updates]});
      if (scales.length && heldTimeframe) messages = messages.concat(translateTimeframe(heldTimeframe));
      return messages;
    }
    function isNewTime(row) {
      return finerTimes[row.i] !== row.v[0];
    }
    function recordBars(rows) {
      var touched = {};
      rows.forEach(function (row) {
        lastFinerIndex = Math.max(lastFinerIndex, row.i);
        recordTime(row.i, row.v[0]);
        lastBarTime = Math.max(lastBarTime, row.v[0]);
        if (finerSpanOf(row.v[0]).end > spanOf(row.v[0]).end) throw new Error('A finer candle crosses the end of a bar');
        touched[addRow(bars, row, true)] = true;
      });
      return touched;
    }
    function recordStudy(study, source) {
      var groups = studyBars[study.id] || (studyBars[study.id] = {});
      var rows = source.st || [];
      var touched = {};
      if (rows.length && study.isRecalculated) {
        study.isRecalculated = false;
        study.liveFrom = lastBarTime;
      }
      study.shownTurnaround = source.t;
      rows.forEach(function (row) {
        var start = addRow(groups, row, row.v[0] >= study.liveFrom);
        var before = starts[positions[start] - firstIndex - 1];
        touched[start] = true;
        if (before !== undefined && study.indicator.kind === 'timeframe') touched[before] = true;
      });
      return touched;
    }
    function touchBars(touched, id, groups, from, to) {
      var added = touched[id] || {};
      starts.slice(from, to).forEach(function (start) { if (groups[start]) added[start] = true; });
      if (Object.keys(added).length) touched[id] = added;
    }
    function touchAddedBars(scales, touched) {
      scales.forEach(function (change) {
        if (!change.changes.length) return;
        var from = change.index - firstIndex;
        var to = from + change.changes.length;
        touchBars(touched, series.id, bars, from, to);
        Object.keys(studyBars).forEach(function (id) {
          var study = studies[id];
          if (study) touchBars(touched, id, studyBars[id], from, study.indicator.kind === 'volume' ? to + study.inputs.length : to);
        });
      });
    }
    function translateTimeframe(message) {
      var params = message.p.slice();
      if (finerTimes[params[3]] === undefined) {
        heldTimeframe = message;
        return [];
      }
      heldTimeframe = null;
      params[3] = Math.max(firstIndex, builtIndex(params[3]));
      params[4] = Math.max(firstIndex, builtIndex(params[4]));
      return [{m: message.m, p: params}];
    }
    function translateMarks(message) {
      recordTimes({index: message.p[1].index, marks: message.p[1].marks});
      return updateTimeline().map(function (change) { return {m: message.m, p: [message.p[0], buildScale(change)]}; });
    }
    return {
      series: series,
      ratio: ratio,
      translate: function (message) {
        if (message.m === 'timescale_update' || message.m === 'du') return translateData(message);
        if (message.m === 'tickmark_update') return translateMarks(message);
        if (message.m === 'series_timeframe') return translateTimeframe(message);
        var study = studies[message.p[1]];
        if (!study) return [message];
        var isQuiet = study.isRefreshing && study.completedTurnaround === message.p[2];
        if (message.m === 'study_loading') {
          study.isRecalculated = true;
          return isQuiet ? [] : [message];
        }
        if (message.m !== 'study_completed') return [message];
        if (study.indicator.kind === 'refused') {
          return [{m: 'study_error', p: [message.p[0], message.p[1], message.p[2], REFUSED_INDICATOR, '']}];
        }
        study.isRefreshing = false;
        study.completedTurnaround = message.p[2];
        return isQuiet ? [] : [message];
      },
      forget: function (id) {
        delete pointsets[id];
        delete studyBars[id];
      }
    };
  }
  var DISCARDED_CHART = {ignoresServerData: true};
  function attachBuiltIntervals(socket) {
    var nativeSend = socket.send;
    var isDelivering = false;
    var symbolRequests = {};
    var symbols = {};
    var studies = {};
    var requested = {};
    var active = {};
    function canBuild(params) {
      var symbol = String(symbolRequests[params[0] + '|' + params[3]]);
      var request = symbol.charAt(0) === '=' ? parseMessage(symbol.substring(1)) : {symbol: symbol};
      return !!request && typeof request.symbol === 'string' && !SPREAD_SYMBOL.test(request.symbol) && !!loadBarTools();
    }
    function requestSeries(message, finerChoices) {
      var params = message.p.slice();
      var chartSession = params[0];
      var symbolKey = chartSession + '|' + params[3];
      var isCreate = message.m === 'create_series';
      var previous = requested[chartSession] || {};
      var finer = finerChoices[0];
      var chart = null;
      if (finer && canBuild(params)) {
        chart = createBuiltChart({
          id: params[1], turnaround: params[2], resolution: params[4], finer: finer,
          needsBars: !isCreate && !params[5],
          needsFuture: true,
          onBarClosed: function () { setTimeout(refreshIndicators, FINAL_INDICATOR_DELAY_MS, chartSession, chart); },
          requestFiner: function () {
            var range = params[isCreate ? 6 : 5];
            return requestSeries({m: 'modify_series', p: message.p.slice(0, 5).concat(range)}, finerChoices.slice(1));
          }
        }, chartStudies(chartSession), function () { return symbols[symbolKey]; });
        params[4] = finer;
        if (isCreate) params[5] = Math.min(params[5] * chart.ratio, MOST_BARS);
      }
      var isSameOnServer = previous.symbolKey === symbolKey && previous.resolution === params[4];
      if (isSameOnServer && chart && previous.chart && previous.chart.series.resolution === chart.series.resolution) {
        chart = previous.chart;
        chart.series.turnaround = params[2];
      }
      requested[chartSession] = {turnaround: params[2], chart: chart, symbolKey: symbolKey, resolution: params[4]};
      if (!chart && !previous.chart) return [message];
      var messages = chart === previous.chart ? [] : studyRequests(chartSession, params[1], chart);
      if (isSameOnServer && chart !== previous.chart) {
        active[chartSession] = DISCARDED_CHART;
        messages.push({m: 'modify_series', p: [chartSession, params[1], RELOAD_TURNAROUND, params[3], params[4] === '1' ? '3' : '1', '']});
      }
      return messages.concat({m: message.m, p: params});
    }
    function chartStudies(chartSession) {
      return studies[chartSession] || (studies[chartSession] = {});
    }
    function studyRequests(chartSession, seriesId, chart) {
      var messages = [];
      Object.values(chartStudies(chartSession)).forEach(function (study) {
        if (chart) study.indicator = describeIndicator(study, seriesId);
        if (!study.indicator || study.indicator.kind !== 'timeframe') return;
        var inputs = chart ? inputsForResolution(study, chart.series.resolution) : study.inputs;
        messages.push({m: 'modify_study', p: [chartSession, study.id, study.turnaround, inputs]});
      });
      return messages;
    }
    function refreshIndicators(chartSession, chart) {
      if (active[chartSession] !== chart || requested[chartSession].chart !== chart) return;
      var messages = studyRequests(chartSession, chart.series.id, chart);
      messages.forEach(function (message) { studies[chartSession][message.p[1]].isRefreshing = true; });
      if (messages.length) send(messages);
    }
    function requestStudy(message, chart) {
      var params = message.p.slice();
      var known = chartStudies(params[0]);
      if (message.m === 'create_study') known[params[1]] = {id: params[1], parent: params[3], type: params[4]};
      var study = known[params[1]];
      if (!study) return [message];
      var inputsIndex = message.m === 'create_study' ? 5 : 3;
      study.turnaround = params[2];
      study.inputs = params[inputsIndex];
      if (!chart) return [message];
      study.indicator = describeIndicator(study, chart.series.id);
      chart.forget(study.id);
      params[inputsIndex] = inputsForResolution(study, chart.series.resolution);
      return [{m: message.m, p: params}];
    }
    function requestPointset(message, chart) {
      var params = message.p.map(function (param) {
        if (param === chart.series.resolution) return chart.series.finer;
        if (!Array.isArray(param) || param[2] !== chart.series.resolution) return param;
        return [param[0], param[1] * chart.ratio, chart.series.finer].concat(param.slice(3));
      });
      return [{m: message.m, p: params}];
    }
    function translateOutgoing(message) {
      var params = message.p || [];
      var method = message.m;
      var chart = requested[params[0]] && requested[params[0]].chart;
      if (method === 'resolve_symbol') symbolRequests[params[0] + '|' + params[1]] = params[2];
      if (method === 'create_series' || method === 'modify_series') return requestSeries(message, finerResolutions(params[4]));
      if (method === 'create_study' || method === 'modify_study') return requestStudy(message, chart);
      if (method === 'remove_study' && studies[params[0]]) delete studies[params[0]][params[1]];
      if (method === 'chart_delete_session') {
        delete studies[params[0]];
        delete requested[params[0]];
        delete active[params[0]];
      }
      if (!chart) return [message];
      if (method === 'remove_study' || method === 'remove_pointset') chart.forget(params[1]);
      if (method === 'create_pointset' || method === 'modify_pointset') return requestPointset(message, chart);
      if (method === 'request_more_data') return [{m: method, p: [params[0], params[1], Math.min((params[2] + 1) * chart.ratio, MOST_BARS)]}];
      if (method === 'request_more_tickmarks') return [{m: method, p: [params[0], params[1], Math.min(params[2] * chart.ratio, MOST_FUTURE_BARS)]}];
      return [message];
    }
    function requestMissingBars(chart, params) {
      if (chart.series.needsBars) send([{m: 'request_more_data', p: [params[0], params[1], Math.min(FIRST_BARS * chart.ratio, MOST_BARS)]}]);
      if (chart.series.needsFuture) send([{m: 'request_more_tickmarks', p: [params[0], params[1], Math.min(FUTURE_BARS * chart.ratio, MOST_FUTURE_BARS)]}]);
      chart.series.needsBars = false;
      chart.series.needsFuture = false;
    }
    function clearedChart(params) {
      var series = {};
      series[params[1]] = {s: [], ns: {d: '', indexes: []}, t: params[2]};
      return {m: 'timescale_update', p: [params[0], series, timescale(0, 0, [], [])]};
    }
    function translateIncoming(message) {
      var params = message.p || [];
      var request = requested[params[0]];
      if (message.m === 'symbol_resolved') symbols[params[0] + '|' + params[1]] = params[2];
      if (message.m === 'series_loading' && request && request.turnaround === params[2] && active[params[0]] !== request.chart) {
        var isFirst = !(params[0] in active);
        var replaced = active[params[0]];
        active[params[0]] = request.chart;
        if (!isFirst && (replaced || request.chart)) return [message, clearedChart(params)];
      }
      var chart = active[params[0]];
      if (!chart) return [message];
      if (chart.ignoresServerData) return [];
      try {
        if (message.m === 'series_completed') requestMissingBars(chart, params);
        return chart.translate(message);
      } catch (e) {
        chart.ignoresServerData = true;
        var finerRequest = chart.series.requestFiner();
        if (requested[params[0]].chart) {
          send(finerRequest);
          return [];
        }
        return [{m: 'series_error', p: [params[0], chart.series.id, chart.series.turnaround, 'custom_resolution', 'undefined']}];
      }
    }
    function send(messages) {
      nativeSend.call(socket, messages.map(function (message) { return frame(message.m, message.p); }).join(''));
    }
    function hasBuiltChart() {
      return Object.values(active).some(Boolean) || Object.values(requested).some(function (request) { return request.chart; });
    }
    socket.send = function (data) {
      var translated = data;
      try {
        if (typeof data === 'string') translated = translateFrames(data, translateOutgoing);
      } catch (e) {
        translated = data;
      }
      nativeSend.call(socket, translated);
    };
    socket.addEventListener('message', function (event) {
      if (isDelivering || typeof event.data !== 'string') return;
      if (!hasBuiltChart() && event.data.indexOf('"symbol_resolved"') < 0) return;
      var data = translateFrames(event.data, translateIncoming);
      if (data === event.data) return;
      event.stopImmediatePropagation();
      if (!data) return;
      isDelivering = true;
      try {
        socket.dispatchEvent(new MessageEvent('message', {data: data}));
      } finally {
        isDelivering = false;
      }
    });
  }
  function attachLocalReplay(socket, isChartHost) {
    var nativeSend = socket.send;
    var nativeOnMessageSetter = Object.getOwnPropertyDescriptor(NativeWebSocket.prototype, 'onmessage').set;
    var pageOnMessage = null;
    var replayPoints = {};
    var replaySymbols = {};
    var autoplayTimers = {};
    var localCharts = {};
    var chartResolutions = {};
    var depthRequests = {};
    var seriesAwaitingPoint = {};
    var playingOnServer = {};
    var refusedPoints = {};
    var heldUpdates = [];
    var releaseTimer = null;
    var releasedAt = 0;
    var closed = false;
    function deliver(method, params) {
      if (!closed && pageOnMessage) pageOnMessage.call(socket, {data: frame(method, params)});
    }
    function deliverLater(method, params) {
      setTimeout(function () { deliver(method, params); }, 0);
    }
    function sendToServer(method, params) {
      nativeSend.call(socket, frame(method, params));
    }
    function hasLocalRequests() {
      for (var chart in localCharts) return true;
      for (var request in depthRequests) return true;
      return false;
    }
    function sessionCharts(session) {
      var charts = [];
      for (var id in localCharts) if (localCharts[id].session === session) charts.push(localCharts[id]);
      return charts;
    }
    function deleteChartSession(session) {
      delete localCharts[session];
      delete chartResolutions[session];
      delete seriesAwaitingPoint[session];
      var prefix = session + '|';
      for (var key in replaySymbols) if (key.indexOf(prefix) === 0) delete replaySymbols[key];
    }
    function deleteReplaySession(session) {
      stopAutoplay(session);
      delete autoplayTimers[session];
      delete playingOnServer[session];
      for (var id in seriesAwaitingPoint) {
        if (seriesAwaitingPoint[id].replaySession !== session) continue;
        requestLiveSeries(id);
        delete seriesAwaitingPoint[id];
      }
      delete replayPoints[session];
      for (var key in replaySymbols) if (replaySymbols[key].session === session) delete replaySymbols[key];
      sessionCharts(session).forEach(function (chart) { delete localCharts[chart.id]; });
    }
    function firstIndex(chart) {
      var first = Infinity;
      for (var index in chart.times) first = Math.min(first, Number(index));
      return first;
    }
    function cutIndex(chart) {
      var point = replayPoints[chart.session];
      var cut = -Infinity;
      for (var index in chart.times) {
        if (chart.times[index] + chart.seconds - 1 <= point) cut = Math.max(cut, Number(index));
      }
      return cut === -Infinity ? Math.min(0, firstIndex(chart)) - 1 : cut;
    }
    function storeAndTrimRows(chart, objects, cut) {
      for (var id in objects) {
        var object = objects[id];
        if (object.plots) chart.drawingPoints[id] = object;
        var key = object.s ? 's' : object.st ? 'st' : null;
        if (!key) continue;
        var stored = chart.objects[id] || (chart.objects[id] = {key: key, rows: {}, meta: {}});
        for (var field in object) if (field !== key && field !== 'lbs') stored.meta[field] = object[field];
        var shown = [];
        for (var r = 0; r < object[key].length; r++) {
          var row = object[key][r];
          stored.rows[row.i] = row;
          if (row.i <= cut) shown.push(row);
        }
        object[key] = shown;
        delete object.lbs;
      }
    }
    function reindexRows(chart, indexDiff) {
      for (var id in chart.objects) {
        var rows = chart.objects[id].rows;
        var moved = [];
        indexDiff.forEach(function (change) {
          var row = rows[change[0]];
          if (!row) return;
          delete rows[change[0]];
          row.i = change[1];
          moved.push(row);
        });
        moved.forEach(function (row) { rows[row.i] = row; });
      }
    }
    function recordTimescale(chart, scale) {
      if (!scale || typeof scale.index !== 'number') return;
      if (scale.index_diff) reindexRows(chart, scale.index_diff);
      if (scale.changes) for (var k = 0; k < scale.changes.length; k++) chart.times[scale.index + k] = scale.changes[k];
      if (scale.marks) scale.marks.forEach(function (mark) { chart.marks[mark[2]] = mark; });
      chart.zoffset = scale.zoffset || 0;
    }
    function trimTimescale(scale, cut) {
      if (!scale) return;
      if (scale.index > cut + 1) {
        scale.index = cut + 1;
        scale.changes = [];
      } else if (scale.changes) {
        scale.changes = scale.changes.slice(0, cut + 1 - scale.index);
      }
      if (scale.marks) scale.marks = scale.marks.filter(function (mark) { return mark[2] <= cut; });
    }
    function requestLocalDepth(params) {
      if (!localReplaySeconds(params[3]) || Object.values(chartResolutions).indexOf(params[3]) < 0) return false;
      var depthSession = DEPTH_SESSION_PREFIX + params[1];
      depthRequests[depthSession] = params;
      sendToServer('chart_create_session', [depthSession, '']);
      sendToServer('resolve_symbol', [depthSession, 'symbol', params[2]]);
      sendToServer('create_series', [depthSession, 'series', 's1', 'symbol', finerResolutions(params[3])[0] || params[3], 1, FULL_HISTORY_RANGE]);
      setTimeout(function () { if (depthRequests[depthSession] === params) finishLocalDepth(depthSession, null); }, REPLAY_ANSWER_TIMEOUT_MS);
      return true;
    }
    function answerLocalDepth(depthSession, message) {
      if (!depthRequests[depthSession]) return;
      var firstTime = message.m === 'timescale_update' && message.p[2] && message.p[2].changes && message.p[2].changes[0];
      if (firstTime || /(_error|series_completed)$/.test(message.m)) finishLocalDepth(depthSession, firstTime);
    }
    function finishLocalDepth(depthSession, firstTime) {
      var params = depthRequests[depthSession];
      delete depthRequests[depthSession];
      sendToServer('chart_delete_session', [depthSession]);
      if (firstTime) deliverLater('replay_depth', [params[0], params[1], firstTime + localReplaySeconds(params[3]), 'limit']);
      else sendToServer('replay_get_depth', params);
    }
    function hasPoints(scale) {
      return !!scale && ['changes', 'marks', 'index_diff'].some(function (field) { return scale[field] && scale[field].length; });
    }
    function filterIncoming(message, body) {
      var params = message.p;
      if (message.m === 'replay_point') {
        if (autoplayTimers[params[0]]) return null;
        replayPoints[params[0]] = params[1];
        requestAwaitingSeries(params[0]);
      }
      if ((message.m === 'replay_ok' || message.m === 'replay_error') && params[1] === 'hx_sync') return null;
      if (params && String(params[0]).indexOf(DEPTH_SESSION_PREFIX) === 0) {
        answerLocalDepth(params[0], message);
        return null;
      }
      var chart = params && localCharts[params[0]];
      if (!chart) return body;
      if (message.m === 'symbol_resolved' && String(params[1]).indexOf('hx_') === 0) return null;
      if (message.m === 'series_timeframe' || message.m === 'tickmark_update') return null;
      if (message.m === 'series_completed') {
        if (params[2] === 'streaming') params[2] = 'replay';
        if (chart.cutSeriesPending) setTimeout(function () { deliverCutSeries(chart); }, 0);
      } else if (message.m === 'timescale_update' || message.m === 'du') {
        var scale = message.m === 'timescale_update' ? params[2] : null;
        recordTimescale(chart, scale);
        var cut = cutIndex(chart);
        var hadPoints = hasPoints(scale);
        trimTimescale(scale, cut);
        storeAndTrimRows(chart, params[1], cut);
        if (hadPoints && !hasPoints(scale)) {
          message.m = 'du';
          message.p = params.slice(0, 2);
        }
      } else {
        return body;
      }
      return JSON.stringify(message);
    }
    function deliverRange(chart, from, to, includeGraphics) {
      var start = Math.max(from, firstIndex(chart));
      var objects = {};
      for (var id in chart.objects) {
        var stored = chart.objects[id];
        var rows = [];
        for (var i = start; i <= to; i++) if (stored.rows[i]) rows.push(stored.rows[i]);
        if (!rows.length) continue;
        var object = {};
        for (var field in stored.meta) object[field] = stored.meta[field];
        if (!includeGraphics) object.ns = {d: '', indexes: 'nochange'};
        object[stored.key] = rows;
        objects[id] = object;
      }
      var changes = [];
      var marks = [];
      for (var t = start; t <= to; t++) {
        changes.push(chart.times[t]);
        if (chart.marks[t]) marks.push(chart.marks[t]);
      }
      deliver('timescale_update', [chart.id, objects, {
        index: start,
        zoffset: chart.zoffset || 0,
        changes: changes,
        marks: marks,
        index_diff: [],
        last_session_switches: {}
      }]);
    }
    function deliverCutSeries(chart) {
      if (localCharts[chart.id] !== chart) return;
      var first = firstIndex(chart);
      chart.cutSeriesPending = first === Infinity;
      if (chart.cutSeriesPending) return;
      var cut = cutIndex(chart);
      if (cut < first) {
        replayPoints[chart.session] = chart.times[first] + chart.seconds - 1;
        deliver('replay_point', [chart.session, replayPoints[chart.session]]);
        sessionCharts(chart.session).forEach(deliverCutSeries);
        return;
      }
      deliver('timescale_update', [chart.id, {}, {index: 0, zoffset: 0, changes: [], marks: [], index_diff: []}]);
      deliverRange(chart, first, cut, true);
      deliver('du', [chart.id, chart.drawingPoints]);
      deliver('series_completed', [chart.id, chart.seriesParams[1], 'replay', chart.seriesParams[2], {rt_update_period: 1}]);
    }
    function stepSession(session) {
      if (!(session in autoplayTimers)) return;
      var charts = sessionCharts(session);
      if (!charts.length || charts.some(function (chart) { return chart.cutSeriesPending; })) return;
      var cuts = charts.map(cutIndex);
      var next = Infinity;
      for (var c = 0; c < charts.length; c++) {
        var nextTime = charts[c].times[cuts[c] + 1];
        if (nextTime !== undefined) next = Math.min(next, nextTime + charts[c].seconds - 1);
      }
      if (next === Infinity) {
        stopAutoplay(session);
        deliver('replay_data_end', [session]);
        return;
      }
      replayPoints[session] = next;
      for (var k = 0; k < charts.length; k++) {
        var after = cutIndex(charts[k]);
        if (after > cuts[k]) deliverRange(charts[k], cuts[k] + 1, after, false);
      }
      deliver('replay_point', [session, next]);
    }
    function stopAutoplay(session) {
      if (autoplayTimers[session]) clearInterval(autoplayTimers[session]);
      autoplayTimers[session] = null;
    }
    function localRange(seconds, point) {
      return 'r,' + (point - seconds * LOOKBACK_BARS) + ':' + point;
    }
    function reloadChart(chart) {
      var range = localRange(chart.seconds, replayPoints[chart.session]);
      if (chart.range !== range) {
        chart.range = range;
        chart.cutSeriesPending = true;
        sendToServer('modify_series', chart.seriesParams.slice(0, 5).concat(range));
      } else if (!chart.cutSeriesPending) {
        setTimeout(function () {
          deliver('series_loading', chart.seriesParams.slice(0, 3));
          deliverCutSeries(chart);
        }, 0);
      }
    }
    function resolvePlainSymbol(chartSession, symbolId) {
      var replay = replaySymbols[chartSession + '|' + symbolId];
      var plainId = 'hx_' + symbolId;
      if (!replay.plainSymbolResolved) {
        replay.plainSymbolResolved = true;
        sendToServer('resolve_symbol', [chartSession, plainId, '=' + JSON.stringify(replay.symbol)]);
      }
      return plainId;
    }
    function requestLocalSeries(params, isCreate) {
      var chartSession = params[0];
      var awaiting = seriesAwaitingPoint[chartSession];
      var replacesCreate = !isCreate && !!awaiting && awaiting.isCreate;
      if (replacesCreate) {
        isCreate = true;
        params = params.slice(0, 5).concat(awaiting.params[5], params[5]);
      }
      chartResolutions[chartSession] = params[4];
      var symbolId = params[3];
      var replay = replaySymbols[chartSession + '|' + symbolId];
      var seconds = localReplaySeconds(params[4]);
      delete seriesAwaitingPoint[chartSession];
      if (!replay || !seconds) {
        delete localCharts[chartSession];
        if (replacesCreate) sendToServer('create_series', params);
        return replacesCreate;
      }
      if (replayPoints[replay.session] === undefined) {
        var pending = {replaySession: replay.session, params: params, isCreate: isCreate};
        seriesAwaitingPoint[chartSession] = pending;
        setTimeout(function () { if (seriesAwaitingPoint[chartSession] === pending) requestLiveSeries(chartSession); }, REPLAY_ANSWER_TIMEOUT_MS);
        return true;
      }
      if (!(replay.session in autoplayTimers)) autoplayTimers[replay.session] = null;
      var range = localRange(seconds, replayPoints[replay.session]);
      var seriesParams = params.slice();
      seriesParams[3] = resolvePlainSymbol(chartSession, symbolId);
      seriesParams[isCreate ? 6 : 5] = range;
      localCharts[chartSession] = {id: chartSession, session: replay.session, seconds: seconds, seriesParams: seriesParams, range: range,
        times: {}, objects: {}, marks: {}, drawingPoints: {}, cutSeriesPending: true};
      sendToServer(isCreate ? 'create_series' : 'modify_series', seriesParams);
      return true;
    }
    function requestLiveSeries(chartSession) {
      var series = seriesAwaitingPoint[chartSession];
      var liveParams = series.params.slice();
      liveParams[3] = resolvePlainSymbol(chartSession, series.params[3]);
      sendToServer(series.isCreate ? 'create_series' : 'modify_series', liveParams);
      if (series.isCreate) series.params = series.params.slice(0, 5).concat(series.params[6]);
      series.isCreate = false;
    }
    function requestAwaitingSeries(replaySession) {
      for (var id in seriesAwaitingPoint) {
        var series = seriesAwaitingPoint[id];
        if (series.replaySession === replaySession) requestLocalSeries(series.params, series.isCreate);
      }
    }
    function isLiveUpdate(body) {
      return body.indexOf('{"m":"du"') === 0 && body.indexOf('"plots"') < 0 && !Object.keys(replaySymbols).length;
    }
    function isIndependentOfUpdates(body) {
      return body.indexOf('~h~') === 0 || body.indexOf('{"m":"qsd"') === 0;
    }
    function takeHeldUpdates() {
      clearTimeout(releaseTimer);
      releaseTimer = null;
      return heldUpdates.splice(0);
    }
    function releaseHeldUpdates() {
      var updates = takeHeldUpdates();
      releasedAt = Date.now();
      if (pageOnMessage) pageOnMessage.call(socket, {data: encodeFrames(updates)});
    }
    function paceUpdates(data) {
      var bodies = decodeFrames(data);
      if (!bodies) return data;
      var interval = window.hxChartRefreshMs || 0;
      var now = Date.now();
      var ready = [];
      bodies.forEach(function (body) {
        if (isIndependentOfUpdates(body)) ready.push(body);
        else if (isLiveUpdate(body)) heldUpdates.push(body);
        else {
          ready = ready.concat(takeHeldUpdates(), body);
          releasedAt = now;
        }
      });
      if (heldUpdates.length) {
        var elapsed = now - releasedAt;
        if (elapsed >= interval) releasedAt = now;
        if (elapsed >= interval || elapsed < RELATED_UPDATES_WINDOW_MS) ready = ready.concat(takeHeldUpdates());
        else if (!releaseTimer) releaseTimer = setTimeout(releaseHeldUpdates, interval - elapsed);
      }
      return encodeFrames(ready);
    }
    function encodeSymbol(symbol) {
      return Object.keys(symbol).length === 1 ? symbol.symbol : '=' + JSON.stringify(symbol);
    }
    function refuseStartPoint(params) {
      if (refusedPoints[params[0]] === params[2]) return;
      refusedPoints[params[0]] = params[2];
      var refusedSymbols = {};
      for (var key in replaySymbols) {
        var replay = replaySymbols[key];
        if (replay.session === params[0]) refusedSymbols[encodeSymbol(replay.symbol)] = LONGEST_RESOLUTION;
      }
      deliver('replay_error', [params[0], params[1], 'point_too_deep', JSON.stringify({point: params[2], bad_resolutions: refusedSymbols})]);
    }
    function filterOutgoing(message, body) {
      var params = message.p || [];
      var method = message.m;
      if (isChartHost && method.indexOf('replay_') === 0) {
        if (method === 'replay_get_depth') deliverLater('replay_depth', [params[0], params[1], 0, 'limit']);
        if (method === 'replay_reset') setTimeout(function () { refuseStartPoint(params); }, 0);
        return null;
      }
      if (method === 'resolve_symbol') {
        var symbol = parseMessage(String(params[2]).substring(1));
        if (symbol && symbol.replay) replaySymbols[params[0] + '|' + params[1]] = {session: symbol.replay, symbol: symbol.symbol};
        if (isChartHost && symbol && symbol.symbol && symbol.symbol.replay) {
          var wrappedReplay = symbol.symbol;
          symbol.symbol = wrappedReplay.symbol;
          replaySymbols[params[0] + '|' + params[1]] = {session: wrappedReplay.replay, symbol: symbol};
        }
        return body;
      }
      if (!isChartHost && (method === 'create_series' || method === 'modify_series')) return requestLocalSeries(params, method === 'create_series') ? null : body;
      var awaiting = seriesAwaitingPoint[params[0]];
      if (method === 'remove_series' && awaiting && awaiting.params[1] === params[1]) {
        delete seriesAwaitingPoint[params[0]];
        if (awaiting.isCreate) return null;
      }
      if (method === 'chart_delete_session') deleteChartSession(params[0]);
      if (method === 'remove_pointset' && localCharts[params[0]]) delete localCharts[params[0]].drawingPoints[params[1]];
      if (method === 'request_more_tickmarks' && localCharts[params[0]]) return null;
      var session = params[0];
      var isLocalSession = session in autoplayTimers;
      if (method === 'replay_get_depth') return requestLocalDepth(params) ? null : body;
      if (method === 'replay_reset') {
        replayPoints[session] = params[2];
        requestAwaitingSeries(session);
      }
      if (method === 'replay_add_series' || method === 'replay_remove_series') {
        if (!localReplaySeconds(params[3])) {
          if (isLocalSession && method === 'replay_add_series') sendToServer('replay_reset', [session, 'hx_sync', replayPoints[session]]);
          return body;
        }
        if (!isLocalSession) autoplayTimers[session] = null;
        deliverLater('replay_ok', [session, params[1]]);
        if (method === 'replay_add_series') {
          deliverLater('replay_resolutions', [session, params[3], params[3]]);
          setTimeout(function () { sessionCharts(session).forEach(deliverCutSeries); }, 0);
        }
        return null;
      }
      if (method === 'replay_delete_session') {
        deleteReplaySession(session);
        return body;
      }
      var stopsLocalReplay = method === 'replay_stop' && !!autoplayTimers[session];
      var handledLocally = isLocalSession && LOCAL_COMMANDS.indexOf(method) >= 0
        && (sessionCharts(session).length > 0 || stopsLocalReplay);
      if (method === 'replay_stop' && playingOnServer[session]) {
        delete playingOnServer[session];
        if (handledLocally) sendToServer('replay_stop', [session, 'hx_sync']);
      }
      if (!handledLocally) {
        if (method === 'replay_start') playingOnServer[session] = true;
        return body;
      }
      deliverLater('replay_ok', [session, params[1]]);
      if (method !== 'replay_step') stopAutoplay(session);
      if (method === 'replay_step') {
        setTimeout(function () { for (var n = 0; n < (params[2] || 1); n++) stepSession(session); }, 0);
      } else if (method === 'replay_start') {
        autoplayTimers[session] = setInterval(function () { stepSession(session); }, params[2] || 1000);
      } else {
        deliverLater('replay_point', [session, replayPoints[session]]);
        if (method === 'replay_reset') sessionCharts(session).forEach(reloadChart);
      }
      return null;
    }
    socket.send = function (data) {
      if (typeof data !== 'string') return nativeSend.apply(socket, arguments);
      var kept;
      try {
        kept = filterFrames(data, filterOutgoing);
      } catch (e) {
        kept = data;
      }
      if (kept) nativeSend.call(socket, kept);
    };
    if (isChartHost) socket.addEventListener('open', function () { sendToServer('set_data_quality', ['high']); });
    socket.addEventListener('close', function () {
      closed = true;
      for (var session in autoplayTimers) stopAutoplay(session);
      replayPoints = {};
      replaySymbols = {};
      autoplayTimers = {};
      localCharts = {};
      chartResolutions = {};
      depthRequests = {};
      seriesAwaitingPoint = {};
      playingOnServer = {};
      takeHeldUpdates();
    });
    Object.defineProperty(socket, 'onmessage', {
      configurable: true,
      get: function () { return pageOnMessage; },
      set: function (handler) {
        pageOnMessage = handler;
        nativeOnMessageSetter.call(socket, handler && function (event) {
          var data = event.data;
          if (typeof data !== 'string' || data.indexOf(FRAME) !== 0) return handler.call(socket, event);
          var isUnfiltered = data.indexOf('"replay_') < 0 && !hasLocalRequests();
          var isPaced = window.hxChartRefreshMs || heldUpdates.length;
          if (isUnfiltered && !isPaced) return handler.call(socket, event);
          var kept;
          try {
            kept = isUnfiltered ? data : filterFrames(data, filterIncoming);
            if (isPaced) kept = paceUpdates(kept);
          } catch (e) {
            kept = data;
          }
          if (kept) handler.call(socket, {data: kept});
        });
      }
    });
  }
  var connection;
  var pageHost = CHART_HOST;
  var backupHostDelayMs = BACKUP_HOST_DELAY_MS;
  function isLiveHost(host) {
    return host === CHART_HOST || host === pageHost;
  }
  function reconnectTo(host) {
    if (connection._suggestedHost === host) return;
    connection._suggestedHost = host;
    connection.disconnect();
    connection.connect();
  }
  function whenHostAnswers(host, delayMs, onAnswer) {
    var probe = null;
    var timer = setTimeout(tryHost, delayMs);
    function tryHost() {
      var startedAt = Date.now();
      if (probe) probe.close();
      probe = new NativeWebSocket('wss://' + host + '/socket.io/websocket');
      probe.addEventListener('open', function () { onAnswer(Date.now() - startedAt); });
      timer = setTimeout(tryHost, HOST_RETRY_MS);
    }
    return function stopTrying() {
      clearTimeout(timer);
      if (probe) probe.close();
    };
  }
  function switchHostWhenUnreachable(socket, host) {
    var otherHost = host === CHART_HOST ? pageHost : CHART_HOST;
    var opened = false;
    var stopTrying = whenHostAnswers(otherHost, backupHostDelayMs, function () {
      if (isAwaited()) reconnectTo(otherHost);
    });
    function isAwaited() {
      return !opened && connection && !connection.isConnected() && connection.getHost() === host;
    }
    socket.addEventListener('open', function () {
      opened = true;
      stopTrying();
    });
    socket.addEventListener('close', function () {
      stopTrying();
      if (!isAwaited()) return;
      if (host === CHART_HOST) reconnectTo(pageHost);
      else connection._suggestedHost = CHART_HOST;
    });
  }
  function returnWhenChartHostAnswers(socket) {
    socket.addEventListener('close', whenHostAnswers(CHART_HOST, HOST_RETRY_MS, function (answerMs) {
      if (connection.getHost() !== pageHost) return;
      backupHostDelayMs = Math.max(BACKUP_HOST_DELAY_MS, 2 * answerMs);
      reconnectTo(CHART_HOST);
    }));
  }
  function ChartWebSocket(url, protocols) {
    var socket = arguments.length > 1 ? new NativeWebSocket(url, protocols) : new NativeWebSocket(url);
    if (String(url).indexOf('/socket.io/websocket') >= 0) {
      try {
        var host = String(url).split('/')[2];
        attachBuiltIntervals(socket);
        attachLocalReplay(socket, isLiveHost(host));
        if (isLiveHost(host)) switchHostWhenUnreachable(socket, host);
        if (host === pageHost && host !== CHART_HOST) returnWhenChartHostAnswers(socket);
      } catch (e) {
        return socket;
      }
    }
    return socket;
  }
  ChartWebSocket.prototype = NativeWebSocket.prototype;
  ['CONNECTING', 'OPEN', 'CLOSING', 'CLOSED'].forEach(function (name) { ChartWebSocket[name] = NativeWebSocket[name]; });
  window.WebSocket = ChartWebSocket;
  Object.defineProperty(window, 'WEBSOCKET_HOST', {
    configurable: true,
    get: function () { return CHART_HOST; },
    set: function (host) { pageHost = host; }
  });
  Object.defineProperty(window, 'WSBackendConnection', {
    configurable: true,
    get: function () { return connection; },
    set: function (value) {
      connection = value;
      if (connection && connection.send) routeReplayToReplayHost(connection);
    }
  });
  var chartApi;
  Object.defineProperty(window, 'TradingViewApi', {
    configurable: true,
    get: function () { return chartApi; },
    set: function (value) {
      chartApi = value;
      if (chartApi && chartApi.intervalsService) allowAddingBuiltIntervals(chartApi);
    }
  });
  function allowAddingBuiltIntervals(api) {
    var intervalsService = api.intervalsService;
    var service = null;
    api.intervalsService = function () {
      var current = intervalsService.apply(this, arguments);
      if (!current || current === service) return current;
      service = current;
      var add = service.add;
      service.add = function (count, unit, onPlanLimit) {
        return MINUTE_AND_HOUR_UNITS.indexOf(unit) >= 0 ? add.call(this, count, unit) : add.call(this, count, unit, onPlanLimit);
      };
      return service;
    };
  }
  function routeReplayToReplayHost(backendConnection) {
    var originalSend = backendConnection.send;
    var replayTimer = null;
    var replayRetryAt = 0;
    var replaySessionOpened = false;
    var hostBeforeReplay = CHART_HOST;
    function stopWaitingForReplaySession() {
      clearTimeout(replayTimer);
      replayTimer = null;
    }
    function waitForReplaySession() {
      stopWaitingForReplaySession();
      replayTimer = setTimeout(function () {
        replayTimer = null;
        if (!backendConnection.isConnected() && !replaySessionOpened) replayRetryAt = Date.now() + REPLAY_SESSION_TIMEOUT_MS;
        replaySessionOpened = false;
        reconnectTo(hostBeforeReplay);
      }, REPLAY_SESSION_TIMEOUT_MS);
    }
    function connectToReplayHost() {
      if (backendConnection._suggestedHost === REPLAY_HOST) return;
      hostBeforeReplay = backendConnection._suggestedHost;
      reconnectTo(REPLAY_HOST);
      waitForReplaySession();
      backendConnection.on('disconnect', function () {
        if (backendConnection._suggestedHost === REPLAY_HOST && !replayTimer) waitForReplaySession();
      });
    }
    backendConnection.send = function (message) {
      if (typeof message === 'string') {
        var deletesReplay = message.indexOf(REPLAY_DELETE_PREFIX) === 0;
        if (deletesReplay) {
          replayRetryAt = 0;
          replaySessionOpened = false;
        }
        if (deletesReplay || message.indexOf(REPLAY_CREATE_PREFIX) === 0) stopWaitingForReplaySession();
        if (message.indexOf(REPLAY_PREFIX) === 0 && isLiveHost(backendConnection._suggestedHost)) {
          if (deletesReplay) return true;
          if (Date.now() < replayRetryAt) return originalSend.apply(this, arguments);
          stopWaitingForReplaySession();
          replayTimer = setTimeout(connectToReplayHost, REPLAY_CONNECT_DELAY_MS);
          return true;
        }
        if (message.indexOf(REPLAY_CREATE_PREFIX) === 0) replaySessionOpened = backendConnection.isConnected();
        if (deletesReplay && backendConnection._suggestedHost === REPLAY_HOST) {
          var sent = originalSend.apply(this, arguments);
          setTimeout(function () { reconnectTo(hostBeforeReplay); }, 0);
          return sent;
        }
      }
      return originalSend.apply(this, arguments);
    };
  }
  var originalParse = JSON.parse;
  JSON.parse = function () {
    var plans = originalParse.apply(this, arguments);
    if (!plans || !plans.free || !plans.free.MULTIPLE_CHARTS) return plans;
    var extended = {};
    var planName;
    for (planName in plans) {
      if (plans[planName] && plans[planName].extends) extended[plans[planName].extends] = true;
    }
    var topPlan = null;
    for (planName in plans) {
      if (!extended[planName] && plans[planName] && plans[planName].extends) topPlan = planName;
    }
    if (!topPlan) return plans;
    function resolvedFeatures(name) {
      var chain = [];
      for (var current = name; current && plans[current] && chain.indexOf(current) < 0; current = plans[current].extends) chain.unshift(current);
      var features = {};
      for (var i = 0; i < chain.length; i++) {
        for (var feature in plans[chain[i]]) {
          if (feature !== 'extends') features[feature] = plans[chain[i]][feature];
        }
      }
      return features;
    }
    var topFeatures = resolvedFeatures(topPlan);
    var unlocked = {};
    for (planName in plans) {
      var planFeatures = resolvedFeatures(planName);
      serverPlanFeatures[planName] = planFeatures;
      var copy = {};
      for (var name in topFeatures) copy[name] = topFeatures[name];
      for (var k = 0; k < SERVER_LIMITED_FEATURES.length; k++) {
        var limited = SERVER_LIMITED_FEATURES[k];
        if (limited in planFeatures) copy[limited] = planFeatures[limited];
        else delete copy[limited];
      }
      unlocked[planName] = copy;
    }
    for (planName in unlocked) plans[planName] = unlocked[planName];
    return plans;
  };
})();
