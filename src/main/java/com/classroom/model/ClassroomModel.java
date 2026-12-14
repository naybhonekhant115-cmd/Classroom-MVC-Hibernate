package com.classroom.model;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ClassroomModel {
	
	private String id;
	private String className;
	private String description;
	private String category;
	private String level;
	private String visibility;
	private String pricingType;
	private Long tuitionFee;
	private String currency;
	private String coverPhoto;
	private Boolean requirementEnabled;
	private String requirementDescription;
	private Boolean enrollLimitEnabled;
	private Integer maxStudents;
	private Boolean enrollDurationEnabled;
	private LocalDateTime enrollDeadline;
	private String enrollDeadlineIso;
	private boolean enrollmentFull;
	private boolean enrollmentClosed;
	private long spotsLeft;
	private String classCode;
	private String inviteHash;
	private String ownerId;
	private String ownerName;
	private String ownerProfilePhoto;
	private String ownerBio;
	private long studentCount;
	private double averageRating;
	private long ratingCount;
	private ClassroomRole role;
	private Boolean archived;
	private Boolean banned;
	private String banReason;
	private String banMessage;
	private Boolean ownerBanned;
	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;

}
