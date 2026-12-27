package com.spikeanalyzer.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;

import com.spikeanalyzer.dto.ChatReplyResponse;
import com.spikeanalyzer.dto.ChatRequest;
import com.spikeanalyzer.exception.AiServiceException;
import com.spikeanalyzer.exception.BadRequestException;
import com.spikeanalyzer.repository.ChatSessionRepository;
import com.spikeanalyzer.validator.ChatReplyValidator;
import com.spikeanalyzer.validator.ChatRequestValidator;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.client.ChatClient.CallResponseSpec;
import org.springframework.ai.chat.client.ChatClient.ChatClientRequestSpec;
import org.springframework.ai.chat.client.ChatClient;

@ExtendWith(MockitoExtension.class)
class ChatServiceTest {

    @Mock
    private ChatClient chatClient;

    @Mock
    private ChatClientRequestSpec requestSpec;

    @Mock
    private CallResponseSpec responseSpec;

    @Spy
    private ChatSessionRepository sessionRepository = new ChatSessionRepository();

    @Spy
    private ChatRequestValidator validator = new ChatRequestValidator();

    @Spy
    private ChatReplyValidator replyValidator = new ChatReplyValidator();

    @InjectMocks
    private ChatService service;

    @BeforeEach
    void setUp() {
        lenient().when(chatClient.prompt()).thenReturn(requestSpec);
        lenient().when(requestSpec.messages(anyList())).thenReturn(requestSpec);
        lenient().when(requestSpec.user(anyString())).thenReturn(requestSpec);
        lenient().when(requestSpec.call()).thenReturn(responseSpec);
    }

    @Test
    void chat_Test() {
        doReturn("BCC looks normal.").when(responseSpec).content();
        ChatReplyResponse normalReply = service.chat(new ChatRequest("session-1", "How is BCC doing?"));
        assertEquals("session-1", normalReply.getSessionId());
        assertEquals("BCC looks normal.", normalReply.getAnswer());
        assertEquals(2, sessionRepository.findHistory("session-1").size());

        String leakedReply = "{\"name\":\"getAllServiceNames\",\"parameters\":{}}";
        doReturn(leakedReply, "You have 3 services.").when(responseSpec).content();
        ChatReplyResponse retriedReply = service.chat(new ChatRequest("session-2", "List services"));
        assertEquals("You have 3 services.", retriedReply.getAnswer());

        doReturn(leakedReply, leakedReply).when(responseSpec).content();
        ChatReplyResponse secondReply = service.chat(new ChatRequest("session-3", "List services"));
        assertEquals(leakedReply, secondReply.getAnswer());
        assertEquals(leakedReply, sessionRepository.findHistory("session-3").get(1).getText());

        assertThrows(BadRequestException.class, () -> service.chat(new ChatRequest("", "hi")));
    }

    @Test
    void callAiModel_Test() {
        doReturn("3 APIs are spiking.").when(responseSpec).content();
        assertEquals("3 APIs are spiking.", service.callAiModel(List.of(), "Which APIs spiked?"));

        doReturn("   ").when(responseSpec).content();
        assertThrows(AiServiceException.class, () -> service.callAiModel(List.of(), "test"));

        doThrow(new RuntimeException("Connection refused")).when(responseSpec).content();
        assertThrows(AiServiceException.class, () -> service.callAiModel(List.of(), "test"));
    }
}
