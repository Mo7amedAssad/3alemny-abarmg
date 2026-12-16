package com.alemni.api.model;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.util.List;
import java.util.UUID;
@Entity @Table(name="quiz_questions", uniqueConstraints=@UniqueConstraint(columnNames={"course_id","position"}))
public class QuizQuestion {
 @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="course_id",nullable=false) private Course course;
 @Column(nullable=false) private int position;
 @Column(nullable=false,columnDefinition="text") private String prompt;
 @JdbcTypeCode(SqlTypes.JSON) @Column(nullable=false,columnDefinition="jsonb") private List<String> options;
 @Column(name="answer_index",nullable=false) private int answerIndex;
 public UUID getId(){return id;} public Course getCourse(){return course;} public void setCourse(Course v){course=v;}
 public int getPosition(){return position;} public void setPosition(int v){position=v;}
 public String getPrompt(){return prompt;} public void setPrompt(String v){prompt=v;}
 public List<String> getOptions(){return options;} public void setOptions(List<String> v){options=v;}
 public int getAnswerIndex(){return answerIndex;} public void setAnswerIndex(int v){answerIndex=v;}
}
