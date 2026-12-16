package com.alemni.api.config;

import com.alemni.api.model.*;
import com.alemni.api.repository.CourseRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.transaction.annotation.Transactional;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Configuration
public class CatalogSeeder {
 @Bean @Order(1) ApplicationRunner seedCatalog(CourseRepository courses){
  ObjectMapper mapper=new ObjectMapper();
  return args->{if(courses.count()>0)return;try(InputStream input=new ClassPathResource("catalog.json").getInputStream()){
   JsonNode catalog=mapper.readTree(input);
   for(JsonNode item:catalog){
    Course course=new Course();course.setSlug(item.path("slug").asText());course.setName(item.path("name").asText());course.setIcon(item.path("icon").asText());course.setCategory(item.path("category").asText());course.setLevel(item.path("level").asText());course.setDescription(item.path("desc").asText());course.setHours(item.path("hours").asInt());course.setInstructor(item.path("instructor").asText());course.setRating(item.path("rating").asDouble());
    List<String> topics=new ArrayList<>();item.path("topics").forEach(topic->topics.add(topic.asText()));course.setTopics(String.join("|",topics));
    int position=1;for(JsonNode data:item.path("lessons")){Lesson lesson=new Lesson();lesson.setPosition(position++);lesson.setTitle(data.path("title").asText());lesson.setBody(data.path("body").asText());lesson.setCode(data.path("code").asText());course.addLesson(lesson);}
    position=1;for(JsonNode data:item.path("quiz")){QuizQuestion question=new QuizQuestion();question.setPosition(position++);question.setPrompt(data.path("q").asText());List<String> options=new ArrayList<>();data.path("options").forEach(option->options.add(option.asText()));question.setOptions(options);question.setAnswerIndex(data.path("answer").asInt());course.addQuestion(question);}
    courses.save(course);
   }
  }};
 }
}
