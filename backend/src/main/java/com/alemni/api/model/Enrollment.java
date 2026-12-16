package com.alemni.api.model;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
@Entity @Table(name="enrollments",uniqueConstraints=@UniqueConstraint(columnNames={"learner_id","course_id"}))
public class Enrollment {
 @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="learner_id",nullable=false) private Learner learner;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="course_id",nullable=false) private Course course;
 @Column(name="enrolled_at",nullable=false) private Instant enrolledAt=Instant.now();
 @Column(name="completed_at") private Instant completedAt;
 public UUID getId(){return id;} public Learner getLearner(){return learner;} public void setLearner(Learner v){learner=v;}
 public Course getCourse(){return course;} public void setCourse(Course v){course=v;}
 public Instant getEnrolledAt(){return enrolledAt;} public Instant getCompletedAt(){return completedAt;}
}
