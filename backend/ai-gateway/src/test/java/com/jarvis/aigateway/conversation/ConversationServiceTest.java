package com.jarvis.aigateway.conversation;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jarvis.aigateway.agent.AgentResponse;
import com.jarvis.aigateway.agent.AgentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConversationServiceTest {
    @Mock
    private ChatConversationRepository conversationRepository;
    @Mock
    private ChatMessageRepository messageRepository;
    @Mock
    private AgentRunRepository agentRunRepository;
    @Mock
    private AgentToolCallRepository toolCallRepository;
    @Mock
    private AgentService agentService;

    private ConversationService service;

    @BeforeEach
    void setUp() {
        TransactionTemplate transactions = mock(TransactionTemplate.class);
        lenient().when(transactions.execute(any())).thenAnswer(invocation -> {
            TransactionCallback<?> callback = invocation.getArgument(0);
            return callback.doInTransaction(mock(TransactionStatus.class));
        });

        service = new ConversationService(
            conversationRepository,
            messageRepository,
            agentRunRepository,
            toolCallRepository,
            agentService,
            transactions,
            new ObjectMapper()
        );
    }

    @Test
    void createsConversationOwnedByCurrentUser() {
        when(conversationRepository.save(any())).thenAnswer(invocation -> {
            ChatConversation conversation = invocation.getArgument(0);
            conversation.setCreatedAt(Instant.now());
            conversation.setUpdatedAt(Instant.now());
            return conversation;
        });

        ConversationResponse response = service.create(7L, new CreateConversationRequest("Soporte"));

        ArgumentCaptor<ChatConversation> captor = ArgumentCaptor.forClass(ChatConversation.class);
        verify(conversationRepository).save(captor.capture());
        assertEquals(7L, captor.getValue().getUserId());
        assertEquals("Soporte", response.title());
        assertEquals(ConversationStatus.ACTIVE, response.status());
    }

    @Test
    void persistsUserAndAssistantMessages() {
        ChatConversation conversation = activeConversation();
        when(conversationRepository.findByIdAndUserId(conversation.getId(), 1L))
            .thenReturn(Optional.of(conversation));
        when(conversationRepository.findById(conversation.getId())).thenReturn(Optional.of(conversation));
        when(conversationRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(messageRepository.findByConversationIdAndIdempotencyKey(conversation.getId(), "request-1"))
            .thenReturn(Optional.empty());
        when(messageRepository.findAllByConversationIdOrderByCreatedAtAsc(conversation.getId()))
            .thenReturn(List.of(
                message("history-user", MessageRole.USER, "Consulta anterior"),
                message("history-assistant", MessageRole.ASSISTANT, "Respuesta anterior")
            ));
        when(messageRepository.save(any())).thenAnswer(invocation -> {
            ChatMessage message = invocation.getArgument(0);
            message.setCreatedAt(Instant.now());
            return message;
        });
        when(agentRunRepository.save(any())).thenAnswer(invocation -> {
            AgentRun run = invocation.getArgument(0);
            run.setCreatedAt(Instant.now());
            return run;
        });
        when(agentService.execute(any())).thenReturn(new AgentResponse(
            "El nodo esta en linea.",
            "COMPLETED",
            "openai",
            "test-model",
            List.of(),
            List.of(),
            "trace-1"
        ));

        SendConversationMessageResponse response = service.send(
            1L,
            conversation.getId(),
            new SendConversationMessageRequest("Revisa el nodo", "request-1", "esp32_01")
        );

        assertFalse(response.replayed());
        assertEquals("Revisa el nodo", response.userMessage().content());
        assertEquals("El nodo esta en linea.", response.assistantMessage().content());
        assertEquals(MessageStatus.COMPLETED, response.assistantMessage().status());
        assertNotNull(response.traceId());

        ArgumentCaptor<com.jarvis.aigateway.agent.AgentRequest> requestCaptor =
            ArgumentCaptor.forClass(com.jarvis.aigateway.agent.AgentRequest.class);
        verify(agentService).execute(requestCaptor.capture());
        assertEquals(2, requestCaptor.getValue().history().size());
        assertEquals("Consulta anterior", requestCaptor.getValue().history().get(0).content());
    }

    @Test
    void replaysExistingIdempotentResultWithoutCallingAgentAgain() {
        ChatConversation conversation = activeConversation();
        ChatMessage user = message("user-1", MessageRole.USER, "Hola");
        ChatMessage assistant = message("assistant-1", MessageRole.ASSISTANT, "Respuesta");
        AgentRun run = AgentRun.builder()
            .id("run-1")
            .conversationId(conversation.getId())
            .userMessageId(user.getId())
            .assistantMessageId(assistant.getId())
            .traceId("trace-1")
            .status(AgentRunStatus.COMPLETED)
            .build();

        when(conversationRepository.findByIdAndUserId(conversation.getId(), 1L))
            .thenReturn(Optional.of(conversation));
        when(messageRepository.findByConversationIdAndIdempotencyKey(conversation.getId(), "same-request"))
            .thenReturn(Optional.of(user));
        when(agentRunRepository.findByUserMessageId(user.getId())).thenReturn(Optional.of(run));
        when(messageRepository.findById(assistant.getId())).thenReturn(Optional.of(assistant));

        SendConversationMessageResponse response = service.send(
            1L,
            conversation.getId(),
            new SendConversationMessageRequest("Hola", "same-request", null)
        );

        assertEquals(true, response.replayed());
        assertEquals("Respuesta", response.assistantMessage().content());
    }

    @Test
    void rejectsConversationNotOwnedByUser() {
        when(conversationRepository.findByIdAndUserId("private-chat", 9L)).thenReturn(Optional.empty());

        assertThrows(
            IllegalArgumentException.class,
            () -> service.get(9L, "private-chat")
        );
    }

    private ChatConversation activeConversation() {
        return ChatConversation.builder()
            .id("conversation-1")
            .userId(1L)
            .title("Nueva conversacion")
            .status(ConversationStatus.ACTIVE)
            .createdAt(Instant.now())
            .updatedAt(Instant.now())
            .build();
    }

    private ChatMessage message(String id, MessageRole role, String content) {
        return ChatMessage.builder()
            .id(id)
            .conversationId("conversation-1")
            .role(role)
            .content(content)
            .status(MessageStatus.COMPLETED)
            .createdAt(Instant.now())
            .build();
    }
}
