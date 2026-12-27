function compareValues(first, second) {
  if (typeof first === 'string') {
    return first.localeCompare(second);
  }
  return (first ?? -Infinity) > (second ?? -Infinity) ? 1 : -1;
}

export function sortRows(rows, field, direction) {
  const sign = direction === 'asc' ? 1 : -1;
  return [...rows].sort((a, b) => {
    if (a[field] === b[field]) {
      return 0;
    }
    return sign * compareValues(a[field], b[field]);
  });
}
