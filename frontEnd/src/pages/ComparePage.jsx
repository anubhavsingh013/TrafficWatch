import { useEffect, useState } from 'react';
import { Button, MenuItem, Skeleton, Stack, TextField, Typography } from '@mui/material';
import { getApiAnalysis, getReportTimes } from '../api/analysisApi';
import { getErrorMessage } from '../api/apiClient';
import ApiHistory from '../components/ApiHistory';
import CompareChart from '../components/CompareChart';
import CompareTable from '../components/CompareTable';
import ErrorToast from '../components/ErrorToast';
import { BASELINE, compareReports } from '../utils/compareUtils';
import { formatDateTime } from '../utils/dateUtils';

function ComparePage() {
  const [reportTimes, setReportTimes] = useState(null);
  const [chosenReport, setChosenReport] = useState('');
  const [chosenEarlier, setChosenEarlier] = useState(BASELINE);
  const [comparison, setComparison] = useState(null);
  const [selectedApi, setSelectedApi] = useState(null);
  const [error, setError] = useState('');
  const [reloadCount, setReloadCount] = useState(0);

  const times = reportTimes ?? [];
  const reportTime = chosenReport || (times[0] ?? '');
  const earlierTimes = times.slice(times.indexOf(reportTime) + 1);
  const compareWith = earlierTimes.includes(chosenEarlier) ? chosenEarlier : BASELINE;
  const canCompare = earlierTimes.length > 0;

  useEffect(() => {
    let isActive = true;
    async function loadReportTimes() {
      setError('');
      try {
        const savedTimes = await getReportTimes();
        if (isActive) {
          setReportTimes(savedTimes);
        }
      } catch (err) {
        if (isActive) {
          setError(getErrorMessage(err));
        }
      }
    }
    loadReportTimes();
    return () => {
      isActive = false;
    };
  }, [reloadCount]);

  useEffect(() => {
    if (!canCompare) {
      return undefined;
    }
    let isActive = true;
    async function loadComparison() {
      setComparison(null);
      setError('');
      try {
        const [rows, earlierRows] = await Promise.all([
          getApiAnalysis(reportTime),
          compareWith === BASELINE ? null : getApiAnalysis(compareWith),
        ]);
        if (isActive) {
          setComparison(compareReports(rows, earlierRows));
        }
      } catch (err) {
        if (isActive) {
          setError(getErrorMessage(err));
        }
      }
    }
    loadComparison();
    return () => {
      isActive = false;
    };
  }, [reportTime, compareWith, canCompare, reloadCount]);

  const isLoading = !error && (!reportTimes || (canCompare && !comparison));

  return (
    <Stack spacing={3}>
      <Typography variant="h4" component="h1">
        Compare
      </Typography>

      {times.length > 0 && (
        <Stack direction={{ xs: 'column', sm: 'row' }} spacing={2}>
          <TextField
            select
            size="small"
            label="Report"
            value={reportTime}
            onChange={(event) => setChosenReport(event.target.value)}
            sx={{ minWidth: 260 }}
          >
            {times.map((time) => (
              <MenuItem key={time} value={time}>
                {formatDateTime(time)}
              </MenuItem>
            ))}
          </TextField>
          <TextField
            select
            size="small"
            label="Compare with"
            value={compareWith}
            disabled={!canCompare}
            onChange={(event) => setChosenEarlier(event.target.value)}
            sx={{ minWidth: 260 }}
          >
            <MenuItem value={BASELINE}>Baseline</MenuItem>
            {earlierTimes.map((time) => (
              <MenuItem key={time} value={time}>
                {formatDateTime(time)}
              </MenuItem>
            ))}
          </TextField>
        </Stack>
      )}

      {error && (
        <Typography variant="body2" color="text.secondary">
          Could not load data
          <Button size="small" sx={{ ml: 1 }} onClick={() => setReloadCount((count) => count + 1)}>
            Try again
          </Button>
        </Typography>
      )}
      {error && <ErrorToast key={reloadCount} message={error} />}

      {isLoading && (
        <Stack spacing={3}>
          <Skeleton variant="rounded" animation="wave" height={110} />
          <Skeleton variant="rounded" animation="wave" height={420} />
        </Stack>
      )}

      {reportTimes && !canCompare && (
        <Typography color="text.secondary">There is no earlier report to compare with.</Typography>
      )}

      {canCompare && comparison && (
        <>
          <CompareChart
            apis={comparison}
            beforeLabel={compareWith === BASELINE ? 'Baseline' : formatDateTime(compareWith)}
            afterLabel={formatDateTime(reportTime)}
            onSelectApi={setSelectedApi}
          />
          <CompareTable apis={comparison} onSelectApi={setSelectedApi} />
        </>
      )}

      {selectedApi && (
        <ApiHistory
          key={selectedApi.key}
          serviceName={selectedApi.serviceName}
          apiName={selectedApi.apiName}
          onClose={() => setSelectedApi(null)}
        />
      )}
    </Stack>
  );
}

export default ComparePage;
