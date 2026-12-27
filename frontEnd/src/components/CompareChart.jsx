import { useState } from 'react';
import { Paper, ToggleButton, ToggleButtonGroup, Typography, useMediaQuery } from '@mui/material';
import { BarChart } from '@mui/x-charts/BarChart';
import { formatMetric, getBiggestChanges, metrics } from '../utils/compareUtils';

const CHART_LIMIT = 10;
const MAX_LABEL_LENGTH = 26;

function getDisplayApiName(apiName) {
  return apiName && apiName.trim() ? apiName.trim() : '(Blank API)';
}

function shorten(text) {
  return text.length > MAX_LABEL_LENGTH ? `${text.slice(0, MAX_LABEL_LENGTH - 1)}…` : text;
}

function CompareChart({ apis, beforeLabel, afterLabel, onSelectApi }) {
  const isPhone = useMediaQuery('(max-width: 599px)');
  const [metricKey, setMetricKey] = useState('calls');
  const metric = metrics.find((item) => item.key === metricKey);
  const topApis = getBiggestChanges(apis, metricKey, CHART_LIMIT);
  const formatValue = (value) => formatMetric(value, metric);

  function formatApi(key, context) {
    const api = topApis.find((item) => item.key === key);
    if (!api) {
      return '';
    }
    const name = getDisplayApiName(api.apiName);
    return context.location === 'tick' ? shorten(name) : `${name} (${api.serviceName})`;
  }

  function handleAxisClick(_, data) {
    if (data) {
      onSelectApi(topApis[data.dataIndex]);
    }
  }

  return (
    <Paper variant="outlined" sx={{ p: 2 }}>
      <ToggleButtonGroup
        exclusive
        fullWidth
        size="small"
        value={metricKey}
        onChange={(_, value) => value && setMetricKey(value)}
        aria-label="Metric"
        sx={{ maxWidth: 520, display: 'flex', ml: 'auto', mb: 1 }}
      >
        {metrics.map((item) => (
          <ToggleButton key={item.key} value={item.key} sx={{ textTransform: 'none', lineHeight: 1.3 }}>
            {item.label}
          </ToggleButton>
        ))}
      </ToggleButtonGroup>
      {topApis.length === 0 ? (
        <Typography color="text.secondary" sx={{ py: 4, textAlign: 'center' }}>
          No changes
        </Typography>
      ) : (
        <BarChart
          key={metricKey}
          layout="horizontal"
          height={90 + topApis.length * 44}
          yAxis={[
            {
              scaleType: 'band',
              data: topApis.map((api) => api.key),
              valueFormatter: formatApi,
              width: isPhone ? 110 : 190,
            },
          ]}
          xAxis={[{ min: 0, tickNumber: isPhone ? 2 : 6, valueFormatter: formatValue }]}
          series={[
            {
              data: topApis.map((api) => api.before[metricKey]),
              label: beforeLabel,
              color: '#94a3b8',
              valueFormatter: formatValue,
            },
            {
              data: topApis.map((api) => api.after[metricKey]),
              label: afterLabel,
              color: '#0284c7',
              valueFormatter: formatValue,
            },
          ]}
          margin={{ right: 40 }}
          grid={{ vertical: true }}
          onAxisClick={handleAxisClick}
          sx={{ cursor: 'pointer' }}
        />
      )}
    </Paper>
  );
}

export default CompareChart;
