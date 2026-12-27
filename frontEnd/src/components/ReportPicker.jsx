import { useState } from 'react';
import { Stack, Typography } from '@mui/material';
import { DatePicker } from '@mui/x-date-pickers/DatePicker';
import dayjs from 'dayjs';
import { formatDate, getDatePart } from '../utils/dateUtils';

function ReportPicker({ reportTimes, selectedTime, onSelect }) {
  const [emptyDate, setEmptyDate] = useState('');
  const shownDate = emptyDate || getDatePart(selectedTime);

  function handleDateChange(value) {
    if (!value || !value.isValid()) {
      return;
    }
    const date = value.format('YYYY-MM-DD');
    const latestOfDay = reportTimes.find((time) => getDatePart(time) === date);
    if (latestOfDay) {
      setEmptyDate('');
      onSelect(latestOfDay);
    } else {
      setEmptyDate(date);
    }
  }

  return (
    <Stack direction="row" sx={{ flexWrap: 'wrap', alignItems: 'center', gap: 2 }}>
      {emptyDate && (
        <Typography variant="body2" color="text.secondary">
          No reports on {formatDate(emptyDate)}
        </Typography>
      )}
      <DatePicker
        label="Report date"
        format="DD/MM/YYYY"
        value={dayjs(shownDate)}
        onChange={handleDateChange}
        minDate={dayjs(getDatePart(reportTimes[reportTimes.length - 1]))}
        maxDate={dayjs(getDatePart(reportTimes[0]))}
        slotProps={{ textField: { size: 'small' } }}
      />
    </Stack>
  );
}

export default ReportPicker;
