import { Skeleton, TableCell, TableRow } from '@mui/material';

function TableSkeleton({ rows = 5, columns = 4 }) {
  return Array.from({ length: rows }, (_, rowIndex) => (
    <TableRow key={rowIndex}>
      {Array.from({ length: columns }, (_, colIndex) => (
        <TableCell key={colIndex}>
          <Skeleton variant="text" animation="wave" height={24} />
        </TableCell>
      ))}
    </TableRow>
  ));
}

export default TableSkeleton;
