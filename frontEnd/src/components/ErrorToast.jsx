import { useState } from 'react';
import { Alert, Snackbar } from '@mui/material';

function ErrorToast({ message }) {
  const [open, setOpen] = useState(true);

  function handleClose(_, reason) {
    if (reason !== 'clickaway') {
      setOpen(false);
    }
  }

  return (
    <Snackbar
      open={open}
      autoHideDuration={5000}
      onClose={handleClose}
      anchorOrigin={{ vertical: 'bottom', horizontal: 'right' }}
    >
      <Alert severity="error" onClose={handleClose} sx={{ py: 0, alignItems: 'center' }}>
        {message}
      </Alert>
    </Snackbar>
  );
}

export default ErrorToast;
