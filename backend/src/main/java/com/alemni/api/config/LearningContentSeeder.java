package com.alemni.api.config;

import com.alemni.api.model.Course;
import com.alemni.api.model.Lesson;
import com.alemni.api.model.PracticeChallenge;
import com.alemni.api.model.ReferenceArticle;
import com.alemni.api.repository.CourseRepository;
import com.alemni.api.repository.PracticeChallengeRepository;
import com.alemni.api.repository.ReferenceArticleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class LearningContentSeeder {
 private final CourseRepository courses;
 private final ReferenceArticleRepository articles;
 private final PracticeChallengeRepository practices;
 public LearningContentSeeder(CourseRepository courses,ReferenceArticleRepository articles,PracticeChallengeRepository practices){this.courses=courses;this.articles=articles;this.practices=practices;}

 @Transactional
 public void seed(){
  List<Course> catalog=courses.findAll(org.springframework.data.domain.Sort.by("name"));
  if(articles.count()==0){
   for(Course course:catalog){int position=1;
    for(Lesson lesson:course.getLessons()){
     ReferenceArticle article=new ReferenceArticle();article.setCourse(course);article.setSlug(course.getSlug()+"-lesson-"+lesson.getPosition());article.setTitle(lesson.getTitle());article.setSection("شرح الدروس");article.setSummary(lesson.getBody());article.setSyntax("مثال " + course.getName());article.setExample(lesson.getCode());article.setPosition(position++);articles.save(article);
    }
    String[] topics=course.getTopics()==null?new String[0]:course.getTopics().split("\\|");
    for(String topic:topics){ReferenceArticle article=new ReferenceArticle();article.setCourse(course);article.setSlug(course.getSlug()+"-topic-"+position);article.setTitle(topic);article.setSection("مرجع "+course.getName());article.setSummary("مرجع سريع لمفهوم "+topic+" في "+course.getName()+". افتح الدرس المرتبط للتطبيق العملي والأمثلة.");article.setSyntax(topic);article.setExample("");article.setPosition(position++);articles.save(article);}
   }
  }
  if(practices.count()==0){
   for(Course course:catalog){int position=1;
    for(Lesson lesson:course.getLessons()){
     PracticeChallenge challenge=new PracticeChallenge();challenge.setCourse(course);challenge.setSlug(course.getSlug()+"-practice-"+lesson.getPosition());challenge.setTitle("تدريب عملي: "+lesson.getTitle());challenge.setInstructions("طبّق الفكرة بنفسك: "+lesson.getBody()+"\nعدّل المثال وأضف تحسينًا من اختيارك.");challenge.setStarterCode(lesson.getCode());challenge.setHint("راجع درس «"+lesson.getTitle()+"» ثم جرّب تغيير المثال خطوة بخطوة.");challenge.setDifficulty(course.getLevel());challenge.setPosition(position++);practices.save(challenge);
    }
   }
  }
 }
}
