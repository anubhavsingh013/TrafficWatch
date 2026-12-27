const STORAGE_KEY = 'spike-analyzer-chat';

export function createChat() {
  return { sessionId: crypto.randomUUID(), messages: [] };
}

export function loadChat() {
  const savedChat = localStorage.getItem(STORAGE_KEY);
  return savedChat ? JSON.parse(savedChat) : createChat();
}

export function saveChat(chat) {
  localStorage.setItem(STORAGE_KEY, JSON.stringify(chat));
}
