import { sortRows } from './tableUtils';

const TOP_LIMIT = 5;

function matchesSearch(row, searchText) {
  const text = searchText.trim().toLowerCase();
  return row.serviceName.toLowerCase().includes(text) || row.apiName.toLowerCase().includes(text);
}

function matchesStatus(row, statusFilter) {
  if (!statusFilter) {
    return true;
  }
  if (statusFilter === 'HIGH_FAILURE') {
    return row.highFailure;
  }
  return row.status === statusFilter;
}

export function filterApis(rows, searchText, statusFilter) {
  return rows.filter((row) => matchesSearch(row, searchText) && matchesStatus(row, statusFilter));
}

export function summarizeApis(rows) {
  const countStatus = (status) => rows.filter((row) => row.status === status).length;
  return {
    spikeCount: countStatus('SPIKE'),
    warningCount: countStatus('WARNING'),
    dropCount: countStatus('DROP'),
    highFailureCount: rows.filter((row) => row.highFailure).length,
  };
}

export function getTopInvokedApis(rows) {
  return sortRows(rows, 'latestInvocations', 'desc').slice(0, TOP_LIMIT);
}

function getServiceFailureRate(serviceRows) {
  const totalInvocations = serviceRows.reduce((sum, row) => sum + row.latestInvocations, 0);
  const totalFailures = serviceRows.reduce(
    (sum, row) => sum + (row.latestFailureRate * row.latestInvocations) / 100,
    0,
  );
  return totalInvocations === 0 ? 0 : (totalFailures / totalInvocations) * 100;
}

export function getServicesByFailureRate(rows) {
  const rowsWithRate = rows.filter((row) => row.latestFailureRate !== null);
  const serviceNames = [...new Set(rowsWithRate.map((row) => row.serviceName))];

  const services = serviceNames.map((serviceName) => ({
    serviceName,
    failureRate: getServiceFailureRate(rowsWithRate.filter((row) => row.serviceName === serviceName)),
  }));
  return sortRows(services, 'failureRate', 'desc').slice(0, TOP_LIMIT);
}
