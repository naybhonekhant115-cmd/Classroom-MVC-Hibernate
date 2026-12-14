package com.classroom.model.usermanagement;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChangeProfileModel {
	
	@NotBlank(message = "Name is required")
	private String userName;
	@NotBlank(message = "Email is required")
	@Email(message = "Please enter the valid email")
	private String email;
	private String profilePhoto;
	private String coverPhoto;
	private Boolean removeCoverPhoto;
	private String bio;

}
