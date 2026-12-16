package com.alemni.api.dto;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
public final class ApiDtos {
 private ApiDtos() {}
 public record CourseCard(String slug,String name,String icon,String category,String level,String desc,int hours,String instructor,List<String> topics,double rating,int lessons,int questions,long students) {}
 public record LessonView(int position,String title,String body,String code) {}
 public record QuestionView(int position,String prompt,List<String> options) {}
 public record CourseDetails(String slug,String name,String icon,String category,String level,String desc,int hours,String instructor,List<String> topics,double rating,List<LessonView> lessons,List<QuestionView> questions) {}
 public record EnrollmentRequest(String name,String email,String courseSlug) {}
 public record EnrollmentResult(UUID id,Instant enrolledAt,String learner,String course) {}
 public record AttemptRequest(String email,String courseSlug,List<Integer> answers) {}
 public record AttemptResult(UUID id,int score,int total,Instant attemptedAt) {}
 public record EnrollmentView(String slug,String name,String icon,Instant enrolledAt,Instant completedAt) {}
 public record AttemptView(String course,int score,int total,Instant attemptedAt) {}
 public record LearnerProfile(String name,String email,Instant createdAt,List<EnrollmentView> enrollments,List<AttemptView> attempts) {}
 public record ReferenceCard(String slug,String title,String section,String summary,String courseSlug,String language,String languageName,int position) {}
 public record ReferenceView(String slug,String title,String section,String summary,String syntax,String example,String courseSlug,String language,String languageName,int position) {}
 public record PracticeView(String slug,String title,String instructions,String starterCode,String hint,String difficulty,String courseSlug,String language,String languageName,int position) {}
 public record ChatRequest(String message,UUID conversationId) {}
 public record ChatSource(String title,String course,String path) {}
 public record ChatResponse(UUID conversationId,String answer,List<ChatSource> sources) {}
 public record ChatTurn(String role,String content) {}
}
