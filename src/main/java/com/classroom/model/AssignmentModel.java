package com.classroom.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AssignmentModel {

	private String id;
	private String createdBy;
	private String classroomId;
	private String classroomName;
	private String title;
	private String description;
	private LocalDateTime dueDate;
	private String dueDateIso;
	private Integer maxScore;
	private Boolean archived;
	private boolean allowLateSubmission = true;
	private boolean duePassed;
	private boolean specificStudentsOnly;
	private List<String> assignedStudentIds = new ArrayList<>();
	private List<AssignmentMaterialModel> materials = new ArrayList<>();
	private List<CommentModel> comments = new ArrayList<>();
	private String createdById;
	private String createdByName;
	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;
}
