import { Box } from '@mui/material';
import RankingCard from './RankingCard';
import { getServicesByFailureRate, getTopInvokedApis } from '../utils/analysisUtils';

function TopRankings({ rows }) {
  const topApis = getTopInvokedApis(rows).map((row) => ({
    id: `${row.serviceName}-${row.apiName}`,
    name: row.apiName,
    description: row.serviceName,
    value: row.latestInvocations.toLocaleString(),
  }));

  const failingServices = getServicesByFailureRate(rows).map((service) => ({
    id: service.serviceName,
    name: service.serviceName,
    value: `${service.failureRate.toFixed(2)}%`,
  }));

  return (
    <Box sx={{ display: 'grid', gridTemplateColumns: { xs: '1fr', md: '1fr 1fr' }, gap: 2 }}>
      <RankingCard title="Top APIs by Invocation Count" items={topApis} />
      <RankingCard title="Services with Highest Failure Rate" items={failingServices} />
    </Box>
  );
}

export default TopRankings;
