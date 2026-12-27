import { useEffect, useRef, useState } from 'react';
import CloseRoundedIcon from '@mui/icons-material/CloseRounded';
import { Alert, Box, Button, IconButton, LinearProgress, Skeleton, Stack, Typography } from '@mui/material';
import { Link, useSearchParams } from 'react-router-dom';
import { getApiAnalysis, getReportTimes } from '../api/analysisApi';
import { getErrorMessage } from '../api/apiClient';
import ErrorToast from '../components/ErrorToast';
import HealthBanner from '../components/HealthBanner';
import KpiCards from '../components/KpiCards';
import ReportPicker from '../components/ReportPicker';
import TrafficAnalysis from '../components/TrafficAnalysis';
import { summarizeApis } from '../utils/analysisUtils';

const CLOSED_BANNER_KEY = 'closed-banner-report';

function DashboardPage() {
  const [searchParams, setSearchParams] = useSearchParams();
  const [reportTimes, setReportTimes] = useState([]);
  const [report, setReport] = useState({ time: '', rows: [] });
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [statusFilter, setStatusFilter] = useState('');
  const [reloadCount, setReloadCount] = useState(0);
  const [bannerClosed, setBannerClosed] = useState(false);
  const [closedBannerReport, setClosedBannerReport] = useState(() => localStorage.getItem(CLOSED_BANNER_KEY));
  const analysisSection = useRef(null);

  const requestedTime = searchParams.get('reportTime');
  const selectedTime = reportTimes.includes(requestedTime) ? requestedTime : (reportTimes[0] ?? '');

  useEffect(() => {
    let isActive = true;
    async function loadReportTimes() {
      setLoading(true);
      setError('');
      try {
        const times = await getReportTimes();
        if (!isActive) {
          return;
        }
        setReportTimes(times);
        if (times.length === 0) {
          setLoading(false);
        }
      } catch (err) {
        if (isActive) {
          setError(getErrorMessage(err));
          setLoading(false);
        }
      }
    }
    loadReportTimes();
    return () => {
      isActive = false;
    };
  }, [reloadCount]);

  useEffect(() => {
    if (!selectedTime) {
      return undefined;
    }
    let isActive = true;
    async function loadReport() {
      setLoading(true);
      setError('');
      try {
        const rows = await getApiAnalysis(selectedTime);
        if (isActive) {
          setReport({ time: selectedTime, rows });
        }
      } catch (err) {
        if (isActive) {
          setReport({ time: '', rows: [] });
          setError(getErrorMessage(err));
        }
      } finally {
        if (isActive) {
          setLoading(false);
        }
      }
    }
    loadReport();
    return () => {
      isActive = false;
    };
  }, [selectedTime, reloadCount]);

  function handleBannerClose() {
    localStorage.setItem(CLOSED_BANNER_KEY, report.time);
    setClosedBannerReport(report.time);
  }

  function handleKpiSelect(filter) {
    setStatusFilter(filter);
    if (filter) {
      analysisSection.current.scrollIntoView({ behavior: 'smooth' });
    }
  }

  const summary = summarizeApis(report.rows);
  const hasNoReports = !loading && !error && reportTimes.length === 0;
  const isFirstReport = report.time === reportTimes[reportTimes.length - 1];
  const showSkeleton = loading && report.rows.length === 0;

  return (
    <Stack spacing={3}>
      <Stack
        direction="row"
        sx={{ flexWrap: 'wrap', alignItems: 'center', justifyContent: 'space-between', gap: 2 }}
      >
        <Typography variant="h4" component="h1">
          API Traffic
        </Typography>
        {selectedTime && (
          <ReportPicker
            key={selectedTime}
            reportTimes={reportTimes}
            selectedTime={selectedTime}
            onSelect={(time) => setSearchParams({ reportTime: time })}
          />
        )}
      </Stack>

      <Box sx={{ height: 4 }}>{loading && !showSkeleton && <LinearProgress />}</Box>

      {error && (
        <Typography variant="body2" color="text.secondary">
          Could not load data
          <Button size="small" sx={{ ml: 1 }} onClick={() => setReloadCount((count) => count + 1)}>
            Try again
          </Button>
        </Typography>
      )}
      {error && <ErrorToast message={error} />}

      {hasNoReports && !bannerClosed && (
        <Alert
          severity="info"
          action={
            <>
              <Button color="inherit" component={Link} to="/upload">
                Upload report
              </Button>
              <IconButton color="inherit" size="small" aria-label="Close" onClick={() => setBannerClosed(true)}>
                <CloseRoundedIcon fontSize="small" />
              </IconButton>
            </>
          }
        >
          No reports yet
        </Alert>
      )}

      {showSkeleton ? (
        <Stack spacing={3}>
          <Skeleton variant="rounded" animation="wave" height={48} />
          <Box sx={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(200px, 1fr))', gap: 2 }}>
            {[0, 1, 2, 3].map((item) => (
              <Skeleton key={item} variant="rounded" animation="wave" height={96} />
            ))}
          </Box>
          <Skeleton variant="rounded" animation="wave" height={360} />
        </Stack>
      ) : (
        <>
          {report.time && report.time !== closedBannerReport && (
            <HealthBanner
              summary={summary}
              isFirstReport={isFirstReport}
              onClose={handleBannerClose}
            />
          )}

          <KpiCards summary={summary} selectedFilter={statusFilter} onSelect={handleKpiSelect} />

          <section ref={analysisSection}>
            <Typography variant="h5" component="h2" sx={{ mb: 2 }}>
              All APIs
            </Typography>
            <TrafficAnalysis rows={report.rows} statusFilter={statusFilter} onStatusChange={setStatusFilter} />
          </section>
        </>
      )}
    </Stack>
  );
}

export default DashboardPage;
