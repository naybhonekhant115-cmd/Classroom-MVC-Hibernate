package com.classroom.model;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ClassworkResponseModel {

    private String id;
    private String itemId;
    private String itemTitle;
    private String itemType;
    private String classroomId;
    private String classroomName;
    private Integer maxScore;
    private String studentId;
    private String studentName;
    private String studentProfilePhoto;
    private Integer selectedOptionIndex;
    private String selectedOptionText;
    private String answerText;
    private boolean correct;
    private Integer score;
    private String feedback;
    private boolean graded;
    private String gradedByName;
    private LocalDateTime submittedAt;
    private LocalDateTime gradedAt;

}
