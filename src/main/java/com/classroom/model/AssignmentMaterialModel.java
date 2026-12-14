package com.classroom.model;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AssignmentMaterialModel {
	
	private String id;
	private String fileName;
	private String fileUrl;
	private String fileType;
	private LocalDateTime uploadedAt;

}
