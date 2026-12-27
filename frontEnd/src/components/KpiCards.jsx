import { Box, Card, CardActionArea, CardContent, Typography } from '@mui/material';

function KpiCards({ summary, selectedFilter, onSelect }) {
  const kpis = [
    {
      label: 'Spikes',
      value: summary.spikeCount,
      filter: 'SPIKE',
      color: 'error.main',
    },
    {
      label: 'Warnings',
      value: summary.warningCount,
      filter: 'WARNING',
      color: 'warning.main',
    },
    {
      label: 'Drops',
      value: summary.dropCount,
      filter: 'DROP',
      color: 'info.main',
    },
    {
      label: 'High Failure Rate',
      value: summary.highFailureCount,
      filter: 'HIGH_FAILURE',
      color: 'error.main',
    },
  ];

  return (
    <Box sx={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(200px, 1fr))', gap: 2 }}>
      {kpis.map((kpi) => {
        const isSelected = selectedFilter === kpi.filter;
        return (
          <Card
            key={kpi.filter}
            variant="outlined"
            sx={{ borderColor: isSelected ? 'primary.main' : 'divider' }}
          >
            <CardActionArea
              aria-pressed={isSelected}
              onClick={() => onSelect(isSelected ? '' : kpi.filter)}
              sx={{ height: '100%' }}
            >
              <CardContent>
                <Typography color="text.secondary" sx={{ fontWeight: 600 }}>
                  {kpi.label}
                </Typography>
                <Typography variant="h4" sx={{ mt: 0.5, color: kpi.value > 0 ? kpi.color : 'text.primary' }}>
                  {kpi.value}
                </Typography>
              </CardContent>
            </CardActionArea>
          </Card>
        );
      })}
    </Box>
  );
}

export default KpiCards;
