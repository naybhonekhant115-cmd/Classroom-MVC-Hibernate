package com.classroom.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
public class PostModel {
	
	private String id;
	private String authorId;
	private String authorName;
	private String authorProfilePhoto;
	private String classroomId;
	private String classroomName;
	private String taggedClassroomId;
	private String taggedClassroomName;
	private String taggedClassroomRole;
	private String customTag;
	private String title;
	private String content;
	private PostStatus status;
	private PostVisibility visibility;
	private LocalDateTime scheduledAt;
	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;
	private long upvoteCount;
	private long downvoteCount;
	private long netScore;
	private int currentUserVote; // +1, -1, or 0
	private long reportCount;
	private boolean reportedByCurrentUser;
	private boolean highReportWarning; // true when reportCount >= 10
	private double hotScore;
	private List<PostMaterialModel> materials = new ArrayList<>();
	private List<CommentModel> comments = new ArrayList<>();
	private List<PostReportModel> reports = new ArrayList<>();

}
