package com.classroom.model;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserModel {

	private String id;
	private String userName;
	private String email;
	private Role role;
	private String profilePhoto;
	private String coverPhoto;
	private String bio;
	private Boolean banned;
	private String banReason;
	private String banMessage;
	private Long creditBalance;
	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;

}