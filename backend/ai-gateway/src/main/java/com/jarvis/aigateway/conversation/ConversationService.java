package com.jarvis.aigateway.conversation;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jarvis.aigateway.agent.AgentConversationMessage;
import com.jarvis.aigateway.agent.AgentRequest;
import com.jarvis.aigateway.agent.AgentResponse;
import com.jarvis.aigateway.agent.AgentService;
import com.jarvis.aigateway.dto.ToolExecutionResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ConversationService {
    private static final String DEFAULT_TITLE = "Nueva conversacion";
    private static final int MAX_HISTORY_MESSAGES = 20;

    private final ChatConversationRepository conversationRepository;
    private final ChatMessageRepository messageRepository;
    private final AgentRunRepository agentRunRepository;
    private final AgentToolCallRepository toolCallRepository;
    private final AgentService agentService;
    private final TransactionTemplate transactionTemplate;
    private final ObjectMapper objectMapper;

    public ConversationResponse create(Long userId, CreateConversationRequest request) {
        return transactionTemplate.execute(status -> {
            ChatConversation conversation = ChatConversation.builder()
                .id(UUID.randomUUID().toString())
                .userId(userId)
                .title(normalizeTitle(request == null ? null : request.title()))
                .status(ConversationStatus.ACTIVE)
                .build();
            return ConversationResponse.summary(conversationRepository.save(conversation));
        });
    }

    public List<ConversationResponse> list(Long userId) {
        return conversationRepository.findAllByUserIdAndArchivedAtIsNullOrderByUpdatedAtDesc(userId)
            .stream()
            .map(ConversationResponse::summary)
            .toList();
    }

    public ConversationResponse get(Long userId, String conversationId) {
        ChatConversation conversation = requireOwned(userId, conversationId);
        return ConversationResponse.from(
            conversation,
            messageRepository.findAllByConversationIdOrderByCreatedAtAsc(conversationId)
        );
    }

    public List<ConversationMessageResponse> messages(Long userId, String conversationId) {
        requireOwned(userId, conversationId);
        return messageRepository.findAllByConversationIdOrderByCreatedAtAsc(conversationId)
            .stream()
            .map(ConversationMessageResponse::from)
            .toList();
    }

    public ConversationResponse update(Long userId, String conversationId, UpdateConversationRequest request) {
        return transactionTemplate.execute(status -> {
            ChatConversation conversation = requireOwned(userId, conversationId);
            conversation.setTitle(normalizeTitle(request.title()));
            return ConversationResponse.summary(conversationRepository.save(conversation));
        });
    }

    public void archive(Long userId, String conversationId) {
        transactionTemplate.executeWithoutResult(status -> {
            ChatConversation conversation = requireOwned(userId, conversationId);
            conversation.setStatus(ConversationStatus.ARCHIVED);
            conversation.setArchivedAt(Instant.now());
            conversationRepository.save(conversation);
        });
    }

    public SendConversationMessageResponse send(
        Long userId,
        String conversationId,
        SendConversationMessageRequest request
    ) {
        PreparedMessage prepared = transactionTemplate.execute(status -> prepareMessage(userId, conversationId, request));
        if (prepared == null) {
            throw new IllegalStateException("Could not prepare conversation message");
        }
        if (prepared.replayed()) {
            return new SendConversationMessageResponse(
                ConversationMessageResponse.from(prepared.userMessage()),
                prepared.assistantMessage() == null ? null : ConversationMessageResponse.from(prepared.assistantMessage()),
                prepared.run().getTraceId(),
                true
            );
        }

        Instant startedAt = Instant.now();
        try {
            AgentResponse response = agentService.execute(new AgentRequest(
                conversationId,
                userId,
                request.content().trim(),
                request.deviceId(),
                List.of("get_system_status", "get_last_events", "read_temperature", "read_distance"),
                conversationHistory(conversationId, prepared.userMessage().getId()),
                prepared.run().getTraceId()
            ));

            long latencyMs = Duration.between(startedAt, Instant.now()).toMillis();
            return transactionTemplate.execute(status -> persistSuccess(prepared, response, latencyMs));
        } catch (RuntimeException ex) {
            long latencyMs = Duration.between(startedAt, Instant.now()).toMillis();
            return transactionTemplate.execute(status -> persistFailure(prepared, ex, latencyMs));
        }
    }

    private PreparedMessage prepareMessage(
        Long userId,
        String conversationId,
        SendConversationMessageRequest request
    ) {
        ChatConversation conversation = requireOwned(userId, conversationId);
        if (conversation.getStatus() != ConversationStatus.ACTIVE) {
            throw new IllegalStateException("Conversation is archived");
        }

        var existing = messageRepository.findByConversationIdAndIdempotencyKey(
            conversationId,
            request.idempotencyKey()
        );
        if (existing.isPresent()) {
            AgentRun run = agentRunRepository.findByUserMessageId(existing.get().getId())
                .orElseThrow(() -> new IllegalStateException("Idempotent message has no agent run"));
            ChatMessage assistant = run.getAssistantMessageId() == null
                ? null
                : messageRepository.findById(run.getAssistantMessageId()).orElse(null);
            return new PreparedMessage(existing.get(), assistant, run, true);
        }

        ChatMessage userMessage = messageRepository.save(ChatMessage.builder()
            .id(UUID.randomUUID().toString())
            .conversationId(conversationId)
            .role(MessageRole.USER)
            .content(request.content().trim())
            .status(MessageStatus.PERSISTED)
            .idempotencyKey(request.idempotencyKey())
            .build());

        AgentRun run = agentRunRepository.save(AgentRun.builder()
            .id(UUID.randomUUID().toString())
            .conversationId(conversationId)
            .userMessageId(userMessage.getId())
            .status(AgentRunStatus.RUNNING)
            .traceId(UUID.randomUUID().toString())
            .build());

        if (DEFAULT_TITLE.equals(conversation.getTitle())) {
            conversation.setTitle(titleFromMessage(request.content()));
        }
        conversation.setUpdatedAt(Instant.now());
        conversationRepository.save(conversation);

        return new PreparedMessage(userMessage, null, run, false);
    }

    private SendConversationMessageResponse persistSuccess(
        PreparedMessage prepared,
        AgentResponse response,
        long latencyMs
    ) {
        ChatMessage assistant = messageRepository.save(ChatMessage.builder()
            .id(UUID.randomUUID().toString())
            .conversationId(prepared.userMessage().getConversationId())
            .role(MessageRole.ASSISTANT)
            .content(response.answer() == null ? "El agente no devolvio contenido." : response.answer())
            .status(MessageStatus.COMPLETED)
            .provider(response.provider())
            .model(response.model())
            .latencyMs(latencyMs)
            .build());

        AgentRun run = prepared.run();
        run.setAssistantMessageId(assistant.getId());
        run.setProvider(response.provider());
        run.setModel(response.model());
        run.setStatus(AgentRunStatus.COMPLETED);
        run.setDurationMs(latencyMs);
        run.setCompletedAt(Instant.now());
        agentRunRepository.save(run);

        persistToolCalls(run.getId(), response.toolExecutions());
        touchConversation(prepared.userMessage().getConversationId());

        return new SendConversationMessageResponse(
            ConversationMessageResponse.from(prepared.userMessage()),
            ConversationMessageResponse.from(assistant),
            run.getTraceId(),
            false
        );
    }

    private SendConversationMessageResponse persistFailure(
        PreparedMessage prepared,
        RuntimeException error,
        long latencyMs
    ) {
        ChatMessage assistant = messageRepository.save(ChatMessage.builder()
            .id(UUID.randomUUID().toString())
            .conversationId(prepared.userMessage().getConversationId())
            .role(MessageRole.ASSISTANT)
            .content("No pude completar la respuesta. Tu mensaje quedo guardado y puedes reintentarlo.")
            .status(MessageStatus.ERROR)
            .latencyMs(latencyMs)
            .errorCode("AGENT_EXECUTION_FAILED")
            .build());

        AgentRun run = prepared.run();
        run.setAssistantMessageId(assistant.getId());
        run.setStatus(AgentRunStatus.FAILED);
        run.setDurationMs(latencyMs);
        run.setErrorCode("AGENT_EXECUTION_FAILED");
        run.setCompletedAt(Instant.now());
        agentRunRepository.save(run);
        touchConversation(prepared.userMessage().getConversationId());

        return new SendConversationMessageResponse(
            ConversationMessageResponse.from(prepared.userMessage()),
            ConversationMessageResponse.from(assistant),
            run.getTraceId(),
            false
        );
    }

    private void persistToolCalls(String runId, List<ToolExecutionResult> actions) {
        if (actions == null) {
            return;
        }
        for (ToolExecutionResult action : actions) {
            toolCallRepository.save(AgentToolCall.builder()
                .id(UUID.randomUUID().toString())
                .agentRunId(runId)
                .toolName(action.getTool() == null ? "unknown" : action.getTool())
                .responsePayload(toJson(action))
                .status(action.getStatus() == null ? "UNKNOWN" : action.getStatus())
                .build());
        }
    }

    private void touchConversation(String conversationId) {
        conversationRepository.findById(conversationId).ifPresent(conversation -> {
            conversation.setUpdatedAt(Instant.now());
            conversationRepository.save(conversation);
        });
    }

    private ChatConversation requireOwned(Long userId, String conversationId) {
        return conversationRepository.findByIdAndUserId(conversationId, userId)
            .orElseThrow(() -> new IllegalArgumentException("Conversation not found"));
    }

    private String normalizeTitle(String title) {
        return title == null || title.isBlank() ? DEFAULT_TITLE : title.trim();
    }

    private String titleFromMessage(String content) {
        String normalized = content.trim().replaceAll("\\s+", " ");
        return normalized.length() <= 60 ? normalized : normalized.substring(0, 57) + "...";
    }

    private List<AgentConversationMessage> conversationHistory(
        String conversationId,
        String currentUserMessageId
    ) {
        List<ChatMessage> previousMessages = messageRepository
            .findAllByConversationIdOrderByCreatedAtAsc(conversationId)
            .stream()
            .filter(message -> !message.getId().equals(currentUserMessageId))
            .filter(message -> message.getStatus() != MessageStatus.ERROR)
            .toList();

        int fromIndex = Math.max(0, previousMessages.size() - MAX_HISTORY_MESSAGES);
        return previousMessages.subList(fromIndex, previousMessages.size())
            .stream()
            .map(message -> new AgentConversationMessage(
                message.getRole().name().toLowerCase(),
                message.getContent()
            ))
            .toList();
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException ex) {
            return "{\"serializationError\":true}";
        }
    }

    private record PreparedMessage(
        ChatMessage userMessage,
        ChatMessage assistantMessage,
        AgentRun run,
        boolean replayed
    ) {
    }
}
