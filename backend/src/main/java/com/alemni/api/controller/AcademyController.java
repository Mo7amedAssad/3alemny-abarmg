package com.alemni.api.controller;

import com.alemni.api.dto.ApiDtos.*;
import com.alemni.api.service.AcademyService;
import com.alemni.api.service.LearningService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@Validated
@RequestMapping("/api")
public class AcademyController {
 private final AcademyService academy;
 private final LearningService learning;
 public AcademyController(AcademyService academy,LearningService learning){this.academy=academy;this.learning=learning;}
 @GetMapping("/health") public Map<String,String> health(){return Map.of("status","ok","database","connected");}
 @GetMapping("/courses") public List<CourseCard> courses(){return academy.catalog();}
 @GetMapping("/courses/{slug}") public CourseDetails course(@PathVariable String slug){return academy.course(slug);}
 public record EnrollmentInput(@NotBlank @Size(min=2,max=100) String name,@NotBlank @Email @Size(max=254) String email,@NotBlank String courseSlug) {}
 @PostMapping("/enrollments") @ResponseStatus(HttpStatus.CREATED)
 public EnrollmentResult enroll(@Valid @RequestBody EnrollmentInput input){return academy.enroll(new EnrollmentRequest(input.name(),input.email(),input.courseSlug()));}
 public record AttemptInput(@NotBlank @Email String email,@NotBlank String courseSlug,@NotNull @Size(min=1,max=100) List<Integer> answers) {}
 @PostMapping("/attempts") @ResponseStatus(HttpStatus.CREATED)
 public AttemptResult attempt(@Valid @RequestBody AttemptInput input){return academy.submit(new AttemptRequest(input.email(),input.courseSlug(),input.answers()));}
 @GetMapping("/learners/{email}") public LearnerProfile learner(@PathVariable @Email String email){return academy.learner(email);}
 @GetMapping("/reference") public List<ReferenceCard> references(@RequestParam(required=false) String language,@RequestParam(required=false) String q){return learning.references(language,q);}
 @GetMapping("/reference/{slug}") public ReferenceView reference(@PathVariable String slug){return learning.reference(slug);}
 @GetMapping("/practice") public List<PracticeView> practices(@RequestParam(required=false) String courseSlug){return learning.practices(courseSlug);}
 public record ChatInput(@NotBlank @Size(max=1200) String message,UUID conversationId) {}
 @PostMapping("/chat") public ChatResponse chat(@Valid @RequestBody ChatInput input){return learning.ask(new ChatRequest(input.message(),input.conversationId()));}
 @GetMapping("/chat/{conversationId}") public List<ChatTurn> chatHistory(@PathVariable UUID conversationId){return learning.history(conversationId);}
}
