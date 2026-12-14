package com.classroom.model;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StreamFeedItemModel {

    private String itemType; // POST, MATERIAL, ASSIGNMENT, QUIZ, QUESTION
    private LocalDateTime sortTime;
    private PostModel post;
    private ClassroomMaterialModel material;
    private AssignmentModel assignment;
    private ClassworkItemModel classwork;

}
