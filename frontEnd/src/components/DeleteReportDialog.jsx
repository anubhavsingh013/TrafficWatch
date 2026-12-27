import { useState } from 'react';
import {
  Alert,
  Button,
  Dialog,
  DialogActions,
  DialogContent,
  DialogContentText,
  DialogTitle,
} from '@mui/material';
import { getErrorMessage } from '../api/apiClient';
import { deleteReportByTime } from '../api/metricsApi';
import { formatDateTime } from '../utils/dateUtils';

function DeleteReportDialog({ reportTime, onClose, onDeleted }) {
  const [deleting, setDeleting] = useState(false);
  const [error, setError] = useState('');

  async function handleDelete() {
    setDeleting(true);
    setError('');
    try {
      await deleteReportByTime(reportTime);
      onDeleted();
    } catch (err) {
      setError(getErrorMessage(err));
      setDeleting(false);
    }
  }

  return (
    <Dialog open onClose={deleting ? undefined : onClose}>
      <DialogTitle>Delete this report?</DialogTitle>
      <DialogContent>
        <DialogContentText>
          The report from {formatDateTime(reportTime)} will be removed permanently. Later reports will no longer be
          compared with it.
        </DialogContentText>
        {error && (
          <Alert severity="error" sx={{ mt: 2 }}>
            {error}
          </Alert>
        )}
      </DialogContent>
      <DialogActions>
        <Button onClick={onClose} disabled={deleting}>
          Cancel
        </Button>
        <Button color="error" variant="contained" onClick={handleDelete} disabled={deleting}>
          {deleting ? 'Deleting...' : 'Delete'}
        </Button>
      </DialogActions>
    </Dialog>
  );
}

export default DeleteReportDialog;
