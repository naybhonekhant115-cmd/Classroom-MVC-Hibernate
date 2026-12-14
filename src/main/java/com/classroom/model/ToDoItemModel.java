package com.classroom.model;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ToDoItemModel {

    private String id;
    private String itemType; // ASSIGNMENT, QUIZ, QUESTION
    private String title;
    private String classroomId;
    private String classroomName;
    private String teacherName;
    private Integer maxScore;
    private LocalDateTime dueDate;
    private String dueDateIso;
    private LocalDateTime createdAt;
    private LocalDateTime submittedAt;
    private String status; // ASSIGNED, MISSING, DONE
    private boolean graded;
    private Integer score;
    private boolean resultsVisible;
    private String linkUrl;

}
