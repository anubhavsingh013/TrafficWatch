export const BASELINE = 'BASELINE';

export const metrics = [
  { key: 'calls', label: 'Calls', decimals: 0, unit: '' },
  { key: 'failureRate', label: 'Failure rate', decimals: 1, unit: '%' },
  { key: 'responseTime', label: 'Response time', decimals: 0, unit: ' ms' },
  { key: 'share', label: 'Traffic share', decimals: 1, unit: '%' },
];

const emptySide = { calls: 0, failureRate: null, responseTime: null, exists: false };

export function formatMetric(value, metric) {
  if (value === null || value === undefined) {
    return '-';
  }
  const number = value.toLocaleString(undefined, {
    minimumFractionDigits: metric.decimals,
    maximumFractionDigits: metric.decimals,
  });
  return `${number}${metric.unit}`;
}

export function getChangePercent(before, after) {
  if (!before || after === null) {
    return null;
  }
  return ((after - before) / before) * 100;
}

export function formatChange(percent) {
  if (percent === null) {
    return '-';
  }
  return `${percent > 0 ? '+' : ''}${percent.toFixed(1)}%`;
}

function getReportSide(row) {
  if (!row || row.status === 'REMOVED') {
    return emptySide;
  }
  return {
    calls: row.latestInvocations,
    failureRate: row.latestFailureRate,
    responseTime: row.latestResponseTimeMs,
    exists: true,
  };
}

function getBaselineSide(row) {
  if (row.status === 'NEW') {
    return emptySide;
  }
  return {
    calls: row.historicalAvgInvocations,
    failureRate: row.baselineFailureRate,
    responseTime: row.baselineResponseTimeMs,
    exists: true,
  };
}

function getKey(row) {
  return `${row.serviceName}|${row.apiName}`;
}

function pairReports(rows, earlierRows) {
  const currentByKey = new Map(rows.map((row) => [getKey(row), row]));
  const earlierByKey = new Map(earlierRows.map((row) => [getKey(row), row]));
  const allRows = new Map([...earlierByKey, ...currentByKey]);
  return [...allRows].map(([key, row]) => ({
    row,
    before: getReportSide(earlierByKey.get(key)),
    after: getReportSide(currentByKey.get(key)),
  }));
}

function getTotalCalls(sides) {
  return sides.reduce((sum, side) => sum + side.calls, 0);
}

function addShare(side, totalCalls) {
  return { ...side, share: totalCalls === 0 ? 0 : (side.calls / totalCalls) * 100 };
}

export function compareReports(rows, earlierRows) {
  const pairs = earlierRows
    ? pairReports(rows, earlierRows)
    : rows.map((row) => ({ row, before: getBaselineSide(row), after: getReportSide(row) }));
  const pairsInUse = pairs.filter((pair) => pair.before.exists || pair.after.exists);
  const callsBefore = getTotalCalls(pairsInUse.map((pair) => pair.before));
  const callsAfter = getTotalCalls(pairsInUse.map((pair) => pair.after));

  return pairsInUse.map((pair) => ({
    key: getKey(pair.row),
    serviceName: pair.row.serviceName,
    apiName: pair.row.apiName,
    before: addShare(pair.before, callsBefore),
    after: addShare(pair.after, callsAfter),
    beforeCalls: pair.before.calls,
    afterCalls: pair.after.calls,
    callsChange: getChangePercent(pair.before.calls, pair.after.calls),
    failureRate: pair.after.failureRate,
    responseTime: pair.after.responseTime,
    share: callsAfter === 0 ? 0 : (pair.after.calls / callsAfter) * 100,
  }));
}

export function getBiggestChanges(apis, metricKey, limit) {
  const getDifference = (api) => Math.abs(api.after[metricKey] - api.before[metricKey]);
  return apis
    .filter((api) => api.before[metricKey] !== null && api.after[metricKey] !== null && getDifference(api) > 0)
    .sort((first, second) => getDifference(second) - getDifference(first))
    .slice(0, limit);
}
