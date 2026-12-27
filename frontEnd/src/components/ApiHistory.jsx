import { useEffect, useState } from 'react';
import {
  Alert,
  Button,
  Dialog,
  DialogActions,
  DialogContent,
  DialogTitle,
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableRow,
  Typography,
} from '@mui/material';
import { LineChart } from '@mui/x-charts/LineChart';
import { getApiTrend } from '../api/analysisApi';
import { getErrorMessage } from '../api/apiClient';
import TableSkeleton from './TableSkeleton';
import { formatDateTime } from '../utils/dateUtils';

function formatValue(value, unit) {
  return value === null ? '-' : `${value}${unit}`;
}

function ApiHistory({ serviceName, apiName, onClose }) {
  const [history, setHistory] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    async function loadHistory() {
      try {
        setHistory(await getApiTrend(serviceName, apiName));
      } catch (err) {
        setError(getErrorMessage(err));
      }
    }
    loadHistory();
  }, [serviceName, apiName]);

  const oldestFirst = history ? [...history].reverse() : [];

  return (
    <Dialog open onClose={onClose} fullWidth maxWidth="md">
      <DialogTitle sx={{ overflowWrap: 'anywhere' }}>
        {apiName}
        <Typography color="text.secondary">{serviceName} - latest 30 reports, newest first</Typography>
      </DialogTitle>
      <DialogContent>
        {error && <Alert severity="error">{error}</Alert>}
        {oldestFirst.length > 1 && (
          <LineChart
            height={240}
            hideLegend
            margin={{ right: 70 }}
            xAxis={[
              {
                scaleType: 'point',
                data: oldestFirst.map((check) => check.reportTime),
                valueFormatter: formatDateTime,
              },
            ]}
            yAxis={[{ min: 0, width: 70 }]}
            series={[
              {
                data: oldestFirst.map((check) => check.invocationCount),
                label: 'Invocations',
                color: '#0284c7',
                curve: 'linear',
              },
            ]}
            grid={{ horizontal: true }}
          />
        )}
        {!error && (
          <Table size="small">
            <TableHead>
              <TableRow>
                <TableCell>Report Time</TableCell>
                <TableCell align="right">Invocations</TableCell>
                <TableCell align="right">Failure Rate</TableCell>
                <TableCell align="right">Avg Response Time</TableCell>
              </TableRow>
            </TableHead>
            <TableBody>
              {!history ? (
                <TableSkeleton rows={5} columns={4} />
              ) : (
                history.map((check) => (
                  <TableRow key={check.reportTime}>
                    <TableCell>{formatDateTime(check.reportTime)}</TableCell>
                    <TableCell align="right">{check.invocationCount.toLocaleString()}</TableCell>
                    <TableCell align="right">{formatValue(check.failureRate, '%')}</TableCell>
                    <TableCell align="right">{formatValue(check.avgResponseTimeMs, ' ms')}</TableCell>
                  </TableRow>
                ))
              )}
            </TableBody>
          </Table>
        )}
      </DialogContent>
      <DialogActions>
        <Button onClick={onClose}>Close</Button>
      </DialogActions>
    </Dialog>
  );
}

export default ApiHistory;
