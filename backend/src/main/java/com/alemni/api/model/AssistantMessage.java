package com.alemni.api.model;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name="assistant_messages", indexes=@Index(name="assistant_conversation_idx",columnList="conversation_id,created_at"))
public class AssistantMessage {
 @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
 @Column(name="conversation_id",nullable=false) private UUID conversationId;
 @Column(nullable=false,length=12) private String role;
 @Column(nullable=false,columnDefinition="text") private String content;
 @Column(name="created_at",nullable=false) private Instant createdAt=Instant.now();
 public UUID getId(){return id;} public UUID getConversationId(){return conversationId;} public void setConversationId(UUID v){conversationId=v;}
 public String getRole(){return role;} public void setRole(String v){role=v;}
 public String getContent(){return content;} public void setContent(String v){content=v;}
 public Instant getCreatedAt(){return createdAt;}
}
