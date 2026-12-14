package com.classroom.model;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CommentModel {
	
	private String id;
	private String authorId;
	private String authorName;
	private String authorProfilePhoto;
	private String content;
	private CommentTargetType targetType;
	private String targetId;
	private LocalDateTime createdAt;
}
