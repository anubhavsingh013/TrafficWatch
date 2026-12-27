import { useEffect, useState } from 'react';
import {
  Box,
  Button,
  IconButton,
  LinearProgress,
  Paper,
  Stack,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TablePagination,
  TableRow,
  Tooltip,
  Typography,
} from '@mui/material';
import DeleteOutlineIcon from '@mui/icons-material/DeleteOutlined';
import UploadFileIcon from '@mui/icons-material/UploadFile';
import VisibilityIcon from '@mui/icons-material/VisibilityOutlined';
import { Link } from 'react-router-dom';
import { getErrorMessage } from '../api/apiClient';
import { getReports } from '../api/metricsApi';
import DeleteReportDialog from '../components/DeleteReportDialog';
import ErrorToast from '../components/ErrorToast';
import TableSkeleton from '../components/TableSkeleton';
import { formatDateTime } from '../utils/dateUtils';

function ReportsPage() {
  const [reports, setReports] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [reloadCount, setReloadCount] = useState(0);
  const [timeToDelete, setTimeToDelete] = useState('');
  const [page, setPage] = useState(0);
  const [rowsPerPage, setRowsPerPage] = useState(10);

  useEffect(() => {
    let isActive = true;
    async function loadReports() {
      setLoading(true);
      setError('');
      try {
        const savedReports = await getReports();
        if (isActive) {
          setReports(savedReports);
        }
      } catch (err) {
        if (isActive) {
          setError(getErrorMessage(err));
        }
      } finally {
        if (isActive) {
          setLoading(false);
        }
      }
    }
    loadReports();
    return () => {
      isActive = false;
    };
  }, [reloadCount]);

  function handleDeleted() {
    setReports((current) => current.filter((report) => report.reportTime !== timeToDelete));
    setTimeToDelete('');
    setReloadCount((count) => count + 1);
  }

  function handleRowsPerPageChange(event) {
    setRowsPerPage(Number(event.target.value));
    setPage(0);
  }

  const lastPage = Math.max(0, Math.ceil(reports.length / rowsPerPage) - 1);
  const currentPage = Math.min(page, lastPage);
  const visibleReports = reports.slice(currentPage * rowsPerPage, (currentPage + 1) * rowsPerPage);

  return (
    <Stack spacing={3}>
      <Stack direction="row" sx={{ alignItems: 'center', justifyContent: 'space-between', gap: 2 }}>
        <Typography variant="h4" component="h1">
          Reports
        </Typography>
        <Button variant="contained" startIcon={<UploadFileIcon />} component={Link} to="/upload">
          Upload
        </Button>
      </Stack>

      <Box sx={{ height: 4 }}>{loading && <LinearProgress />}</Box>
      {error && <ErrorToast message={error} />}

      <Paper variant="outlined">
        <TableContainer>
          <Table>
            <TableHead>
              <TableRow>
                <TableCell>Report Time</TableCell>
                <TableCell>File</TableCell>
                <TableCell align="right">APIs</TableCell>
                <TableCell align="right">Actions</TableCell>
              </TableRow>
            </TableHead>
            <TableBody>
              {loading && reports.length === 0 ? (
                <TableSkeleton rows={5} columns={4} />
              ) : (
                visibleReports.map((report) => {
                  const label = formatDateTime(report.reportTime);
                  return (
                    <TableRow key={report.reportTime} hover>
                      <TableCell sx={{ whiteSpace: 'nowrap' }}>{label}</TableCell>
                      <TableCell sx={{ overflowWrap: 'anywhere' }}>{report.fileNames.join(', ') || '-'}</TableCell>
                      <TableCell align="right">{report.apiCount.toLocaleString()}</TableCell>
                      <TableCell align="right" sx={{ whiteSpace: 'nowrap' }}>
                        <Tooltip title="View">
                          <IconButton
                            color="primary"
                            component={Link}
                            to={`/?reportTime=${encodeURIComponent(report.reportTime)}`}
                            aria-label={`View report ${label}`}
                          >
                            <VisibilityIcon />
                          </IconButton>
                        </Tooltip>
                        <Tooltip title="Delete">
                          <IconButton
                            color="error"
                            onClick={() => setTimeToDelete(report.reportTime)}
                            aria-label={`Delete report ${label}`}
                          >
                            <DeleteOutlineIcon />
                          </IconButton>
                        </Tooltip>
                      </TableCell>
                    </TableRow>
                  );
                })
              )}
              {error && (
                <TableRow>
                  <TableCell colSpan={4} align="center">
                    Could not load reports
                    <Button size="small" sx={{ ml: 1 }} onClick={() => setReloadCount((count) => count + 1)}>
                      Try again
                    </Button>
                  </TableCell>
                </TableRow>
              )}
              {!loading && !error && reports.length === 0 && (
                <TableRow>
                  <TableCell colSpan={4} align="center">
                    No reports yet
                  </TableCell>
                </TableRow>
              )}
            </TableBody>
          </Table>
        </TableContainer>
        <TablePagination
          component="div"
          count={reports.length}
          page={currentPage}
          onPageChange={(_, nextPage) => setPage(nextPage)}
          rowsPerPage={rowsPerPage}
          onRowsPerPageChange={handleRowsPerPageChange}
          rowsPerPageOptions={[10, 25, 50, 100]}
        />
      </Paper>

      {timeToDelete && (
        <DeleteReportDialog
          reportTime={timeToDelete}
          onClose={() => setTimeToDelete('')}
          onDeleted={handleDeleted}
        />
      )}
    </Stack>
  );
}

export default ReportsPage;
