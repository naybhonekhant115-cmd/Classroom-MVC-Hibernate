package com.classroom.model;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ToReviewItemModel {

    private String id;
    private String itemType; // ASSIGNMENT, QUIZ, QUESTION
    private String title;
    private String classroomId;
    private String classroomName;
    private String revealType; // For QUIZ
    private boolean answerRevealed;
    private Integer maxScore;
    private LocalDateTime dueDate;
    private String dueDateIso;
    private LocalDateTime createdAt;
    private long turnedInCount;
    private long gradedCount;
    private long pendingCount;
    private long assignedCount;
    private String status; // TO_REVIEW, REVIEWED
    private String linkUrl;

}
