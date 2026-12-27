import { useEffect, useState } from 'react';
import { Alert, Box, Button, InputBase, Paper, Stack, Typography } from '@mui/material';
import { sendChatMessage } from '../api/chatApi';
import { getErrorMessage } from '../api/apiClient';
import { createChat, loadChat, saveChat } from '../utils/chatStorage';

function formatReply(text) {
  const parts = text.replace(/^(\s*)\* /gm, '$1- ').split(/\*\*(.+?)\*\*/g);
  return parts.map((part, index) => (index % 2 === 1 ? <strong key={index}>{part}</strong> : part));
}

function ChatMessage({ message }) {
  const isUser = message.role === 'user';

  return (
    <Typography
      sx={{
        whiteSpace: 'pre-wrap',
        overflowWrap: 'anywhere',
        alignSelf: isUser ? 'flex-end' : 'flex-start',
        maxWidth: isUser ? '80%' : '100%',
        bgcolor: isUser ? '#f1f5f9' : '#ffffff',
        border: '1px solid',
        borderColor: isUser ? '#cbd5e1' : '#e2e8f0',
        borderRadius: 2.5,
        px: 2,
        py: 1.25,
      }}
    >
      {isUser ? message.text : formatReply(message.text)}
    </Typography>
  );
}

function ChatBox() {
  const [chat, setChat] = useState(loadChat);
  const [input, setInput] = useState('');
  const [sending, setSending] = useState(false);
  const [error, setError] = useState('');
  const { sessionId, messages } = chat;

  useEffect(() => {
    saveChat(chat);
  }, [chat]);

  function addMessage(role, text) {
    setChat((current) => ({ ...current, messages: [...current.messages, { role, text }] }));
  }

  function handleNewChat() {
    setChat(createChat());
    setError('');
  }

  async function handleSubmit(event) {
    event.preventDefault();
    const message = input.trim();
    if (!message || sending) {
      return;
    }

    addMessage('user', message);
    setInput('');
    setSending(true);
    setError('');
    try {
      const reply = await sendChatMessage(sessionId, message);
      addMessage('assistant', reply.answer);
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setSending(false);
    }
  }

  function handleKeyDown(event) {
    if (event.key === 'Enter' && !event.shiftKey && !event.nativeEvent.isComposing) {
      handleSubmit(event);
    }
  }

  return (
    <Stack spacing={2} sx={{ maxWidth: 800, mx: 'auto' }}>
      {messages.map((message, index) => (
        <ChatMessage key={index} message={message} />
      ))}
      {sending && <Typography color="text.secondary">Thinking...</Typography>}
      {error && <Alert severity="error">{error}</Alert>}

      <Paper
        component="form"
        variant="outlined"
        onSubmit={handleSubmit}
        sx={{
          p: 2,
          borderRadius: 3,
          borderWidth: 1.5,
          borderColor: '#cbd5e1',
          boxShadow: '0 2px 8px rgba(15, 23, 42, 0.06)',
          position: 'sticky',
          bottom: 16,
          transition: 'border-color 0.2s ease, box-shadow 0.2s ease',
          '&:focus-within': {
            borderColor: '#1e293b',
            boxShadow: '0 4px 14px rgba(15, 23, 42, 0.12)',
          },
        }}
      >
        <InputBase
          fullWidth
          multiline
          minRows={2}
          maxRows={8}
          disabled={sending}
          placeholder="How can I help you?"
          value={input}
          onChange={(event) => setInput(event.target.value)}
          onKeyDown={handleKeyDown}
          sx={{
            '& textarea::placeholder': {
              color: '#475569',
              opacity: 0.85,
            },
          }}
        />
        <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mt: 1.5 }}>
          <Button size="small" onClick={handleNewChat} disabled={sending || messages.length === 0}>
            New Chat
          </Button>
          <Button type="submit" size="small" variant="contained" disabled={sending || !input.trim()}>
            Send
          </Button>
        </Box>
      </Paper>
    </Stack>
  );
}

export default ChatBox;
