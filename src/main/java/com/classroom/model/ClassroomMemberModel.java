package com.classroom.model;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ClassroomMemberModel {
	
	private String id;
	private String classroomId;
	private String userId;
	private String userName;
	private String email;
	private String profilePhoto;
	private ClassroomRole role;
	private LocalDateTime joinedAt;
	private String classroomName;
	private String classroomCategory;
	private String classroomLevel;
	private String ownerName;
	private Boolean completed;
	private LocalDateTime completedAt;
	private String certificateCode;
	private String badgeTitle;
	private Long earnedMark;
	private Long totalMark;
	private Boolean certificatePublic;
	private Integer rating;
	private String reviewFeedback;
	private LocalDateTime reviewedAt;
	private long submittedAssignmentsCount;
	private long totalAssignmentsCount;
	private boolean eligibleForCompletion;

}
