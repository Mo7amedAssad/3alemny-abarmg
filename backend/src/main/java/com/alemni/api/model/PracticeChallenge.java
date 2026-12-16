package com.alemni.api.model;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name="practice_challenges", uniqueConstraints=@UniqueConstraint(columnNames={"course_id","slug"}))
public class PracticeChallenge {
 @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="course_id",nullable=false) private Course course;
 @Column(nullable=false) private String slug;
 @Column(nullable=false) private String title;
 @Column(nullable=false,columnDefinition="text") private String instructions;
 @Column(nullable=false,columnDefinition="text") private String starterCode;
 @Column(nullable=false,columnDefinition="text") private String hint;
 @Column(nullable=false) private String difficulty;
 @Column(nullable=false) private int position;
 public UUID getId(){return id;} public Course getCourse(){return course;} public void setCourse(Course v){course=v;}
 public String getSlug(){return slug;} public void setSlug(String v){slug=v;}
 public String getTitle(){return title;} public void setTitle(String v){title=v;}
 public String getInstructions(){return instructions;} public void setInstructions(String v){instructions=v;}
 public String getStarterCode(){return starterCode;} public void setStarterCode(String v){starterCode=v;}
 public String getHint(){return hint;} public void setHint(String v){hint=v;}
 public String getDifficulty(){return difficulty;} public void setDifficulty(String v){difficulty=v;}
 public int getPosition(){return position;} public void setPosition(int v){position=v;}
}
