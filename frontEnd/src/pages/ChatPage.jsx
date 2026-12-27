import { Box } from '@mui/material';
import ChatBox from '../components/ChatBox';

function ChatPage() {
  return (
    <Box sx={{ maxWidth: 800, mx: 'auto', px: 2, py: 1 }}>
      <ChatBox />
    </Box>
  );
}

export default ChatPage;
