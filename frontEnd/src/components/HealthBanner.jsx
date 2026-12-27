import { Alert } from '@mui/material';

function countApis(count) {
  return count === 1 ? '1 API' : `${count} APIs`;
}

function getHealth(summary, isFirstReport) {
  if (isFirstReport) {
    return {
      severity: 'info',
      title: 'First report',
    };
  }
  if (summary.spikeCount > 0) {
    return {
      severity: 'error',
      title: `Possible attack: ${countApis(summary.spikeCount)} spiking`,
    };
  }
  if (summary.warningCount + summary.dropCount > 0) {
    return {
      severity: 'warning',
      title: `Traffic changed on ${countApis(summary.warningCount + summary.dropCount)}`,
    };
  }
  return {
    severity: 'success',
    title: 'Traffic looks normal',
  };
}

function HealthBanner({ summary, isFirstReport, onClose }) {
  const health = getHealth(summary, isFirstReport);

  return (
    <Alert severity={health.severity} onClose={onClose}>
      {health.title}
    </Alert>
  );
}

export default HealthBanner;
