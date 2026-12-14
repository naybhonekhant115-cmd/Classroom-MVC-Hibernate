package com.classroom.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ClassroomMaterialModel {
	
	private String id;
	private String classroomId;
	private String classroomName;
	private String title;
	private String description;
	private String fileName;
	private String fileUrl;
	private String fileType;
	private boolean specificStudentsOnly;
	private List<String> assignedStudentIds = new ArrayList<>();
	private LocalDateTime uploadedAt;
	private List<CommentModel> comments = new ArrayList<>();

}
