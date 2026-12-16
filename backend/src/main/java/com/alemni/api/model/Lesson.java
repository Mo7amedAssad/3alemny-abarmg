package com.alemni.api.model;
import jakarta.persistence.*;
import java.util.UUID;
@Entity @Table(name="lessons", uniqueConstraints=@UniqueConstraint(columnNames={"course_id","position"}))
public class Lesson {
 @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="course_id",nullable=false) private Course course;
 @Column(nullable=false) private int position;
 @Column(nullable=false) private String title;
 @Column(nullable=false,columnDefinition="text") private String body;
 @Column(nullable=false,columnDefinition="text") private String code;
 public UUID getId(){return id;} public Course getCourse(){return course;} public void setCourse(Course v){course=v;}
 public int getPosition(){return position;} public void setPosition(int v){position=v;}
 public String getTitle(){return title;} public void setTitle(String v){title=v;}
 public String getBody(){return body;} public void setBody(String v){body=v;}
 public String getCode(){return code;} public void setCode(String v){code=v;}
}
