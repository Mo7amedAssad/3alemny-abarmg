package com.alemni.api.service;

import com.alemni.api.dto.ApiDtos.*;
import com.alemni.api.model.*;
import com.alemni.api.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class AcademyService {
 private final CourseRepository courses;
 private final LearnerRepository learners;
 private final EnrollmentRepository enrollments;
 private final QuizAttemptRepository attempts;
 public AcademyService(CourseRepository courses,LearnerRepository learners,EnrollmentRepository enrollments,QuizAttemptRepository attempts){
  this.courses=courses;this.learners=learners;this.enrollments=enrollments;this.attempts=attempts;
 }
 public List<CourseCard> catalog(){
  return courses.findAll(org.springframework.data.domain.Sort.by("name")).stream().map(c->new CourseCard(c.getSlug(),c.getName(),c.getIcon(),c.getCategory(),c.getLevel(),c.getDescription(),c.getHours(),c.getInstructor(),topics(c),c.getRating(),c.getLessons().size(),c.getQuestions().size(),enrollments.countByCourseId(c.getId()))).toList();
 }
 public CourseDetails course(String slug){
  Course c=courses.findBySlug(slug).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"الكورس غير موجود"));
  return new CourseDetails(c.getSlug(),c.getName(),c.getIcon(),c.getCategory(),c.getLevel(),c.getDescription(),c.getHours(),c.getInstructor(),topics(c),c.getRating(),c.getLessons().stream().map(l->new LessonView(l.getPosition(),l.getTitle(),l.getBody(),l.getCode())).toList(),c.getQuestions().stream().map(q->new QuestionView(q.getPosition(),q.getPrompt(),q.getOptions())).toList());
 }
 @Transactional
 public EnrollmentResult enroll(EnrollmentRequest request){
  Course course=courses.findBySlug(request.courseSlug()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"الكورس غير موجود"));
  String email=request.email().trim().toLowerCase();
  Learner learner=learners.findByEmailIgnoreCase(email).orElseGet(()->{Learner l=new Learner();l.setEmail(email);return l;});
  learner.setName(request.name().trim());
  learner=learners.save(learner);
  if(!enrollments.existsByLearnerIdAndCourseId(learner.getId(),course.getId())){
   Enrollment enrollment=new Enrollment();enrollment.setLearner(learner);enrollment.setCourse(course);enrollments.save(enrollment);
  }
  Enrollment enrollment=enrollments.findByLearnerIdOrderByEnrolledAtDesc(learner.getId()).stream().filter(e->e.getCourse().getId().equals(course.getId())).findFirst().orElseThrow();
  return new EnrollmentResult(enrollment.getId(),enrollment.getEnrolledAt(),learner.getName(),course.getName());
 }
 @Transactional
 public AttemptResult submit(AttemptRequest request){
  Learner learner=learners.findByEmailIgnoreCase(request.email().trim()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"سجّل في الكورس أولًا لحفظ نتيجتك."));
  Course course=courses.findBySlug(request.courseSlug()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"الكورس غير موجود"));
  if(!enrollments.existsByLearnerIdAndCourseId(learner.getId(),course.getId())) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"سجّل في الكورس أولًا لحفظ نتيجتك.");
  List<QuizQuestion> questions=course.getQuestions();
  if(request.answers()==null || request.answers().size()!=questions.size()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"عدد الإجابات لا يطابق الاختبار.");
  for(int i=0;i<request.answers().size();i++) if(request.answers().get(i)==null || request.answers().get(i)<0 || request.answers().get(i)>=questions.get(i).getOptions().size()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"إحدى الإجابات غير صالحة.");
  int score=0;for(int i=0;i<questions.size();i++) if(request.answers().get(i)==questions.get(i).getAnswerIndex()) score++;
  QuizAttempt attempt=new QuizAttempt();attempt.setLearner(learner);attempt.setCourse(course);attempt.setScore(score);attempt.setTotal(questions.size());attempt.setAnswers(request.answers());attempt=attempts.save(attempt);
  return new AttemptResult(attempt.getId(),attempt.getScore(),attempt.getTotal(),attempt.getAttemptedAt());
 }
 public LearnerProfile learner(String email){
  Learner learner=learners.findByEmailIgnoreCase(email.trim()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"الطالب غير موجود"));
  List<EnrollmentView> courses=enrollments.findByLearnerIdOrderByEnrolledAtDesc(learner.getId()).stream().map(e->new EnrollmentView(e.getCourse().getSlug(),e.getCourse().getName(),e.getCourse().getIcon(),e.getEnrolledAt(),e.getCompletedAt())).toList();
  List<AttemptView> history=attempts.findTop20ByLearnerIdOrderByAttemptedAtDesc(learner.getId()).stream().map(a->new AttemptView(a.getCourse().getName(),a.getScore(),a.getTotal(),a.getAttemptedAt())).toList();
  return new LearnerProfile(learner.getName(),learner.getEmail(),learner.getCreatedAt(),courses,history);
 }
 private List<String> topics(Course course){return course.getTopics()==null||course.getTopics().isBlank()?List.of():List.of(course.getTopics().split("\\|"));}
}
