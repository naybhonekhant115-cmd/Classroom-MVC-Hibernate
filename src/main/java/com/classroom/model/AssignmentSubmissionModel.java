package com.classroom.model;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AssignmentSubmissionModel {
	
	private String id;
	private String assignmentId;
	private String assignmentTitle;
	private String classroomId;
	private String classroomName;
	private Integer maxScore;
	private String studentId;
	private String studentName;
	private String studentProfilePhoto;
	private String submissionText;
	private String fileName;
	private String fileUrl;
	private SubmissionStatus status;
	private Integer score;
	private String feedback;
	private String gradedById;
	private String gradedByName;
	private LocalDateTime gradedAt;
	private LocalDateTime submittedAt;

}
