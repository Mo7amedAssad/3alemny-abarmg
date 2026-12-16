package com.alemni.api.repository;
import com.alemni.api.model.AssistantMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;
public interface AssistantMessageRepository extends JpaRepository<AssistantMessage, UUID> {
 List<AssistantMessage> findTop20ByConversationIdOrderByCreatedAtDesc(UUID conversationId);
}
