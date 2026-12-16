package com.alemni.api.model;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name="reference_articles", uniqueConstraints=@UniqueConstraint(columnNames={"course_id","slug"}))
public class ReferenceArticle {
 @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="course_id",nullable=false) private Course course;
 @Column(nullable=false) private String slug;
 @Column(nullable=false) private String title;
 @Column(nullable=false) private String section;
 @Column(nullable=false,columnDefinition="text") private String summary;
 @Column(nullable=false,columnDefinition="text") private String syntax;
 @Column(nullable=false,columnDefinition="text") private String example;
 @Column(nullable=false) private int position;
 public UUID getId(){return id;} public Course getCourse(){return course;} public void setCourse(Course v){course=v;}
 public String getSlug(){return slug;} public void setSlug(String v){slug=v;}
 public String getTitle(){return title;} public void setTitle(String v){title=v;}
 public String getSection(){return section;} public void setSection(String v){section=v;}
 public String getSummary(){return summary;} public void setSummary(String v){summary=v;}
 public String getSyntax(){return syntax;} public void setSyntax(String v){syntax=v;}
 public String getExample(){return example;} public void setExample(String v){example=v;}
 public int getPosition(){return position;} public void setPosition(int v){position=v;}
}
