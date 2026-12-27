import { Card, CardContent, List, ListItem, ListItemText, Typography } from '@mui/material';

function RankingCard({ title, items }) {
  return (
    <Card>
      <CardContent>
        <Typography variant="h6">{title}</Typography>
        {items.length === 0 && <Typography color="text.secondary">No data yet.</Typography>}
        <List dense>
          {items.map((item) => (
            <ListItem key={item.id} disableGutters>
              <ListItemText primary={item.name} secondary={item.description} />
              <Typography sx={{ fontWeight: 'bold', ml: 2 }}>{item.value}</Typography>
            </ListItem>
          ))}
        </List>
      </CardContent>
    </Card>
  );
}

export default RankingCard;
