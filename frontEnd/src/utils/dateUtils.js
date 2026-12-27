import dayjs from 'dayjs';

export function getDatePart(isoDateTime) {
  return isoDateTime.split('T')[0];
}

export function formatDate(isoDate) {
  const [year, month, day] = isoDate.split('-');
  return `${day}/${month}/${year}`;
}

export function formatTime(isoDateTime) {
  const [hour, minute] = isoDateTime.split('T')[1].split(':');
  const period = Number(hour) >= 12 ? 'PM' : 'AM';
  const displayHour = String(Number(hour) % 12 || 12).padStart(2, '0');
  return `${displayHour}:${minute} ${period}`;
}

export function formatDateTime(isoDateTime) {
  return `${formatDate(getDatePart(isoDateTime))}, ${formatTime(isoDateTime)}`;
}

function toValidDate(year, month, day) {
  if (year < 2000 || year > 2100 || month < 1 || month > 12 || day < 1 || day > 31) {
    return null;
  }
  const iso = `${year}-${String(month).padStart(2, '0')}-${String(day).padStart(2, '0')}`;
  const parsed = dayjs(iso);
  if (!parsed.isValid() || parsed.year() !== year || parsed.month() + 1 !== month || parsed.date() !== day) {
    return null;
  }
  return parsed;
}

export function extractDateFromFileName(fileName) {
  if (!fileName) {
    return null;
  }
  const ymdMatch = fileName.match(/(?<!\d)(\d{4})[-_.](\d{2})[-_.](\d{2})(?!\d)/);
  if (ymdMatch) {
    return toValidDate(Number(ymdMatch[1]), Number(ymdMatch[2]), Number(ymdMatch[3]));
  }
  const dmyMatch = fileName.match(/(?<!\d)(\d{2})[-_.](\d{2})[-_.](\d{4})(?!\d)/);
  if (dmyMatch) {
    return toValidDate(Number(dmyMatch[3]), Number(dmyMatch[2]), Number(dmyMatch[1]));
  }
  const compactYmd = fileName.match(/(?<!\d)(20\d{2})(\d{2})(\d{2})(?!\d)/);
  if (compactYmd) {
    return toValidDate(Number(compactYmd[1]), Number(compactYmd[2]), Number(compactYmd[3]));
  }
  const compactDmy = fileName.match(/(?<!\d)(\d{2})(\d{2})(20\d{2})(?!\d)/);
  if (compactDmy) {
    return toValidDate(Number(compactDmy[3]), Number(compactDmy[2]), Number(compactDmy[1]));
  }
  return null;
}
