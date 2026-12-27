import { useState } from 'react';
import { Alert, Box, Button, CircularProgress, Paper, Stack, Typography } from '@mui/material';
import CloudUploadIcon from '@mui/icons-material/CloudUploadOutlined';
import ScheduleIcon from '@mui/icons-material/Schedule';
import { DatePicker } from '@mui/x-date-pickers/DatePicker';
import { TimePicker } from '@mui/x-date-pickers/TimePicker';
import dayjs from 'dayjs';
import { Link } from 'react-router-dom';
import { uploadReport } from '../api/metricsApi';
import { getErrorMessage } from '../api/apiClient';
import { extractDateFromFileName, formatDateTime } from '../utils/dateUtils';

function UploadResult({ result }) {
  const skipped = [
    { count: result.otherServiceCount, label: 'other services' },
    { count: result.skippedDuplicateCount, label: 'duplicates' },
    { count: result.invalidRowCount, label: 'invalid' },
  ].filter((item) => item.count > 0);

  return (
    <Alert
      severity="success"
      action={
        <Button
          color="inherit"
          component={Link}
          to={`/?reportTime=${encodeURIComponent(`${result.reportTime}:00`)}`}
        >
          View
        </Button>
      }
    >
      Saved {result.insertedCount} of {result.totalRows} rows ({formatDateTime(result.reportTime)}).
      {skipped.length > 0 && ` Skipped: ${skipped.map((item) => `${item.count} ${item.label}`).join(', ')}.`}
    </Alert>
  );
}

function UploadForm() {
  const [file, setFile] = useState(null);
  const [date, setDate] = useState(() => dayjs());
  const [time, setTime] = useState(() => dayjs());
  const [timeEdited, setTimeEdited] = useState(false);
  const [dragging, setDragging] = useState(false);
  const [uploading, setUploading] = useState(false);
  const [result, setResult] = useState(null);
  const [error, setError] = useState('');

  const hasInvalidTime = [date, time].some((value) => value && !value.isValid());

  function clearMessages() {
    setResult(null);
    setError('');
  }

  function setCurrentTime() {
    const now = dayjs();
    setDate(now);
    setTime(now);
    setTimeEdited(false);
  }

  function handleFile(selectedFile) {
    if (!selectedFile || uploading) {
      return;
    }
    setFile(selectedFile);
    const detectedDate = extractDateFromFileName(selectedFile.name);
    if (detectedDate) {
      setDate(detectedDate);
      setTime(dayjs());
      setTimeEdited(false);
    } else if (!timeEdited) {
      setCurrentTime();
    }
    clearMessages();
  }

  function handleFileInput(event) {
    handleFile(event.target.files[0]);
    event.target.value = '';
  }

  function handleDrop(event) {
    event.preventDefault();
    setDragging(false);
    handleFile(event.dataTransfer.files[0]);
  }

  function handleDragOver(event) {
    event.preventDefault();
    setDragging(true);
  }

  function handleDateChange(value) {
    setDate(value);
    setTimeEdited(true);
    clearMessages();
  }

  function handleTimeChange(value) {
    setTime(value);
    setTimeEdited(true);
    clearMessages();
  }

  async function handleUpload() {
    const now = dayjs();
    const reportTime = `${(date ?? now).format('YYYY-MM-DD')}T${(time ?? now).format('HH:mm')}`;

    setUploading(true);
    clearMessages();
    try {
      const response = await uploadReport(file, reportTime);
      setResult({ ...response, reportTime });
      setFile(null);
      setCurrentTime();
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setUploading(false);
    }
  }

  return (
    <Paper variant="outlined" sx={{ p: 3 }}>
      <Stack spacing={3}>
        <Box>
          <Typography variant="subtitle1" component="h2" sx={{ fontWeight: 600, mb: 1.5 }}>
            Report file
          </Typography>
          <Box
            onDrop={handleDrop}
            onDragOver={handleDragOver}
            onDragLeave={() => setDragging(false)}
            sx={{
              p: 3,
              textAlign: 'center',
              border: '2px dashed',
              borderColor: dragging ? 'primary.main' : 'divider',
              borderRadius: 2,
            }}
          >
            <CloudUploadIcon color="action" fontSize="large" />
            <Typography sx={{ mb: 1.5, overflowWrap: 'anywhere' }}>
              {file ? file.name : 'Drop CSV, Excel, or JSON here'}
            </Typography>
            <Button variant="outlined" component="label" disabled={uploading}>
              {file ? 'Change file' : 'Browse files'}
              <input type="file" hidden accept=".json,.csv,.xls,.xlsx" onChange={handleFileInput} />
            </Button>
          </Box>
        </Box>

        <Box>
          <Typography variant="subtitle1" component="h2" sx={{ fontWeight: 600, mb: 1.5 }}>
            Report date and time
          </Typography>
          <Box sx={{ display: 'grid', gridTemplateColumns: { xs: '1fr', sm: '1fr 1fr' }, gap: 2 }}>
            <DatePicker
              label="Date"
              format="DD/MM/YYYY"
              value={date}
              disableFuture
              disabled={uploading}
              onChange={handleDateChange}
            />
            <TimePicker
              label="Time"
              format="hh:mm A"
              ampm
              value={time}
              disabled={uploading}
              onChange={handleTimeChange}
            />
            <Button
              variant="outlined"
              startIcon={<ScheduleIcon />}
              onClick={() => {
                setCurrentTime();
                clearMessages();
              }}
              disabled={uploading}
              sx={{ gridColumn: '1 / -1' }}
            >
              Use current date and time
            </Button>
          </Box>
        </Box>

        <Button
          variant="contained"
          size="large"
          startIcon={uploading ? <CircularProgress size={18} color="inherit" /> : <CloudUploadIcon />}
          onClick={handleUpload}
          disabled={!file || hasInvalidTime || uploading}
        >
          {uploading ? 'Uploading...' : 'Upload'}
        </Button>

        {error && <Alert severity="error">{error}</Alert>}
        {result && <UploadResult result={result} />}
      </Stack>
    </Paper>
  );
}

export default UploadForm;
