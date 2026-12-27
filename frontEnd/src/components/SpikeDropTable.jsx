import { useState } from 'react';
import {
  Chip,
  Link,
  Paper,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TablePagination,
  TableRow,
  TableSortLabel,
} from '@mui/material';
import { formatDateTime } from '../utils/dateUtils';
import { sortRows } from '../utils/tableUtils';

const statusColors = {
  SPIKE: 'error',
  WARNING: 'warning',
  NORMAL: 'success',
  DROP: 'info',
  NEW: 'primary',
  REMOVED: 'default',
};

const columns = [
  { field: 'latestReportTime', label: 'Report Time', width: 190 },
  { field: 'serviceName', label: 'Service' },
  { field: 'apiName', label: 'API' },
  { field: 'latestInvocations', label: 'Invocation', align: 'right', width: 120 },
  { field: 'historicalAvgInvocations', label: 'Baseline', align: 'right', width: 115 },
  { field: 'deltaPercent', label: 'Delta %', align: 'right', width: 105 },
  { field: 'latestFailureRate', label: 'Failure Rate', align: 'right', width: 120 },
  { field: 'status', label: 'Status', align: 'center', width: 115 },
];

const tableStyles = {
  tableLayout: 'fixed',
  minWidth: 1000,
  '& th': { px: 2, py: 1.5, fontWeight: 600, whiteSpace: 'nowrap' },
  '& td': { px: 2, py: 1.5, overflowWrap: 'anywhere', fontVariantNumeric: 'tabular-nums' },
};

function formatFailureRate(rate) {
  return rate === null ? '-' : `${rate}%`;
}

function SpikeDropTable({ rows, onSelectApi }) {
  const [sort, setSort] = useState({ field: 'deltaPercent', direction: 'desc' });
  const [page, setPage] = useState(0);
  const [rowsPerPage, setRowsPerPage] = useState(10);

  function handleSort(field) {
    const isAscending = sort.field === field && sort.direction === 'asc';
    setSort({ field, direction: isAscending ? 'desc' : 'asc' });
    setPage(0);
  }

  function handleRowsPerPageChange(event) {
    setRowsPerPage(Number(event.target.value));
    setPage(0);
  }

  const sortedRows = sortRows(rows, sort.field, sort.direction);
  const maxPage = Math.max(0, Math.ceil(sortedRows.length / rowsPerPage) - 1);
  const currentPage = Math.min(page, maxPage);
  const visibleRows = sortedRows.slice(currentPage * rowsPerPage, currentPage * rowsPerPage + rowsPerPage);

  return (
    <Paper>
      <TableContainer>
        <Table sx={tableStyles}>
          <TableHead>
            <TableRow>
              {columns.map((column) => {
                const isActive = sort.field === column.field;
                return (
                  <TableCell
                    key={column.field}
                    align={column.align}
                    sx={{ width: column.width }}
                    sortDirection={isActive ? sort.direction : false}
                  >
                    <TableSortLabel
                      active={isActive}
                      hideSortIcon={!isActive}
                      direction={isActive ? sort.direction : 'asc'}
                      onClick={() => handleSort(column.field)}
                      sx={{
                        '& .MuiTableSortLabel-icon': {
                          mx: 0.25,
                        },
                      }}
                    >
                      {column.label}
                    </TableSortLabel>
                  </TableCell>
                );
              })}
            </TableRow>
          </TableHead>
          <TableBody>
            {visibleRows.map((row) => {
              const isNew = row.status === 'NEW';
              return (
                <TableRow key={`${row.serviceName}-${row.apiName}`} hover>
                  <TableCell sx={{ whiteSpace: 'nowrap' }}>{formatDateTime(row.latestReportTime)}</TableCell>
                  <TableCell>{row.serviceName}</TableCell>
                  <TableCell>
                    <Link component="button" variant="body2" align="left" onClick={() => onSelectApi(row)}>
                      {row.apiName}
                    </Link>
                  </TableCell>
                  <TableCell align="right">{row.latestInvocations.toLocaleString()}</TableCell>
                  <TableCell align="right">
                    {isNew ? '-' : Math.round(row.historicalAvgInvocations).toLocaleString()}
                  </TableCell>
                  <TableCell align="right">{isNew ? '-' : `${row.deltaPercent.toFixed(1)}%`}</TableCell>
                  <TableCell align="right">{formatFailureRate(row.latestFailureRate)}</TableCell>
                  <TableCell align="center">
                    <Chip label={row.status} color={statusColors[row.status]} size="small" />
                  </TableCell>
                </TableRow>
              );
            })}
            {rows.length === 0 && (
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
        count={sortedRows.length}
        page={currentPage}
        onPageChange={(_, nextPage) => setPage(nextPage)}
        rowsPerPage={rowsPerPage}
        onRowsPerPageChange={handleRowsPerPageChange}
        rowsPerPageOptions={[10, 25, 50, 100]}
      />
    </Paper>
  );
}

export default SpikeDropTable;
