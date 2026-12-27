import { useState } from 'react';
import { MenuItem, Stack, TextField } from '@mui/material';
import ApiHistory from './ApiHistory';
import SpikeDropTable from './SpikeDropTable';
import { filterApis } from '../utils/analysisUtils';

const statusOptions = [
  { value: 'ALL', label: 'All' },
  { value: 'SPIKE', label: 'Spike' },
  { value: 'DROP', label: 'Drop' },
  { value: 'WARNING', label: 'Warning' },
  { value: 'NEW', label: 'New' },
  { value: 'REMOVED', label: 'Removed' },
  { value: 'HIGH_FAILURE', label: 'High Failure Rate' },
];

function TrafficAnalysis({ rows, statusFilter, onStatusChange }) {
  const [searchText, setSearchText] = useState('');
  const [selectedApi, setSelectedApi] = useState(null);

  function handleStatusChange(event) {
    const value = event.target.value;
    onStatusChange(value === 'ALL' ? '' : value);
  }

  return (
    <Stack spacing={2}>
      <Stack direction={{ xs: 'column', sm: 'row' }} spacing={2}>
        <TextField
          fullWidth
          size="small"
          type="search"
          label="Search service or API"
          value={searchText}
          onChange={(event) => setSearchText(event.target.value)}
        />
        <TextField
          select
          size="small"
          label="Status"
          value={statusFilter || 'ALL'}
          onChange={handleStatusChange}
          sx={{ minWidth: 200 }}
        >
          {statusOptions.map((option) => (
            <MenuItem key={option.value} value={option.value}>
              {option.label}
            </MenuItem>
          ))}
        </TextField>
      </Stack>

      <SpikeDropTable rows={filterApis(rows, searchText, statusFilter)} onSelectApi={setSelectedApi} />

      {selectedApi && (
        <ApiHistory
          key={`${selectedApi.serviceName}-${selectedApi.apiName}`}
          serviceName={selectedApi.serviceName}
          apiName={selectedApi.apiName}
          onClose={() => setSelectedApi(null)}
        />
      )}
    </Stack>
  );
}

export default TrafficAnalysis;
