import { Box, Typography } from '@mui/material';
import UploadForm from '../components/UploadForm';

function UploadPage() {
  return (
    <Box sx={{ maxWidth: 640, mx: 'auto' }}>
      <Typography variant="h4" component="h1" sx={{ mb: 3 }}>
        Upload Report
      </Typography>
      <UploadForm />
    </Box>
  );
}

export default UploadPage;
