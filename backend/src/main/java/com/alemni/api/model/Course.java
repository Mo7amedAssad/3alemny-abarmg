package com.alemni.api.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "courses")
public class Course {
    @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
    @Column(nullable = false, unique = true) private String slug;
    @Column(nullable = false) private String name;
    @Column(nullable = false) private String icon;
    @Column(nullable = false) private String category;
    @Column(nullable = false) private String level;
    @Column(nullable = false, columnDefinition = "text") private String description;
    private int hours;
    @Column(nullable = false) private String instructor;
    @Column(nullable = false) private double rating;
    @Column(columnDefinition = "text") private String topics;
    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("position ASC") private List<Lesson> lessons = new ArrayList<>();
    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("position ASC") private List<QuizQuestion> questions = new ArrayList<>();

    public void addLesson(Lesson lesson) { lessons.add(lesson); lesson.setCourse(this); }
    public void addQuestion(QuizQuestion question) { questions.add(question); question.setCourse(this); }
    public UUID getId() { return id; }
    public String getSlug() { return slug; } public void setSlug(String value) { slug=value; }
    public String getName() { return name; } public void setName(String value) { name=value; }
    public String getIcon() { return icon; } public void setIcon(String value) { icon=value; }
    public String getCategory() { return category; } public void setCategory(String value) { category=value; }
    public String getLevel() { return level; } public void setLevel(String value) { level=value; }
    public String getDescription() { return description; } public void setDescription(String value) { description=value; }
    public int getHours() { return hours; } public void setHours(int value) { hours=value; }
    public String getInstructor() { return instructor; } public void setInstructor(String value) { instructor=value; }
    public double getRating() { return rating; } public void setRating(double value) { rating=value; }
    public String getTopics() { return topics; } public void setTopics(String value) { topics=value; }
    public List<Lesson> getLessons() { return lessons; }
    public List<QuizQuestion> getQuestions() { return questions; }
}
