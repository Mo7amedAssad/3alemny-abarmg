package com.alemni.api.model;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
@Entity @Table(name="quiz_attempts")
public class QuizAttempt {
 @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="learner_id",nullable=false) private Learner learner;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="course_id",nullable=false) private Course course;
 @Column(nullable=false) private int score;
 @Column(nullable=false) private int total;
 @JdbcTypeCode(SqlTypes.JSON) @Column(nullable=false,columnDefinition="jsonb") private List<Integer> answers;
 @Column(name="attempted_at",nullable=false) private Instant attemptedAt=Instant.now();
 public UUID getId(){return id;} public Learner getLearner(){return learner;} public void setLearner(Learner v){learner=v;}
 public Course getCourse(){return course;} public void setCourse(Course v){course=v;}
 public int getScore(){return score;} public void setScore(int v){score=v;}
 public int getTotal(){return total;} public void setTotal(int v){total=v;}
 public List<Integer> getAnswers(){return answers;} public void setAnswers(List<Integer> v){answers=v;}
 public Instant getAttemptedAt(){return attemptedAt;}
}
