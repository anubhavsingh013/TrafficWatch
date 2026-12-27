import { useState } from 'react';
import {
  Link,
  Paper,
  Stack,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TablePagination,
  TableRow,
  TableSortLabel,
  TextField,
} from '@mui/material';
import { formatChange, formatMetric, metrics } from '../utils/compareUtils';
import { sortRows } from '../utils/tableUtils';

const [calls, failureRate, responseTime, share] = metrics;

const columns = [
  { field: 'serviceName', label: 'Service' },
  { field: 'apiName', label: 'API' },
  { field: 'beforeCalls', label: 'Calls before', align: 'right', width: 130 },
  { field: 'afterCalls', label: 'Calls after', align: 'right', width: 120 },
  { field: 'callsChange', label: 'Change', align: 'right', width: 110 },
  { field: 'failureRate', label: 'Failure rate', align: 'right', width: 150 },
  { field: 'responseTime', label: 'Response time', align: 'right', width: 170 },
  { field: 'share', label: 'Traffic share', align: 'right', width: 150 },
];

const tableStyles = {
  tableLayout: 'fixed',
  minWidth: 1200,
  '& th': { px: 2, py: 1.5, fontWeight: 600, whiteSpace: 'nowrap' },
  '& td': { px: 2, py: 1.5, overflowWrap: 'anywhere', fontVariantNumeric: 'tabular-nums' },
};

function formatBeforeAfter(api, metric) {
  return `${formatMetric(api.before[metric.key], metric)} → ${formatMetric(api.after[metric.key], metric)}`;
}

function CompareTable({ apis, onSelectApi }) {
  const [searchText, setSearchText] = useState('');
  const [sort, setSort] = useState({ field: 'callsChange', direction: 'desc' });
  const [page, setPage] = useState(0);
  const [rowsPerPage, setRowsPerPage] = useState(10);

  function handleSort(field) {
    const isDescending = sort.field === field && sort.direction === 'desc';
    setSort({ field, direction: isDescending ? 'asc' : 'desc' });
    setPage(0);
  }

  const text = searchText.trim().toLowerCase();
  const matchingApis = apis.filter(
    (api) =>
      (api.serviceName ?? '').toLowerCase().includes(text) ||
      (api.apiName ?? '').toLowerCase().includes(text),
  );
  const sortedApis = sortRows(matchingApis, sort.field, sort.direction);
  const lastPage = Math.max(0, Math.ceil(sortedApis.length / rowsPerPage) - 1);
  const currentPage = Math.min(page, lastPage);
  const visibleApis = sortedApis.slice(currentPage * rowsPerPage, (currentPage + 1) * rowsPerPage);

  return (
    <Stack spacing={2}>
      <TextField
        fullWidth
        size="small"
        type="search"
        label="Search service or API"
        value={searchText}
        onChange={(event) => setSearchText(event.target.value)}
      />
      <Paper variant="outlined">
        <TableContainer>
          <Table sx={tableStyles}>
            <TableHead>
              <TableRow>
                {columns.map((column) => (
                  <TableCell
                    key={column.field}
                    align={column.align}
                    sx={{ width: column.width }}
                    sortDirection={sort.field === column.field ? sort.direction : false}
                  >
                    <TableSortLabel
                      active={sort.field === column.field}
                      hideSortIcon={sort.field !== column.field}
                      direction={sort.field === column.field ? sort.direction : 'desc'}
                      onClick={() => handleSort(column.field)}
                    >
                      {column.label}
                    </TableSortLabel>
                  </TableCell>
                ))}
              </TableRow>
            </TableHead>
            <TableBody>
              {visibleApis.map((api) => (
                <TableRow key={api.key} hover>
                  <TableCell>{api.serviceName}</TableCell>
                  <TableCell>
                    <Link component="button" variant="body2" align="left" onClick={() => onSelectApi(api)}>
                      {api.apiName && api.apiName.trim() ? api.apiName : '(Blank API)'}
                    </Link>
                  </TableCell>
                  <TableCell align="right">{formatMetric(api.beforeCalls, calls)}</TableCell>
                  <TableCell align="right">{formatMetric(api.afterCalls, calls)}</TableCell>
                  <TableCell align="right">{formatChange(api.callsChange)}</TableCell>
                  <TableCell align="right">{formatBeforeAfter(api, failureRate)}</TableCell>
                  <TableCell align="right">{formatBeforeAfter(api, responseTime)}</TableCell>
                  <TableCell align="right">{formatBeforeAfter(api, share)}</TableCell>
                </TableRow>
              ))}
              {sortedApis.length === 0 && (
                <TableRow>
                  <TableCell colSpan={columns.length} align="center">
                    No APIs found.
                  </TableCell>
                </TableRow>
              )}
            </TableBody>
          </Table>
        </TableContainer>
        <TablePagination
          component="div"
          count={sortedApis.length}
          page={currentPage}
          onPageChange={(_, nextPage) => setPage(nextPage)}
          rowsPerPage={rowsPerPage}
          onRowsPerPageChange={(event) => {
            setRowsPerPage(Number(event.target.value));
            setPage(0);
          }}
          rowsPerPageOptions={[10, 25, 50, 100]}
        />
      </Paper>
    </Stack>
  );
}

export default CompareTable;
