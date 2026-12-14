package com.classroom.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ClassworkItemModel {

    private String id;
    private String classroomId;
    private String classroomName;
    private String createdById;
    private String createdByName;
    private String itemType; // QUIZ or QUESTION
    private String title;
    private String description;
    private List<String> options = new ArrayList<>();
    private Integer correctOptionIndex;
    private Integer maxScore;
    private String revealType; // IMMEDIATE, MANUAL, AFTER_DUE
    private boolean answerRevealed;
    private boolean resultsVisibleToStudent;
    private boolean duePassed;
    private LocalDateTime dueDate;
    private String dueDateIso;
    private boolean specificStudentsOnly;
    private List<String> assignedStudentIds = new ArrayList<>();
    private String fileName;
    private String fileUrl;
    private String fileType;
    private long responseCount;
    private LocalDateTime createdAt;

}
